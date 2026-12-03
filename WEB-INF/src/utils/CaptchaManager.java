package utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class CaptchaManager {

    private static final Logger LOG = Logger.getLogger(CaptchaManager.class.getName());
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final int TIMEOUT_MS = 10000;

    private static String siteKey;
    private static String apiKey;
    private static String projectId;
    private static String expectedHostname;

    private CaptchaManager() {
    }

    public static void configure(String siteKey, String apiKey, String projectId, String expectedHostname) {
        if (isBlank(siteKey) || isBlank(apiKey) || isBlank(projectId) || isBlank(expectedHostname)) {
            throw new IllegalStateException("CaptchaManager: siteKey/apiKey/projectId/expectedHostname missing");
        }
        CaptchaManager.siteKey = siteKey;
        CaptchaManager.apiKey = apiKey;
        CaptchaManager.projectId = projectId;
        CaptchaManager.expectedHostname = expectedHostname;
    }

    public static boolean verifyCaptcha(String token) {
        if (isBlank(token)) {
            return false;
        }

        HttpURLConnection conn = null;
        try {
            String endpoint = "https://recaptchaenterprise.googleapis.com/v1/projects/"
                    + URLEncoder.encode(projectId, "UTF-8")
                    + "/assessments?key="
                    + URLEncoder.encode(apiKey, "UTF-8");

            byte[] payload = MAPPER.writeValueAsBytes(
                    Map.of("event", Map.of("token", token, "siteKey", siteKey)));

            conn = (HttpURLConnection) new URL(endpoint).openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload);
            }

            int status = conn.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                try (InputStream es = conn.getErrorStream()) {
                    LOG.warning("reCAPTCHA API error " + status + ": "
                            + (es == null ? "" : new String(es.readAllBytes(), "UTF-8")));
                }
                return false;
            }

            JsonNode props;
            try (InputStream is = conn.getInputStream()) {
                props = MAPPER.readTree(is).path("tokenProperties");
            }

            if (!props.path("valid").asBoolean(false)) {
                LOG.info("Token invalid: " + props.path("invalidReason").asText("UNKNOWN"));
                return false;
            }

            String hostname = props.path("hostname").asText("");
            if (!expectedHostname.equalsIgnoreCase(hostname)) {
                LOG.info("Hostname mismatch: " + hostname);
                return false;
            }

            return true;

        } catch (IOException e) {
            LOG.log(Level.SEVERE, "reCAPTCHA verification failed", e);
            return false;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
