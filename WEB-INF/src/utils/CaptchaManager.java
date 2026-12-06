package utils;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class CaptchaManager {

    private static final Logger LOG = Logger.getLogger(CaptchaManager.class.getName());
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(TIMEOUT)
            .build();

    private static String siteKey;
    private static String apiKey;
    private static String projectId;
    private static String expectedHostname;

    private CaptchaManager() {
    }

    /** Call once at app startup (AppListener), before verifyCaptcha(). */
    public static void configure(String siteKey, String apiKey, String projectId, String expectedHostname) {
        if (isBlank(siteKey) || isBlank(apiKey) || isBlank(projectId) || isBlank(expectedHostname)) {
            throw new IllegalStateException("CaptchaManager: siteKey/apiKey/projectId/expectedHostname missing");
        }
        CaptchaManager.siteKey = siteKey;
        CaptchaManager.apiKey = apiKey;
        CaptchaManager.projectId = projectId;
        CaptchaManager.expectedHostname = expectedHostname;
        System.out.println("----------------> pass <------------------");
    }

    public static boolean verifyCaptcha(String token) {
        if (isBlank(token)) {
            System.out.println(">>>>>>>>>>>>>>>>>>> false-1 <<<<<<<<<<<<<<<<<<<");
            return false;
        }

        try {
            String endpoint = "https://recaptchaenterprise.googleapis.com/v1/projects/"
                    + URLEncoder.encode(projectId, StandardCharsets.UTF_8)
                    + "/assessments?key="
                    + URLEncoder.encode(apiKey, StandardCharsets.UTF_8);

            String payload = MAPPER.writeValueAsString(
                    Map.of("event", Map.of("token", token, "siteKey", siteKey)));

            HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint))
                    .timeout(TIMEOUT)
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                LOG.warning("reCAPTCHA API error " + response.statusCode() + ": " + response.body());
                System.out.println(">>>>>>>>>>>>>>>>>>> false-2 <<<<<<<<<<<<<<<<<<<");
                return false;
            }

            JsonNode props = MAPPER.readTree(response.body()).path("tokenProperties");

            if (!props.path("valid").asBoolean(false)) {
                LOG.info("Token invalid: " + props.path("invalidReason").asText("UNKNOWN"));
                System.out.println(">>>>>>>>>>>>>>>>>>> false-3 <<<<<<<<<<<<<<<<<<<");
                return false;
            }

            String hostname = props.path("hostname").asText("");
            if (!expectedHostname.equalsIgnoreCase(hostname)) {
                LOG.info("Hostname mismatch: " + hostname);
                System.out.println(">>>>>>>>>>>>>>>>>>> false-4 <<<<<<<<<<<<<<<<<<<");
                return false;
            }

            return true;

        } catch (IOException e) {
            LOG.log(Level.SEVERE, "reCAPTCHA verification failed", e);
            System.out.println(">>>>>>>>>>>>>>>>>>> false-5 <<<<<<<<<<<<<<<<<<<");
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOG.log(Level.WARNING, "reCAPTCHA verification interrupted", e);
            System.out.println(">>>>>>>>>>>>>>>>>>> false-6 <<<<<<<<<<<<<<<<<<<");
            return false;
        }
    }

    private static boolean isBlank(String s) {
        System.out.println(">>>>>>>>>>>>>>>>>>> false-7 <<<<<<<<<<<<<<<<<<<");
        return s == null || s.trim().isEmpty();
    }
}