package utils;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.fasterxml.jackson.databind.ObjectMapper;

public class EmailManager {

    private static final Logger LOG = Logger.getLogger(EmailManager.class.getName());
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final URI API_URL = URI.create("https://api.brevo.com/v3/smtp/email");

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static String senderEmail;
    private static String apiKey;

    private EmailManager() {
    }

    /** Call once at app startup. senderEmail Brevo mein verified honi chahiye. */
    public static void configure(String senderEmail, String apiKey) {
        if (senderEmail == null || senderEmail.isBlank() || apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("EmailManager: sender email / Brevo API key missing");
        }
        EmailManager.senderEmail = senderEmail;
        EmailManager.apiKey = apiKey;
    }

    public static boolean sendEmail(String toEmail, String otp) {
        try {
            String payload = MAPPER.writeValueAsString(Map.of(
                    "sender", Map.of("name", EmailTemplate.BRAND, "email", senderEmail),
                    "to", List.of(Map.of("email", toEmail.trim())),
                    "subject", otp + " is your " + EmailTemplate.BRAND + " verification code",
                    "htmlContent", EmailTemplate.getVerificationMail(otp)));

            HttpRequest request = HttpRequest.newBuilder(API_URL)
                    .timeout(Duration.ofSeconds(15))
                    .header("api-key", apiKey)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            long start = System.currentTimeMillis();
            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            LOG.info("Email API call took " + (System.currentTimeMillis() - start) + " ms");

            if (response.statusCode() / 100 == 2) {
                return true;
            }
            LOG.warning("Brevo API error " + response.statusCode() + ": " + response.body());
            return false;

        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Failed to send verification email", e);
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOG.log(Level.WARNING, "Email sending interrupted", e);
            return false;
        }
    }

    public static boolean sendContactMail(String name, String userEmail,
            String subject, String message) {
        try {
            String payload = MAPPER.writeValueAsString(Map.of(
                    "sender", Map.of("name", EmailTemplate.BRAND, "email", senderEmail),
                    "to", List.of(Map.of("email", senderEmail)),
                    "replyTo", Map.of("email", userEmail, "name", name),
                    "subject", "[Contact] " + subject,
                    // textContent: user ka HTML render nahi hoga
                    "textContent", "Name: " + name + "\nEmail: " + userEmail
                            + "\n\n" + message));

            HttpRequest request = HttpRequest.newBuilder(API_URL)
                    .timeout(Duration.ofSeconds(15))
                    .header("api-key", apiKey)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(payload))
                    .build();

            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() / 100 == 2) {
                return true;
            }
            LOG.warning("Brevo API error " + response.statusCode() + ": " + response.body());
            return false;

        } catch (IOException e) {
            LOG.log(Level.SEVERE, "Failed to send contact email", e);
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}