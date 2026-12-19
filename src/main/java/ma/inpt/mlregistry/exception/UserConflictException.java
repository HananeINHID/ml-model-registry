package ma.inpt.mlregistry.exception;

public class UserConflictException extends ResourceConflictException {

    public UserConflictException(String code, String message) {
        super(code, message);
    }
}
