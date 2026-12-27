package ua.cdu.edu.fotius.fspm.valorant.analytics.application;

/** Помилка сценарію подачі матчу. HTTP-статус обирає контролер. */
public class MatchSubmissionException extends RuntimeException {

    public enum Reason { ALREADY_SUBMITTED, ROSTER_NOT_READY, PERSISTENCE_FAILED }

    private final Reason reason;

    public MatchSubmissionException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public Reason getReason() {
        return reason;
    }
}
