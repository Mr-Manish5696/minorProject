package utils;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;

public final class AnalyseResumeAIManager {

    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String MODEL = "openai/gpt-oss-120b";
    private static final int MAX_ATTEMPTS = 3;
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    private static final String SYSTEM_PROMPT = "You are a resume analyzer. Compare the resume with the job description. "
            + "Return ONLY valid JSON (no markdown, no extra text) with exactly these keys: "
            + "\"user_details\" (array with one object having keys \"name\", \"contact\", \"email\", \"linkedIn\", \"location\"; "
            + "use null for any value not found), "
            + "\"score\" (integer 0-100), "
            + "\"skills\" (array of strings found in the resume), "
            + "\"matching_skills\" (array of strings present in both resume and job description), "
            + "\"missing_skills\" (array of strings required by the job description but absent from the resume; keep it concise), "
            + "\"education\" (array, one object per qualification found, each with keys "
            + "\"type\" (exactly one of \"Degree\", \"Diploma\", \"Other\"), "
            + "\"degree\" (qualification name as written, e.g. \"BCA\", \"B.Tech\", \"ITI\", \"Diploma in Civil Engineering\"), "
            + "\"institution\", "
            + "\"field_of_study\" (trade or major, e.g. \"Electrician\", \"Computer Applications\"), "
            + "\"graduation_year\" (integer or null)), "
            + "\"experience\" (array, one object per job, internship or work experience found, each with keys "
            + "\"role\" (job title), "
            + "\"company\", "
            + "\"duration\" (as written in the resume, e.g. \"Jan 2023 - Mar 2024\"), "
            + "\"description\" (max 2 sentences)), "
            + "\"summary\" (string, max 3 sentences). "
            + "Rules for education: bachelor, master and doctorate are \"Degree\"; "
            + "ITI, polytechnic and diploma courses are \"Diploma\"; school marks and certificates are \"Other\". "
            + "Never put the trade or major in the \"degree\" key. "
            + "Rules for experience: include only paid jobs, internships and training; "
            + "do not put education or personal projects in experience. "
            + "Use null for any unknown value, and [] for education or experience if none is found.";

    private static String apiKey;

    private AnalyseResumeAIManager() {
    }

    public static void configure(String groqApiKey) {
        if (groqApiKey == null || groqApiKey.isBlank()) {
            throw new IllegalStateException("AnalyseResumeAIManager: Groq API key is missing");
        }
        apiKey = groqApiKey;
    }

    public static String analyze(String resumeText, String jobDescription)
            throws IOException, InterruptedException {

        Map<String, Object> body = Map.of(
                "model", MODEL,
                "reasoning_effort", "medium",
                "response_format", Map.of("type", "json_object"),
                "messages", List.of(
                        Map.of("role", "system", "content", SYSTEM_PROMPT),
                        Map.of("role", "user", "content",
                                "Job description:\n" + jobDescription + "\n\nResume:\n" + resumeText)));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(120))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(body)))
                .build();

        HttpResponse<String> response = sendWithRetry(request);

        if (response.statusCode() != 200) {
            throw new IOException("Groq API error " + response.statusCode() + ": " + response.body());
        }

        return MAPPER.readTree(response.body())
                .at("/choices/0/message/content")
                .asText();
    }

    private static HttpResponse<String> sendWithRetry(HttpRequest request)
            throws IOException, InterruptedException {
        for (int attempt = 1;; attempt++) {
            try {
                HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
                int status = response.statusCode();
                boolean retryable = status == 429 || status >= 500;
                if (!retryable || attempt == MAX_ATTEMPTS) {
                    return response;
                }
                Thread.sleep(1500L * attempt);
            } catch (IOException e) {
                if (attempt == MAX_ATTEMPTS) {
                    throw e;
                }
                Thread.sleep(1000L * attempt);
            }
        }
    }
}
