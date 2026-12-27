package ua.cdu.edu.fotius.fspm.valorant.analytics.domain.exception;

/** Порушення доменного правила. Нічого не знає про HTTP. */
public class DomainException extends RuntimeException {
    private final String code;

    public DomainException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
