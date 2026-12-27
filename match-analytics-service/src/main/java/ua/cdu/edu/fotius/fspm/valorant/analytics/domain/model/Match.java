package ua.cdu.edu.fotius.fspm.valorant.analytics.domain.model;

import java.util.Objects;
import java.util.UUID;

import ua.cdu.edu.fotius.fspm.valorant.analytics.domain.exception.DomainException;

/** Сутність (корінь агрегату): зафіксований результат матчу. */
public class Match {

    private final String id;
    private final String rosterId;
    private final String playerId;
    private final String mapName;
    private final MatchStats stats;
    private final RatingChange rating;

    private Match(String id, String rosterId, String playerId, String mapName,
                  MatchStats stats, RatingChange rating) {
        this.id = id;
        this.rosterId = requireText(rosterId, "rosterId");
        this.playerId = requireText(playerId, "playerId");
        this.mapName = requireText(mapName, "mapName");
        this.stats = Objects.requireNonNull(stats);
        this.rating = Objects.requireNonNull(rating);
    }

    public static Match register(String rosterId, String playerId, String mapName,
                                 MatchStats stats, RatingChange rating) {
        return new Match(UUID.randomUUID().toString(), rosterId, playerId, mapName, stats, rating);
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new DomainException("MISSING_FIELD", field + " is required");
        }
        return value;
    }

    public String getId() { return id; }
    public String getRosterId() { return rosterId; }
    public String getPlayerId() { return playerId; }
    public String getMapName() { return mapName; }
    public MatchStats getStats() { return stats; }
    public RatingChange getRating() { return rating; }
}
