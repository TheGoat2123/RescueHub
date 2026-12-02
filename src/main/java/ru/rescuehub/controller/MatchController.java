package ru.rescuehub.controller;

import ru.rescuehub.model.Match;
import ru.rescuehub.model.Report;
import ru.rescuehub.service.MatchScorer;
import ru.rescuehub.service.MatchService;

import java.sql.SQLException;
import java.util.List;

public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    public List<Match> findMatches() throws SQLException {
        return matchService.findAndSaveMatches(null);
    }

    public List<Match> findMatchesForReport(long reportId) throws SQLException {
        return matchService.findAndSaveMatches(reportId);
    }

    public void confirm(long matchId) throws SQLException {
        matchService.confirm(matchId);
    }

    public void reject(long matchId) throws SQLException {
        matchService.reject(matchId);
    }

    public List<Match> getPending() throws SQLException {
        return matchService.getPendingWithReports();
    }

    public List<Match> getHistory() throws SQLException {
        return matchService.getConfirmedWithReports();
    }

    public MatchScorer.ScoreBreakdown getBreakdown(Report lost, Report found) {
        return matchService.getBreakdown(lost, found);
    }
}
