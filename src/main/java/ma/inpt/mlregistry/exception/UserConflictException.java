package ma.inpt.mlregistry.exception;

public class UserConflictException extends RuntimeException {

    private final String code;

    public UserConflictException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() { return code; }
}
