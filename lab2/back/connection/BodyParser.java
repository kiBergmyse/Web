package back.connection;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class BodyParser {
    public Map<String, String> parseFormData() throws IOException {
        return parseBody(readBody());
    }

    private byte[] readBody() throws IOException {
        String cl = System.getProperty("CONTENT_LENGTH");
        int len = 0;

        try {
            if (cl != null) len = Integer.parseInt(cl.trim());
        } catch (NumberFormatException ignored) {}

        if (len < 0 || len > 4096) len = 0;

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[512];
        int left = len;

        while (left > 0) {
            int n = System.in.read(buf, 0, Math.min(buf.length, left));
            if (n < 0) break;
            out.write(buf, 0, n);
            left -= n;
        }

        return out.toByteArray();
    }

    private Map<String, String> parseBody(byte[] body) throws IOException {
        Map<String, String> map = new HashMap<>();
        String s = new String(body, StandardCharsets.UTF_8);
        if (s.isEmpty()) return map;

        for (String pair : s.split("&")) {
            int i = pair.indexOf('=');
            String key = i < 0 ? pair : pair.substring(0, i);
            String value = i < 0 ? "" : pair.substring(i + 1);
            map.put(URLDecoder.decode(key, "UTF-8"),
                    URLDecoder.decode(value, "UTF-8"));
        }
        return map;
    }
}