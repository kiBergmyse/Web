package back.handler;

import back.check.AreaChecker;
import back.check.Validator;
import back.connection.BodyParser;
import back.connection.HttpResp;
import back.History;
import back.Point;

import java.io.IOException;
import java.util.Map;

public class AreaCheckHandler implements Handler {
    private final History history;
    private final Validator validator;
    private final AreaChecker areaChecker;
    private final HttpResp httpResp;
    private final ErrorHandler errorHandler;
    private final BodyParser bodyParser;

    public AreaCheckHandler(History history, Validator validator, AreaChecker areaChecker, HttpResp httpResp, 
                            ErrorHandler errorHandler, BodyParser BodyParser) {
        this.history = history;
        this.validator = validator;
        this.areaChecker = areaChecker;
        this.httpResp = httpResp;
        this.errorHandler = errorHandler;
        this.bodyParser = BodyParser;
    }

    @Override
    public void handle(long start) throws IOException {
        Map<String, String> params = bodyParser.parseFormData();

        Validator.ValidatedInput input;
        try {
            input = validator.validate(params.get("x"), params.get("y"), params.get("r"));
        } catch (Validator.ValidationException e) {
            errorHandler.handle(400, "Bad Request", e.getMessage());
            return;
        }

        boolean hit = areaChecker.isHit(input.getX(), input.getY(), input.getR());
        long now = System.currentTimeMillis();
        long execNanos = System.nanoTime() - start;
        Point point = new Point(input.getX(), input.getY(), input.getR(), hit, now, execNanos);
        history.add(point);
        httpResp.send(200, "OK", point);
    }
}