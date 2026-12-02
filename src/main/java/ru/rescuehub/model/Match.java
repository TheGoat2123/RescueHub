package ru.rescuehub.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Match {
    private Long id;
    private Long lostId;
    private Long foundId;
    private int score;
    private MatchStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime decidedAt;

    // Для удобства отображения (не хранятся в БД)
    private Report lostReport;
    private Report foundReport;

    public Match() {
    }

    public Match(Long id, Long lostId, Long foundId, int score, MatchStatus status,
                 LocalDateTime createdAt, LocalDateTime decidedAt) {
        this.id = id;
        this.lostId = lostId;
        this.foundId = foundId;
        this.score = score;
        this.status = status;
        this.createdAt = createdAt;
        this.decidedAt = decidedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getLostId() { return lostId; }
    public void setLostId(Long lostId) { this.lostId = lostId; }

    public Long getFoundId() { return foundId; }
    public void setFoundId(Long foundId) { this.foundId = foundId; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public MatchStatus getStatus() { return status; }
    public void setStatus(MatchStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getDecidedAt() { return decidedAt; }
    public void setDecidedAt(LocalDateTime decidedAt) { this.decidedAt = decidedAt; }

    public Report getLostReport() { return lostReport; }
    public void setLostReport(Report lostReport) { this.lostReport = lostReport; }

    public Report getFoundReport() { return foundReport; }
    public void setFoundReport(Report foundReport) { this.foundReport = foundReport; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Match match = (Match) o;
        return Objects.equals(id, match.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
