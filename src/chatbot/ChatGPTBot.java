package chatbot;

import java.net.http.*;
import java.net.URI;

public class ChatGPTBot implements Chatbot {
    private String apiKey;
    private HttpClient client;

    public ChatGPTBot(String apiKey) {
        this.apiKey = apiKey;
        this.client = HttpClient.newHttpClient();
    }

    @Override
    public String getResponse(String userMessage) {
        try {
            // Check if API key is set
            // The placeholder 'your-api-key-here' from the prompt is treated as an invalid key.
            if (apiKey == null || apiKey.equals("your-api-key-here") || apiKey.trim().isEmpty() || apiKey.equals("your-api-key-here")) {
                return getFallbackResponse();
            }

            String url = "https://api.openai.com/v1/chat/completions";

            // Prepare the request body
            String json = "{"
                    + "\"model\": \"gpt-3.5-turbo\","
                    + "\"messages\": [{\"role\": \"user\", \"content\": \"" + escapeJson(userMessage) + "\"}],"
                    + "\"temperature\": 0.7,"
                    + "\"max_tokens\": 500"
                    + "}";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                // Simplified JSON parsing for demonstration purposes
                String responseBody = response.body();
                int start = responseBody.indexOf("\"content\":\"") + 11;
                int end = responseBody.indexOf("\"", start);

                if (start > 10 && end > start) {
                    String content = responseBody.substring(start, end);
                    // Decode common JSON escape sequences
                    content = content.replace("\\n", "\n")
                            .replace("\\\"", "\"")
                            .replace("\\\\", "\\");
                    return content;
                }
            } else {
                return "AI Service Error: HTTP Status " + response.statusCode() + ". Using fallback response.";
            }

            return getFallbackResponse();

        } catch (Exception e) {
            System.err.println("API Call Failed: " + e.getMessage());
            e.printStackTrace();
            return getFallbackResponse();
        }
    }

    private String escapeJson(String input) {
        return input.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private String getFallbackResponse() {
        String[] responses = {
                "I'm here to help with DevSync Portal questions! You can ask me about projects, tasks, or user management.",
                "I'm currently in offline mode. For full AI functionality, please set up your OpenAI API key.",
                "Need help with your dashboard? I can guide you through project management features.",
                "Try asking about how to create a project, assign tasks, or manage team members.",
                "I can help you with project tracking, task assignments, and team collaboration in DevSync Portal."
        };
        return responses[(int)(Math.random() * responses.length)];
    }

    // Fallback bot for when API is not available
    public static Chatbot getFallbackBot() {
        return new Chatbot() {
            @Override
            public String getResponse(String userMessage) {
                return new ChatGPTBot("").getFallbackResponse();
            }
        };
    }
}