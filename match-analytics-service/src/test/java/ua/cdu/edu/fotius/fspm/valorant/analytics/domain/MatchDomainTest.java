package ua.cdu.edu.fotius.fspm.valorant.analytics.domain;

import ua.cdu.edu.fotius.fspm.valorant.analytics.domain.exception.DomainException;
import ua.cdu.edu.fotius.fspm.valorant.analytics.domain.model.Match;
import ua.cdu.edu.fotius.fspm.valorant.analytics.domain.model.MatchResult;
import ua.cdu.edu.fotius.fspm.valorant.analytics.domain.model.MatchStats;
import ua.cdu.edu.fotius.fspm.valorant.analytics.domain.model.RatingChange;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MatchDomainTest {

    @Test
    @DisplayName("GIVEN round margin 14 WHEN stats are created THEN DomainException")
    void rejectsInvalidRoundMargin() {
        var ex = assertThrows(DomainException.class,
            () -> new MatchStats(true, 14, 1, 1, 1, 100, false));
        assertEquals("INVALID_ROUND_MARGIN", ex.getCode());
    }

    @Test
    @DisplayName("GIVEN negative kills WHEN stats are created THEN DomainException")
    void rejectsNegativeStats() {
        assertThrows(DomainException.class, () -> new MatchStats(true, 5, -1, 1, 1, 100, false));
    }

    @Test
    @DisplayName("GIVEN a won match WHEN registered THEN it gets an id and WIN result")
    void registersMatch() {
        var match = Match.register("r-101", "p-001", "Ascent",
            new MatchStats(true, 5, 22, 12, 5, 310, false), new RatingChange(20, "MAINTAINED"));

        assertNotNull(match.getId());
        assertEquals(MatchResult.WIN, match.getStats().result());
    }
}
