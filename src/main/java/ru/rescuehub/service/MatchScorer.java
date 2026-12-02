package ru.rescuehub.service;

import ru.rescuehub.model.Report;
import ru.rescuehub.model.ReportKind;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Прозрачный расчёт баллов совпадения.
 * Район 35 + Окрас 30 + Дата (0-7 дней) 20 + Размер 15 = макс 100
 */
public class MatchScorer {

    public static final int THRESHOLD = 50;

    public static class ScoreBreakdown {
        public final int districtScore;
        public final int colorScore;
        public final int dateScore;
        public final int sizeScore;
        public final int total;

        public ScoreBreakdown(int districtScore, int colorScore, int dateScore, int sizeScore) {
            this.districtScore = districtScore;
            this.colorScore = colorScore;
            this.dateScore = dateScore;
            this.sizeScore = sizeScore;
            this.total = districtScore + colorScore + dateScore + sizeScore;
        }

        @Override
        public String toString() {
            return String.format("Район: %d, Окрас: %d, Дата: %d, Размер: %d → Итого: %d",
                    districtScore, colorScore, dateScore, sizeScore, total);
        }
    }

    /**
     * Проверяет, допустима ли пара для сравнения.
     */
    public boolean isEligible(Report lost, Report found) {
        if (lost == null || found == null) return false;
        if (lost.getKind() != ReportKind.LOST || found.getKind() != ReportKind.FOUND) return false;
        if (lost.getSpecies() != found.getSpecies()) return false;
        // Дата нахождения не может быть раньше даты пропажи
        if (found.getEventDate().isBefore(lost.getEventDate())) return false;
        return true;
    }

    /**
     * Рассчитывает баллы и разбивку.
     * Возвращает null, если пара недопустима.
     */
    public ScoreBreakdown calculate(Report lost, Report found) {
        if (!isEligible(lost, found)) {
            return null;
        }

        int district = lost.getDistrict().equalsIgnoreCase(found.getDistrict()) ? 35 : 0;
        int color = lost.getColor() == found.getColor() ? 30 : 0;

        long days = ChronoUnit.DAYS.between(lost.getEventDate(), found.getEventDate());
        int date = (days >= 0 && days <= 7) ? 20 : 0;

        int size = lost.getSize() == found.getSize() ? 15 : 0;

        return new ScoreBreakdown(district, color, date, size);
    }

    public int score(Report lost, Report found) {
        ScoreBreakdown b = calculate(lost, found);
        return b == null ? 0 : b.total;
    }

    public boolean isCandidate(Report lost, Report found) {
        return score(lost, found) >= THRESHOLD;
    }
}
