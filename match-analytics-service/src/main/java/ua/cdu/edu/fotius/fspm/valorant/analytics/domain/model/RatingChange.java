package ua.cdu.edu.fotius.fspm.valorant.analytics.domain.model;

import ua.cdu.edu.fotius.fspm.valorant.analytics.domain.exception.DomainException;

/** Value Object: зміна рейтингу (DeltaRR) та статус рангу. */
public record RatingChange(int deltaRR, String tierStatus) {

    public RatingChange {
        if (tierStatus == null || tierStatus.isBlank()) {
            throw new DomainException("INVALID_TIER_STATUS", "tierStatus is required");
        }
    }
}
