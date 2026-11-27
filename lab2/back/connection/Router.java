package back.connection;

import back.handler.ErrorHandler;
import back.handler.Handler;

import java.io.IOException;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class Router {
    private final Map<String, ApiRoute> routesByPath = new HashMap<>();
    private final Map<ApiRoute, Map<HttpMethod, Handler>> handlers = new EnumMap<>(ApiRoute.class);
    private final ErrorHandler errorHandler;

    public Router(Handler areaCheckHandler, Handler pointsHandler, ErrorHandler errorHandler) {
        this.errorHandler = errorHandler;

        routesByPath.put("/check", ApiRoute.CHECK);
        routesByPath.put("/points", ApiRoute.POINTS);

        Map<HttpMethod, Handler> checkHandlers = new EnumMap<>(HttpMethod.class);
        checkHandlers.put(HttpMethod.POST, areaCheckHandler);
        handlers.put(ApiRoute.CHECK, checkHandlers);

        Map<HttpMethod, Handler> pointsHandlers = new EnumMap<>(HttpMethod.class);
        pointsHandlers.put(HttpMethod.GET, pointsHandler);
        handlers.put(ApiRoute.POINTS, pointsHandlers);
    }

    public void handle(long start) throws IOException {
        String methodValue = System.getProperty("REQUEST_METHOD", "");
        String requestUri = System.getProperty("REQUEST_URI");
        if (requestUri == null || requestUri.isEmpty()) {
            requestUri = System.getProperty("SCRIPT_NAME", "");
        }

        String path = getPath(requestUri);
        HttpMethod method = getMethod(methodValue);
        ApiRoute route = routesByPath.get(path);

        if (route == null) {
            errorHandler.handle(404, "Not Found", "Маршрут не найден");
            return;
        }

        Handler handler = handlers.get(route).get(method);
        if (handler == null) {
            errorHandler.handle(405, "Method Not Allowed", "Метод не поддерживается для этого пути");
            return;
        }

        handler.handle(start);
    }

    private String getPath(String requestUri) {
        int queryIndex = requestUri.indexOf('?');
        if (queryIndex >= 0) {
            return requestUri.substring(0, queryIndex);
        }
        return requestUri;
    }

    private HttpMethod getMethod(String methodValue) {
        if (HttpMethod.GET.name().equals(methodValue)) {
            return HttpMethod.GET;
        }
        if (HttpMethod.POST.name().equals(methodValue)) {
            return HttpMethod.POST;
        }
        return HttpMethod.OTHER;
    }
}