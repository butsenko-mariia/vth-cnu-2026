package ua.cdu.edu.fotius.fspm.valorant.analytics.domain.model;

/** Рядок історії матчів гравця (модель для читання). */
public record MatchHistoryEntry(String matchId, String mapName, MatchResult result,
                                int deltaRR, String tierStatus) {}
