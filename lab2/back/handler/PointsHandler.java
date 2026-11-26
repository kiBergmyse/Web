package back.handler;

import back.History;
import back.connection.HttpResp;

import java.io.IOException;

public class PointsHandler implements Handler {
    private final History history;
    private final HttpResp httpResp;

    public PointsHandler(History history, HttpResp httpResp) {
        this.history = history;
        this.httpResp = httpResp;
    }

    @Override
    public void handle(long start) throws IOException {
        httpResp.send(200, "OK", history.getAll());
    }
}