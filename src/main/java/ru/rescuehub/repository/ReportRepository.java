package ru.rescuehub.repository;

import ru.rescuehub.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReportRepository {

    public long insert(Report report) throws SQLException {
        String sql = """
            INSERT INTO reports (kind, species, size, color, district, event_date,
                                 description, contact, status, created_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = SQLiteConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setReportParams(ps, report);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getLong(1);
                }
            }
        }
        throw new SQLException("Failed to insert report");
    }

    public void update(Report report) throws SQLException {
        String sql = """
            UPDATE reports SET kind=?, species=?, size=?, color=?, district=?,
                               event_date=?, description=?, contact=?, status=?
            WHERE id=?
            """;
        try (Connection conn = SQLiteConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, report.getKind().name());
            ps.setString(2, report.getSpecies().name());
            ps.setString(3, report.getSize().name());
            ps.setString(4, report.getColor().name());
            ps.setString(5, report.getDistrict());
            ps.setString(6, report.getEventDate().toString());
            ps.setString(7, report.getDescription());
            ps.setString(8, report.getContact());
            ps.setString(9, report.getStatus().name());
            ps.setLong(10, report.getId());
            ps.executeUpdate();
        }
    }

    public void updateStatus(long id, ReportStatus status, Connection conn) throws SQLException {
        String sql = "UPDATE reports SET status=? WHERE id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    public Optional<Report> findById(long id) throws SQLException {
        String sql = "SELECT * FROM reports WHERE id=?";
        try (Connection conn = SQLiteConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Report> findAll() throws SQLException {
        return findByFilter(null, null, null, null);
    }

    public List<Report> findByKind(ReportKind kind) throws SQLException {
        return findByFilter(kind, null, null, null);
    }

    public List<Report> findByFilter(ReportKind kind, String district, Species species, ReportStatus status) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM reports WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (kind != null) {
            sql.append(" AND kind=?");
            params.add(kind.name());
        }
        if (district != null && !district.isBlank()) {
            sql.append(" AND district=?");
            params.add(district);
        }
        if (species != null) {
            sql.append(" AND species=?");
            params.add(species.name());
        }
        if (status != null) {
            sql.append(" AND status=?");
            params.add(status.name());
        }
        sql.append(" ORDER BY event_date DESC, id DESC");

        List<Report> list = new ArrayList<>();
        try (Connection conn = SQLiteConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Report> search(String query) throws SQLException {
        String sql = """
            SELECT * FROM reports
            WHERE lower(description) LIKE ? OR lower(contact) LIKE ? OR lower(district) LIKE ?
            ORDER BY event_date DESC
            """;
        String pattern = "%" + query.toLowerCase().trim() + "%";
        List<Report> list = new ArrayList<>();
        try (Connection conn = SQLiteConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int countByStatusAndKind(ReportStatus status, ReportKind kind) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reports WHERE status=? AND kind=?";
        try (Connection conn = SQLiteConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, kind.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int countByStatus(ReportStatus status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM reports WHERE status=?";
        try (Connection conn = SQLiteConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private void setReportParams(PreparedStatement ps, Report r) throws SQLException {
        ps.setString(1, r.getKind().name());
        ps.setString(2, r.getSpecies().name());
        ps.setString(3, r.getSize().name());
        ps.setString(4, r.getColor().name());
        ps.setString(5, r.getDistrict());
        ps.setString(6, r.getEventDate().toString());
        ps.setString(7, r.getDescription());
        ps.setString(8, r.getContact());
        ps.setString(9, r.getStatus().name());
        ps.setString(10, r.getCreatedAt().toString());
    }

    private Report mapRow(ResultSet rs) throws SQLException {
        Report r = new Report();
        r.setId(rs.getLong("id"));
        r.setKind(ReportKind.valueOf(rs.getString("kind")));
        r.setSpecies(Species.valueOf(rs.getString("species")));
        r.setSize(AnimalSize.valueOf(rs.getString("size")));
        r.setColor(AnimalColor.valueOf(rs.getString("color")));
        r.setDistrict(rs.getString("district"));
        r.setEventDate(LocalDate.parse(rs.getString("event_date")));
        r.setDescription(rs.getString("description"));
        r.setContact(rs.getString("contact"));
        r.setStatus(ReportStatus.valueOf(rs.getString("status")));
        r.setCreatedAt(LocalDateTime.parse(rs.getString("created_at")));
        return r;
    }
}
