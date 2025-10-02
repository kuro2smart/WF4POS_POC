package th.co.muangthai.wf4pos.revamp.exception;

public class AccessTokenException extends RuntimeException {
    public AccessTokenException(String s, String message) {
        super(message);
    }
}
