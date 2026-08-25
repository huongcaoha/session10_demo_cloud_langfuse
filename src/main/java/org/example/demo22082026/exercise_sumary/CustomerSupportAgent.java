package org.example.demo22082026.exercise_sumary;

import dev.langchain4j.model.chat.ChatLanguageModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;
import java.util.Scanner;
import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class CustomerSupportAgent implements CommandLineRunner {

    public static String promptTemplate = "" ;
    private final ChatLanguageModel chatLanguageModel;

    @Value("${langfuse.public-key}")
    private String langfusePublicKey;

    @Value("${langfuse.secret-key}")
    private String langfuseSecretKey;

    @Value("${langfuse.base_url}")
    private String langfuseBaseUrl;
    public CustomerSupportAgent(ChatLanguageModel chatLanguageModel) {
        this.chatLanguageModel = chatLanguageModel;
    }

    @Override
    public void run(String... args) throws Exception {


        // 1. Lấy Prompt từ xa (Prompt Management qua API Langfuse)
        System.out.print("[Langfuse] Đang tải prompt 'rikkei-support-prompt' từ server... ");
         promptTemplate = fetchPromptFromLangfuse("MyChatBot");
        if (promptTemplate == null || promptTemplate.isBlank()) {
            System.out.println("Thất bại! Dùng prompt mặc định.");
        }

    }

    /**
     * Hàm gọi API trực tiếp lên Langfuse để tải cấu hình Prompt về (Không hard-code)
     */
    private String fetchPromptFromLangfuse(String promptName) {
        try {
            // Xác thực Basic Auth bằng Public Key và Secret Key
            String auth = langfusePublicKey + ":" + langfuseSecretKey;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());

            // Xây dựng request GET đến endpoint v2/prompts
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI(langfuseBaseUrl + "/api/public/v2/prompts/" + promptName))
                    .header("Authorization", "Basic " + encodedAuth)
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(response.body());
                // Truy xuất nội dung prompt từ JSON trả về (Langfuse v2 API trả về trực tiếp object, không bọc trong data)
                return root.path("prompt").asText();
            } else {
                System.err.println(" (API trả về HTTP " + response.statusCode() + ") ");
            }
        } catch (Exception e) {
            System.err.println(" Lỗi khi gọi Langfuse API: " + e.getMessage());
        }
        return null;
    }
}
