package ru.rescuehub.service;

import ru.rescuehub.model.*;
import ru.rescuehub.repository.MatchRepository;
import ru.rescuehub.repository.ReportRepository;
import ru.rescuehub.repository.SQLiteConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class MatchService {

    private final ReportRepository reportRepo = new ReportRepository();
    private final MatchRepository matchRepo = new MatchRepository();
    private final MatchScorer scorer = new MatchScorer();

    /**
     * Находит и сохраняет/обновляет кандидатов для всех OPEN объявлений
     * или для конкретного reportId (если передан).
     */
    public List<Match> findAndSaveMatches(Long specificReportId) throws SQLException {
        List<Report> lostList = reportRepo.findByFilter(ReportKind.LOST, null, null, ReportStatus.OPEN);
        List<Report> foundList = reportRepo.findByFilter(ReportKind.FOUND, null, null, ReportStatus.OPEN);

        List<Match> result = new ArrayList<>();

        for (Report lost : lostList) {
            if (specificReportId != null && !lost.getId().equals(specificReportId)
                    && (foundList.stream().noneMatch(f -> f.getId().equals(specificReportId)))) {
                // если ищем только для конкретного — пропускаем чужие
                continue;
            }
            for (Report found : foundList) {
                if (specificReportId != null
                        && !lost.getId().equals(specificReportId)
                        && !found.getId().equals(specificReportId)) {
                    continue;
                }

                MatchScorer.ScoreBreakdown breakdown = scorer.calculate(lost, found);
                if (breakdown == null || breakdown.total < MatchScorer.THRESHOLD) {
                    // если уже есть PENDING ниже порога — удаляем
                    Optional<Match> existing = matchRepo.findByLostAndFound(lost.getId(), found.getId());
                    if (existing.isPresent() && existing.get().getStatus() == MatchStatus.PENDING) {
                        matchRepo.deletePending(existing.get().getId());
                    }
                    continue;
                }

                Optional<Match> existingOpt = matchRepo.findByLostAndFound(lost.getId(), found.getId());
                if (existingOpt.isPresent()) {
                    Match existing = existingOpt.get();
                    if (existing.getStatus() == MatchStatus.PENDING) {
                        // обновляем балл
                        matchRepo.updateScoreAndStatus(existing.getId(), breakdown.total, MatchStatus.PENDING);
                        existing.setScore(breakdown.total);
                        result.add(existing);
                    }
                    // REJECTED и CONFIRMED не трогаем
                } else {
                    Match m = new Match();
                    m.setLostId(lost.getId());
                    m.setFoundId(found.getId());
                    m.setScore(breakdown.total);
                    m.setStatus(MatchStatus.PENDING);
                    m.setCreatedAt(LocalDateTime.now());
                    long id = matchRepo.insert(m);
                    m.setId(id);
                    result.add(m);
                }
            }
        }

        result.sort(Comparator.comparingInt(Match::getScore).reversed()
                .thenComparingLong(Match::getFoundId));
        return result;
    }

    public void recalculateForReport(long reportId) throws SQLException {
        findAndSaveMatches(reportId);
    }

    /**
     * Подтверждение совпадения — одна транзакция.
     */
    public void confirm(long matchId) throws SQLException {
        Optional<Match> opt = matchRepo.findByStatus(MatchStatus.PENDING).stream()
                .filter(m -> m.getId().equals(matchId))
                .findFirst();
        // лучше найти по id напрямую
        List<Match> allPending = matchRepo.findPending();
        Match match = allPending.stream().filter(m -> m.getId().equals(matchId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Совпадение не найдено или уже рассмотрено"));

        Report lost = reportRepo.findById(match.getLostId())
                .orElseThrow(() -> new IllegalStateException("Объявление LOST не найдено"));
        Report found = reportRepo.findById(match.getFoundId())
                .orElseThrow(() -> new IllegalStateException("Объявление FOUND не найдено"));

        if (lost.getStatus() != ReportStatus.OPEN || found.getStatus() != ReportStatus.OPEN) {
            throw new IllegalStateException("Оба объявления должны быть в статусе OPEN");
        }
        if (!scorer.isEligible(lost, found) || scorer.score(lost, found) < MatchScorer.THRESHOLD) {
            throw new IllegalStateException("Пара больше не соответствует условиям");
        }

        LocalDateTime now = LocalDateTime.now();

        try (Connection conn = SQLiteConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Подтверждаем выбранное
                matchRepo.updateStatus(matchId, MatchStatus.CONFIRMED, now, conn);

                // 2. Оба объявления → RESOLVED
                reportRepo.updateStatus(lost.getId(), ReportStatus.RESOLVED, conn);
                reportRepo.updateStatus(found.getId(), ReportStatus.RESOLVED, conn);

                // 3. Отклоняем все остальные PENDING с участием любого из двух
                matchRepo.rejectPendingByReportId(lost.getId(), now, conn);
                matchRepo.rejectPendingByReportId(found.getId(), now, conn);

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void reject(long matchId) throws SQLException {
        List<Match> pending = matchRepo.findPending();
        Match match = pending.stream().filter(m -> m.getId().equals(matchId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Совпадение не найдено или уже рассмотрено"));

        try (Connection conn = SQLiteConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                matchRepo.updateStatus(matchId, MatchStatus.REJECTED, LocalDateTime.now(), conn);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Match> getPendingWithReports() throws SQLException {
        List<Match> list = matchRepo.findPending();
        for (Match m : list) {
            m.setLostReport(reportRepo.findById(m.getLostId()).orElse(null));
            m.setFoundReport(reportRepo.findById(m.getFoundId()).orElse(null));
        }
        return list;
    }

    public List<Match> getConfirmedWithReports() throws SQLException {
        List<Match> list = matchRepo.findConfirmed();
        for (Match m : list) {
            m.setLostReport(reportRepo.findById(m.getLostId()).orElse(null));
            m.setFoundReport(reportRepo.findById(m.getFoundId()).orElse(null));
        }
        return list;
    }

    public int countPending() throws SQLException {
        return matchRepo.countPending();
    }

    public int countConfirmed() throws SQLException {
        return matchRepo.countConfirmed();
    }

    public MatchScorer.ScoreBreakdown getBreakdown(Report lost, Report found) {
        return scorer.calculate(lost, found);
    }

    public MatchScorer getScorer() {
        return scorer;
    }
}
