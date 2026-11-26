package back;

import back.check.AreaChecker;
import back.check.Validator;
import back.connection.BodyParser;
import back.connection.HttpResp;
import back.connection.Router;
import back.handler.AreaCheckHandler;
import back.handler.Handler;
import back.handler.ErrorHandler;
import back.handler.PointsHandler;

import com.fastcgi.FCGIInterface;

public class Main {
    public static void main(String[] args) {
        FCGIInterface fcgi = new FCGIInterface();

        HttpResp httpResp = new HttpResp();
        ErrorHandler errorHandler = new ErrorHandler(httpResp);
        History history = new History();
        Validator validator = new Validator();
        AreaChecker areaChecker = new AreaChecker();
        BodyParser bodyParser = new BodyParser();
        Handler areaCheckHandler = new AreaCheckHandler(history, validator, areaChecker, httpResp, errorHandler, bodyParser);
        Handler pointsHandler = new PointsHandler(history, httpResp);
        Router router = new Router(areaCheckHandler, pointsHandler, errorHandler);

        while (fcgi.FCGIaccept() >= 0) {
            long start = System.nanoTime();
            try {
                router.handle(start);
            } catch (Exception e) {
                e.printStackTrace();
                try {
                    errorHandler.handle(500, "Internal Server Error", "ошибка сервера");
                } catch (Exception ignored) {}
            }
        }
    }
}