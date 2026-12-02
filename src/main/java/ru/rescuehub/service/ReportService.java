package ru.rescuehub.service;

import ru.rescuehub.model.*;
import ru.rescuehub.repository.MatchRepository;
import ru.rescuehub.repository.ReportRepository;
import ru.rescuehub.repository.SQLiteConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class ReportService {

    private final ReportRepository reportRepo = new ReportRepository();
    private final MatchRepository matchRepo = new MatchRepository();
    private final MatchService matchService;

    public ReportService(MatchService matchService) {
        this.matchService = matchService;
    }

    public ReportService() {
        this.matchService = null; // будет установлен позже при необходимости
    }

    public long create(Report report) throws SQLException {
        validate(report);
        report.setStatus(ReportStatus.OPEN);
        report.setCreatedAt(LocalDateTime.now());
        // trim
        report.setDescription(report.getDescription().trim());
        report.setContact(report.getContact().trim());
        return reportRepo.insert(report);
    }

    public void update(Report report) throws SQLException {
        if (report.getId() == null) {
            throw new IllegalArgumentException("ID обязателен для обновления");
        }
        Optional<Report> existing = reportRepo.findById(report.getId());
        if (existing.isEmpty()) {
            throw new IllegalArgumentException("Объявление не найдено");
        }
        if (existing.get().getStatus() != ReportStatus.OPEN) {
            throw new IllegalStateException("Можно редактировать только OPEN объявления");
        }
        validate(report);
        // Нельзя менять статус вручную на RESOLVED
        report.setStatus(ReportStatus.OPEN);
        report.setDescription(report.getDescription().trim());
        report.setContact(report.getContact().trim());
        reportRepo.update(report);

        // Пересчёт PENDING-совпадений
        if (matchService != null) {
            matchService.recalculateForReport(report.getId());
        }
    }

    public void archive(long id) throws SQLException {
        Optional<Report> opt = reportRepo.findById(id);
        if (opt.isEmpty()) throw new IllegalArgumentException("Объявление не найдено");
        Report r = opt.get();
        if (r.getStatus() != ReportStatus.OPEN) {
            throw new IllegalStateException("Архивировать можно только OPEN");
        }

        try (Connection conn = SQLiteConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                reportRepo.updateStatus(id, ReportStatus.ARCHIVED, conn);
                matchRepo.rejectPendingByReportId(id, LocalDateTime.now(), conn);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public Optional<Report> findById(long id) throws SQLException {
        return reportRepo.findById(id);
    }

    public List<Report> findAll() throws SQLException {
        return reportRepo.findAll();
    }

    public List<Report> findByKind(ReportKind kind) throws SQLException {
        return reportRepo.findByKind(kind);
    }

    public List<Report> findByFilter(ReportKind kind, String district, Species species, ReportStatus status) throws SQLException {
        return reportRepo.findByFilter(kind, district, species, status);
    }

    public List<Report> search(String query) throws SQLException {
        if (query == null || query.isBlank()) return findAll();
        return reportRepo.search(query);
    }

    public int countActiveLost() throws SQLException {
        return reportRepo.countByStatusAndKind(ReportStatus.OPEN, ReportKind.LOST);
    }

    public int countActiveFound() throws SQLException {
        return reportRepo.countByStatusAndKind(ReportStatus.OPEN, ReportKind.FOUND);
    }

    public int countResolved() throws SQLException {
        return reportRepo.countByStatus(ReportStatus.RESOLVED);
    }

    private void validate(Report r) {
        if (r.getKind() == null) throw new IllegalArgumentException("Тип объявления обязателен");
        if (r.getSpecies() == null) throw new IllegalArgumentException("Вид животного обязателен");
        if (r.getSize() == null) throw new IllegalArgumentException("Размер обязателен");
        if (r.getColor() == null) throw new IllegalArgumentException("Окрас обязателен");
        if (r.getDistrict() == null || r.getDistrict().isBlank()) {
            throw new IllegalArgumentException("Район обязателен");
        }
        if (r.getEventDate() == null) throw new IllegalArgumentException("Дата происшествия обязательна");
        if (r.getEventDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Дата происшествия не может быть в будущем");
        }
        if (r.getDescription() == null || r.getDescription().trim().length() < 10) {
            throw new IllegalArgumentException("Описание должно быть от 10 до 500 символов");
        }
        if (r.getDescription().trim().length() > 500) {
            throw new IllegalArgumentException("Описание не должно превышать 500 символов");
        }
        if (r.getContact() == null || r.getContact().trim().length() < 3) {
            throw new IllegalArgumentException("Контакт должен быть от 3 до 80 символов");
        }
        if (r.getContact().trim().length() > 80) {
            throw new IllegalArgumentException("Контакт не должен превышать 80 символов");
        }
    }
}
