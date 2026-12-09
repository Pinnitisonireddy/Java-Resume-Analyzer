
package com.example.resume;

import java.io.InputStream;
import java.util.Map;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ResumeService {

    private final ObjectMapper mapper = new ObjectMapper();

    public String extractText(MultipartFile file) throws Exception {
        try (InputStream input = file.getInputStream();
             PDDocument document = PDDocument.load(input)) {

            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    public String analyzeResume(String resumeText, String jobDescription)
            throws Exception {

        String apiKey = System.getenv("GROQ_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Groq API key is missing.");
        }

        String prompt = """
                Analyze the resume against the job description.

                Resume:
                %s

                Job Description:
                %s

                Give:
                1. Resume match score out of 100.
                2. Matching skills.
                3. Missing skills.
                4. Strengths.
                5. Suggestions for improvement.

                Use simple and clear language.
                """.formatted(resumeText, jobDescription);

        Map<String, Object> requestBody = Map.of(
                "model", "llama-3.3-70b-versatile",
                "messages", new Object[]{
                        Map.of("role", "user", "content", prompt)
                },
                "temperature", 0.3
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        String json = mapper.writeValueAsString(requestBody);

        HttpEntity<String> request =
                new HttpEntity<>(json, headers);

        RestTemplate restTemplate = new RestTemplate();

        String response = restTemplate.postForObject(
                "https://api.groq.com/openai/v1/chat/completions",
                request,
                String.class
        );

        JsonNode root = mapper.readTree(response);

        return root.path("choices")
                .path(0)
                .path("message")
                .path("content")
                .asText();
    }
}


