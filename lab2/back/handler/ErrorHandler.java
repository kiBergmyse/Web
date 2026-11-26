package back.handler;

import java.io.IOException;

import back.connection.ErrorResp;
import back.connection.HttpResp;

public class ErrorHandler {
    private final HttpResp httpResp;

    public ErrorHandler(HttpResp httpResp) {
        this.httpResp = httpResp;
    }

    public void handle(int status, String reason, String message) throws IOException {
        httpResp.send(status, reason, new ErrorResp(message));
    }
}