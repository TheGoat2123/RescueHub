package ru.rescuehub;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.rescuehub.model.*;
import ru.rescuehub.service.MatchScorer;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class MatchScorerTest {

    private MatchScorer scorer;

    @BeforeEach
    void setUp() {
        scorer = new MatchScorer();
    }

    private Report lost(Species sp, AnimalSize size, AnimalColor color, String district, LocalDate date) {
        Report r = new Report();
        r.setKind(ReportKind.LOST);
        r.setSpecies(sp);
        r.setSize(size);
        r.setColor(color);
        r.setDistrict(district);
        r.setEventDate(date);
        r.setStatus(ReportStatus.OPEN);
        return r;
    }

    private Report found(Species sp, AnimalSize size, AnimalColor color, String district, LocalDate date) {
        Report r = new Report();
        r.setKind(ReportKind.FOUND);
        r.setSpecies(sp);
        r.setSize(size);
        r.setColor(color);
        r.setDistrict(district);
        r.setEventDate(date);
        r.setStatus(ReportStatus.OPEN);
        return r;
    }

    @Test
    void fullMatch_100points() {
        Report l = lost(Species.CAT, AnimalSize.MEDIUM, AnimalColor.GRAY, "A", LocalDate.of(2025, 11, 10));
        Report f = found(Species.CAT, AnimalSize.MEDIUM, AnimalColor.GRAY, "A", LocalDate.of(2025, 11, 10));
        assertEquals(100, scorer.score(l, f));
        assertTrue(scorer.isCandidate(l, f));
    }

    @Test
    void exampleFromSpec_85points() {
        // Потерянная кошка: район А, серый, средний, 10 ноября
        // Найденная: район А, серый, малый, 13 ноября → 35+30+20+0 = 85
        Report l = lost(Species.CAT, AnimalSize.MEDIUM, AnimalColor.GRAY, "A", LocalDate.of(2025, 11, 10));
        Report f = found(Species.CAT, AnimalSize.SMALL, AnimalColor.GRAY, "A", LocalDate.of(2025, 11, 13));
        MatchScorer.ScoreBreakdown b = scorer.calculate(l, f);
        assertNotNull(b);
        assertEquals(35, b.districtScore);
        assertEquals(30, b.colorScore);
        assertEquals(20, b.dateScore);
        assertEquals(0, b.sizeScore);
        assertEquals(85, b.total);
    }

    @Test
    void differentDistrict_50points() {
        Report l = lost(Species.CAT, AnimalSize.MEDIUM, AnimalColor.GRAY, "A", LocalDate.of(2025, 11, 10));
        Report f = found(Species.CAT, AnimalSize.SMALL, AnimalColor.GRAY, "B", LocalDate.of(2025, 11, 13));
        assertEquals(50, scorer.score(l, f)); // 0+30+20+0
        assertTrue(scorer.isCandidate(l, f));
    }

    @Test
    void differentDistrictAndColor_20points_notCandidate() {
        Report l = lost(Species.CAT, AnimalSize.MEDIUM, AnimalColor.GRAY, "A", LocalDate.of(2025, 11, 10));
        Report f = found(Species.CAT, AnimalSize.SMALL, AnimalColor.BLACK, "B", LocalDate.of(2025, 11, 13));
        assertEquals(20, scorer.score(l, f));
        assertFalse(scorer.isCandidate(l, f));
    }

    @Test
    void differentSpecies_excluded() {
        Report l = lost(Species.CAT, AnimalSize.MEDIUM, AnimalColor.GRAY, "A", LocalDate.of(2025, 11, 10));
        Report f = found(Species.DOG, AnimalSize.MEDIUM, AnimalColor.GRAY, "A", LocalDate.of(2025, 11, 13));
        assertFalse(scorer.isEligible(l, f));
        assertEquals(0, scorer.score(l, f));
        assertNull(scorer.calculate(l, f));
    }

    @Test
    void foundDateBeforeLost_excluded() {
        Report l = lost(Species.CAT, AnimalSize.MEDIUM, AnimalColor.GRAY, "A", LocalDate.of(2025, 11, 13));
        Report f = found(Species.CAT, AnimalSize.MEDIUM, AnimalColor.GRAY, "A", LocalDate.of(2025, 11, 10));
        assertFalse(scorer.isEligible(l, f));
    }

    @Test
    void dateBoundary_7days_20points() {
        Report l = lost(Species.CAT, AnimalSize.MEDIUM, AnimalColor.GRAY, "A", LocalDate.of(2025, 11, 1));
        Report f = found(Species.CAT, AnimalSize.MEDIUM, AnimalColor.GRAY, "A", LocalDate.of(2025, 11, 8));
        assertEquals(100, scorer.score(l, f)); // full match including date
    }

    @Test
    void dateBoundary_8days_0datePoints() {
        Report l = lost(Species.CAT, AnimalSize.MEDIUM, AnimalColor.GRAY, "A", LocalDate.of(2025, 11, 1));
        Report f = found(Species.CAT, AnimalSize.MEDIUM, AnimalColor.GRAY, "A", LocalDate.of(2025, 11, 9));
        MatchScorer.ScoreBreakdown b = scorer.calculate(l, f);
        assertEquals(0, b.dateScore);
        assertEquals(80, b.total); // 35+30+0+15
    }

    @Test
    void wrongKinds_excluded() {
        Report l = lost(Species.CAT, AnimalSize.MEDIUM, AnimalColor.GRAY, "A", LocalDate.of(2025, 11, 10));
        Report f = lost(Species.CAT, AnimalSize.MEDIUM, AnimalColor.GRAY, "A", LocalDate.of(2025, 11, 13)); // both LOST
        assertFalse(scorer.isEligible(l, f));
    }
}
