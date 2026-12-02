package ru.rescuehub.controller;

import ru.rescuehub.model.*;
import ru.rescuehub.service.MatchService;
import ru.rescuehub.service.ReportService;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class ReportController {

    private final ReportService reportService;
    private final MatchService matchService;

    public ReportController(ReportService reportService, MatchService matchService) {
        this.reportService = reportService;
        this.matchService = matchService;
    }

    public long createReport(Report report) throws SQLException {
        return reportService.create(report);
    }

    public void updateReport(Report report) throws SQLException {
        reportService.update(report);
    }

    public void archiveReport(long id) throws SQLException {
        reportService.archive(id);
    }

    public Optional<Report> getReport(long id) throws SQLException {
        return reportService.findById(id);
    }

    public List<Report> getReports(ReportKind kind) throws SQLException {
        return reportService.findByKind(kind);
    }

    public List<Report> getFiltered(ReportKind kind, String district, Species species, ReportStatus status) throws SQLException {
        return reportService.findByFilter(kind, district, species, status);
    }

    public List<Report> search(String query) throws SQLException {
        return reportService.search(query);
    }

    public int[] getDashboardStats() throws SQLException {
        return new int[]{
                reportService.countActiveLost(),
                reportService.countActiveFound(),
                matchService.countPending(),
                matchService.countConfirmed()
        };
    }
}
