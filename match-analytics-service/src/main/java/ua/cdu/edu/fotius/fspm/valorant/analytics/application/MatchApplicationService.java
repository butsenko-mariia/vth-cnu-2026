package ua.cdu.edu.fotius.fspm.valorant.analytics.application;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.micronaut.http.client.exceptions.HttpClientResponseException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import ua.cdu.edu.fotius.fspm.valorant.analytics.application.MatchSubmissionException.Reason;
import ua.cdu.edu.fotius.fspm.valorant.analytics.domain.model.Match;
import ua.cdu.edu.fotius.fspm.valorant.analytics.domain.model.MatchHistoryEntry;
import ua.cdu.edu.fotius.fspm.valorant.analytics.domain.model.MatchStats;
import ua.cdu.edu.fotius.fspm.valorant.analytics.domain.model.RatingChange;
import ua.cdu.edu.fotius.fspm.valorant.analytics.domain.repository.MatchRepository;
import ua.cdu.edu.fotius.fspm.valorant.analytics.infrastructure.client.RankCalculatorClient;
import ua.cdu.edu.fotius.fspm.valorant.analytics.infrastructure.client.RosterServiceClient;

/** Оркестрація use case "подати результат матчу" та читання історії. */
@Singleton
public class MatchApplicationService {

    private static final Logger log = LoggerFactory.getLogger(MatchApplicationService.class);

    private final MatchRepository matchRepository;
    private final RankCalculatorClient rankClient;
    private final RosterServiceClient rosterClient;

    @Inject
    public MatchApplicationService(MatchRepository matchRepository,
                                   RankCalculatorClient rankClient,
                                   RosterServiceClient rosterClient) {
        this.matchRepository = matchRepository;
        this.rankClient = rankClient;
        this.rosterClient = rosterClient;
    }

    public Match submitMatch(String rosterId, String playerId, String mapName,
                             MatchStats stats, String token) {
        // 1. Склад має бути LOCKED (fail-fast)
        ensureRosterIsLocked(rosterId, token);

        // 2. Розрахунок рейтингу у rank-calculator-service
        var response = rankClient.calculateRating(new RankCalculatorClient.RankCalculationRequest(
            stats.isWin(), stats.roundMargin(), stats.kills(), stats.deaths(),
            stats.assists(), stats.combatScore(), stats.isAfk()
        ));
        log.info("Rank calculated: deltaRR={}, tierStatus={}", response.deltaRR(), response.tierStatus());

        // Матч створюється (і валідується) ДО архівації складу
        Match match = Match.register(rosterId, playerId, mapName, stats,
            new RatingChange(response.deltaRR(), response.tierStatus()));

        // 3. Архівація складу. Якщо не вдалася - матч не зберігається
        archiveRoster(rosterId, token);

        // 4. Збереження; у разі збою - компенсуюча дія (unarchive)
        try {
            matchRepository.save(match);
        } catch (Exception e) {
            compensateArchive(rosterId, token);
            throw new MatchSubmissionException(Reason.PERSISTENCE_FAILED,
                "Failed to persist match: " + e.getMessage());
        }

        log.info("Match recorded: matchId={}", match.getId());
        return match;
    }

    public List<MatchHistoryEntry> getHistory(String playerId) {
        return matchRepository.findHistoryByPlayerId(playerId);
    }

    private void ensureRosterIsLocked(String rosterId, String token) {
        String status;
        try {
            status = rosterClient.getRoster(rosterId, token).status();
        } catch (HttpClientResponseException e) {
            String message = e.getStatus().getCode() == 404
                ? "Roster not found for roster " + rosterId
                : "Could not verify roster status for roster " + rosterId + ": " + e.getMessage();
            throw new MatchSubmissionException(Reason.ROSTER_NOT_READY, message);
        } catch (Exception e) {
            throw new MatchSubmissionException(Reason.ROSTER_NOT_READY,
                "Could not verify roster status for roster " + rosterId + ": " + e.getMessage());
        }

        if ("ARCHIVED".equals(status)) {
            throw new MatchSubmissionException(Reason.ALREADY_SUBMITTED,
                "Match already submitted for roster " + rosterId);
        }
        if (!"LOCKED".equals(status)) {
            throw new MatchSubmissionException(Reason.ROSTER_NOT_READY,
                "Roster must be LOCKED before match submission (current status: " + status + ")");
        }
    }

    private void archiveRoster(String rosterId, String token) {
        try {
            rosterClient.archiveRoster(rosterId, token);
            log.info("Roster {} archived", rosterId);
        } catch (HttpClientResponseException e) {
            if (e.getStatus().getCode() == 409) {
                throw new MatchSubmissionException(Reason.ALREADY_SUBMITTED,
                    "Match already submitted for roster " + rosterId);
            }
            throw new MatchSubmissionException(Reason.ROSTER_NOT_READY,
                "Failed to archive roster " + rosterId + ": " + e.getMessage());
        } catch (Exception e) {
            throw new MatchSubmissionException(Reason.ROSTER_NOT_READY,
                "Failed to archive roster " + rosterId + ": " + e.getMessage());
        }
    }

    private void compensateArchive(String rosterId, String token) {
        try {
            rosterClient.unarchiveRoster(rosterId, token);
            log.info("Compensated: roster {} unarchived", rosterId);
        } catch (Exception e) {
            log.warn("Compensation failed for roster {}: {}", rosterId, e.getMessage());
        }
    }
}
