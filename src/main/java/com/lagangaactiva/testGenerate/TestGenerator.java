package com.lagangaactiva.testGenerate;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

public class TestGenerator {
    //does not let me push with the key
    private static final String API_KEY = "private static final String API_KEY = "API_KEY_REMOVED_FOR_SECURITY";
    private static final String URL = "https://api.openai.com/v1/chat/completions";
    private final OkHttpClient client = new OkHttpClient.Builder()
    .callTimeout(60, java.util.concurrent.TimeUnit.SECONDS).build();
    private final ObjectMapper mapper = new ObjectMapper();
    public String generateTest(String controllerCode, String className, String previousError) {
        try {
            String prompt = buildPrompt(controllerCode, className, previousError);

            String body = mapper.writeValueAsString(
                    mapper.createObjectNode().put("model", "gpt-4o").put("max_tokens", 4096).set("messages", mapper.createArrayNode()
                     .add(mapper.createObjectNode().put("role", "system").put("content", "You are a Spring Boot testing expert. Return ONLY Java code, no explanations, no markdown.")).add(mapper.createObjectNode()
                     .put("role", "user").put("content", prompt))));
            Request request = new Request.Builder()
                    .url(URL)
                    .post(RequestBody.create(body, MediaType.get("application/json")))
                    .header("Authorization", "Bearer " + API_KEY)
                    .header("Content-Type", "application/json")
                    .build();
            try (Response response = client.newCall(request).execute()) {
                String responseBody = response.body().string();
                JsonNode json = mapper.readTree(responseBody);
                return json
                        .get("choices")
                        .get(0)
                        .get("message")
                        .get("content")
                        .asText();
            }

        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String buildPrompt(String controllerCode,
                               String className,
                               String previousError) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Generate a COMPLETE, COMPILABLE @SpringBootTest ");
        prompt.append("integration test for this REST controller.\n\n");
        prompt.append("RULES:\n");
        prompt.append("- Use @SpringBootTest and @AutoConfigureMockMvc\n");
        prompt.append("- Use MockMvc for HTTP calls\n");
        prompt.append("- Test every endpoint: happy path + error cases\n");
        prompt.append("- Use @BeforeEach to set up test data\n");
        prompt.append("- The test MUST compile with no errors\n");
        prompt.append("- Return ONLY the Java code, no explanation\n\n");
        if (previousError != null && !previousError.isEmpty()) {
            prompt.append("IMPORTANT: Previous test had this error:\n");
            prompt.append(previousError);
            prompt.append("\nFix that error in this new version.\n\n");
        }
        prompt.append("Controller code:\n\n");
        prompt.append(controllerCode);
        return prompt.toString();
    }
}
