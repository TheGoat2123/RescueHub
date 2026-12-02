package ru.rescuehub.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public class Report {
    private Long id;
    private ReportKind kind;
    private Species species;
    private AnimalSize size;
    private AnimalColor color;
    private String district;
    private LocalDate eventDate;
    private String description;
    private String contact;
    private ReportStatus status;
    private LocalDateTime createdAt;

    public Report() {
    }

    public Report(Long id, ReportKind kind, Species species, AnimalSize size, AnimalColor color,
                  String district, LocalDate eventDate, String description, String contact,
                  ReportStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.kind = kind;
        this.species = species;
        this.size = size;
        this.color = color;
        this.district = district;
        this.eventDate = eventDate;
        this.description = description;
        this.contact = contact;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ReportKind getKind() { return kind; }
    public void setKind(ReportKind kind) { this.kind = kind; }

    public Species getSpecies() { return species; }
    public void setSpecies(Species species) { this.species = species; }

    public AnimalSize getSize() { return size; }
    public void setSize(AnimalSize size) { this.size = size; }

    public AnimalColor getColor() { return color; }
    public void setColor(AnimalColor color) { this.color = color; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public ReportStatus getStatus() { return status; }
    public void setStatus(ReportStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Report report = (Report) o;
        return Objects.equals(id, report.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Report{id=" + id + ", kind=" + kind + ", species=" + species +
                ", status=" + status + ", district='" + district + "'}";
    }
}
