package back.handler;
import java.io.IOException;

public interface Handler {
    void handle(long start) throws IOException;
}