package ua.cdu.edu.fotius.fspm.valorant.analytics.domain.model;

import ua.cdu.edu.fotius.fspm.valorant.analytics.domain.exception.DomainException;

/** Value Object: статистика гравця за матч (незмінна, самовалідується). */
public record MatchStats(boolean isWin, int roundMargin, int kills, int deaths,
                         int assists, int combatScore, boolean isAfk) {

    public MatchStats {
        if (roundMargin < 1 || roundMargin > 13) {
            throw new DomainException("INVALID_ROUND_MARGIN", "roundMargin must be between 1 and 13");
        }
        if (kills < 0 || deaths < 0 || assists < 0 || combatScore < 0) {
            throw new DomainException("NEGATIVE_STATS", "Match statistics cannot be negative");
        }
    }

    public MatchResult result() {
        return isWin ? MatchResult.WIN : MatchResult.LOSS;
    }
}
