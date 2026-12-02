package ru.rescuehub.repository;

import ru.rescuehub.model.Match;
import ru.rescuehub.model.MatchStatus;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MatchRepository {

    public long insert(Match match) throws SQLException {
        String sql = """
            INSERT INTO matches (lost_id, found_id, score, status, created_at, decided_at)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = SQLiteConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, match.getLostId());
            ps.setLong(2, match.getFoundId());
            ps.setInt(3, match.getScore());
            ps.setString(4, match.getStatus().name());
            ps.setString(5, match.getCreatedAt().toString());
            if (match.getDecidedAt() != null) {
                ps.setString(6, match.getDecidedAt().toString());
            } else {
                ps.setNull(6, Types.VARCHAR);
            }
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("Failed to insert match");
    }

    public void updateScoreAndStatus(long id, int score, MatchStatus status) throws SQLException {
        String sql = "UPDATE matches SET score=?, status=? WHERE id=?";
        try (Connection conn = SQLiteConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, score);
            ps.setString(2, status.name());
            ps.setLong(3, id);
            ps.executeUpdate();
        }
    }

    public void updateStatus(long id, MatchStatus status, LocalDateTime decidedAt, Connection conn) throws SQLException {
        String sql = "UPDATE matches SET status=?, decided_at=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            if (decidedAt != null) {
                ps.setString(2, decidedAt.toString());
            } else {
                ps.setNull(2, Types.VARCHAR);
            }
            ps.setLong(3, id);
            ps.executeUpdate();
        }
    }

    public void rejectPendingByReportId(long reportId, LocalDateTime decidedAt, Connection conn) throws SQLException {
        String sql = """
            UPDATE matches SET status='REJECTED', decided_at=?
            WHERE status='PENDING' AND (lost_id=? OR found_id=?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, decidedAt.toString());
            ps.setLong(2, reportId);
            ps.setLong(3, reportId);
            ps.executeUpdate();
        }
    }

    public Optional<Match> findByLostAndFound(long lostId, long foundId) throws SQLException {
        String sql = "SELECT * FROM matches WHERE lost_id=? AND found_id=?";
        try (Connection conn = SQLiteConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, lostId);
            ps.setLong(2, foundId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    public List<Match> findPending() throws SQLException {
        return findByStatus(MatchStatus.PENDING);
    }

    public List<Match> findByStatus(MatchStatus status) throws SQLException {
        String sql = "SELECT * FROM matches WHERE status=? ORDER BY score DESC, found_id ASC";
        List<Match> list = new ArrayList<>();
        try (Connection conn = SQLiteConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Match> findConfirmed() throws SQLException {
        return findByStatus(MatchStatus.CONFIRMED);
    }

    public List<Match> findPendingForReport(long reportId) throws SQLException {
        String sql = """
            SELECT * FROM matches
            WHERE status='PENDING' AND (lost_id=? OR found_id=?)
            ORDER BY score DESC
            """;
        List<Match> list = new ArrayList<>();
        try (Connection conn = SQLiteConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, reportId);
            ps.setLong(2, reportId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int countPending() throws SQLException {
        String sql = "SELECT COUNT(*) FROM matches WHERE status='PENDING'";
        try (Connection conn = SQLiteConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countConfirmed() throws SQLException {
        String sql = "SELECT COUNT(*) FROM matches WHERE status='CONFIRMED'";
        try (Connection conn = SQLiteConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public void deletePending(long id) throws SQLException {
        String sql = "DELETE FROM matches WHERE id=? AND status='PENDING'";
        try (Connection conn = SQLiteConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Match mapRow(ResultSet rs) throws SQLException {
        Match m = new Match();
        m.setId(rs.getLong("id"));
        m.setLostId(rs.getLong("lost_id"));
        m.setFoundId(rs.getLong("found_id"));
        m.setScore(rs.getInt("score"));
        m.setStatus(MatchStatus.valueOf(rs.getString("status")));
        m.setCreatedAt(LocalDateTime.parse(rs.getString("created_at")));
        String decided = rs.getString("decided_at");
        if (decided != null) {
            m.setDecidedAt(LocalDateTime.parse(decided));
        }
        return m;
    }
}
