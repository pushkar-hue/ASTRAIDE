package com.astra.ide.ai;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.SwingWorker;

/**
 * AI Assistant using Groq API (OpenAI Compatible)
 * NO-DEPENDENCY VERSION: Uses standard Java Strings instead of org.json
 */
public class AIAssistant {
    
    // Groq API Endpoint
    private static final String GROQ_API_ENDPOINT = "https://api.groq.com/openai/v1/chat/completions";
    // We use Llama 3.3 70B as it is currently the most versatile/balanced model on Groq
    private static final String GROQ_MODEL = "llama-3.3-70b-versatile";
    
    private String apiKey;
    
    public AIAssistant(String apiKey) {
        this.apiKey = (apiKey != null) ? apiKey.trim() : "";
    }
    
    public void analyzeError(String sourceCode, String errorMessage, AICallback callback) {
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return getAIHint(sourceCode, errorMessage);
            }
            
            @Override
            protected void done() {
                try {
                    String hint = get();
                    if (hint == null || hint.isEmpty()) {
                        callback.onError("AI returned empty response");
                    } else {
                        callback.onSuccess(hint);
                    }
                } catch (Exception e) {
                    callback.onError(e.getMessage());
                }
            }
        }.execute();
    }
    
    public void askCodeQuestion(String sourceCode, String userQuestion, AICallback callback) {
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                StringBuilder prompt = new StringBuilder();
                prompt.append("You are a helpful Java computer science tutor. ");
                prompt.append("A student has asked the following question about their code:\n\n");
                prompt.append("Question: \"").append(userQuestion).append("\"\n\n");
                
                if (sourceCode != null && !sourceCode.isEmpty()) {
                    prompt.append("Student's Code:\n").append(sourceCode).append("\n\n");
                }
                
                prompt.append("Answer clearly and concisely. If explaining a concept, keep it simple.");
                
                String jsonBody = createJSONRequest(prompt.toString());
                return sendRequest(jsonBody);
            }
            
            @Override
            protected void done() {
                try {
                    String answer = get();
                    callback.onSuccess(answer);
                } catch (Exception e) {
                    callback.onError(e.getMessage());
                }
            }
        }.execute();
    }

    private String sendRequest(String jsonBody) throws Exception {
        if (apiKey.isEmpty()) {
            throw new Exception("API Key is missing. Go to AI Assistant > Setup API Key");
        }

        URL url = new URL(GROQ_API_ENDPOINT);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + apiKey);
        conn.setDoOutput(true);
        
        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }
        
        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            String errorDetails = "Server Error " + responseCode;
            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getErrorStream()))) {
                StringBuilder errorSb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) errorSb.append(line);
                String rawError = errorSb.toString();
                
                Matcher m = Pattern.compile("\"message\":\\s*\"(.*?)\"").matcher(rawError);
                if (m.find()) {
                    errorDetails = "Groq API Error: " + m.group(1);
                } else {
                    // Fallback if message not found, print raw error
                    errorDetails = "Groq Error: " + rawError;
                }
            } catch (Exception ignored) {}
            throw new Exception(errorDetails);
        }
        
        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }
        
        return extractTextFromResponse(response.toString());
    }

    private String getAIHint(String sourceCode, String errorMessage) throws Exception {
        String prompt = buildPrompt(sourceCode, errorMessage);
        String jsonBody = createJSONRequest(prompt);
        return sendRequest(jsonBody);
    }
    
    // --- FIXED METHOD HERE ---
    private String createJSONRequest(String prompt) {
        String escapedPrompt = prompt
            .replace("\\", "\\\\")   // Escape backslashes first!
            .replace("\"", "\\\"")   // Escape quotes
            .replace("\n", "\\n")   // Escape newlines
            .replace("\r", "")      // Remove carriage returns
            .replace("\t", "\\t");  // FIXED: Escape tabs

        return "{" +
               "  \"model\": \"" + GROQ_MODEL + "\"," +
               "  \"messages\": [{" +
               "    \"role\": \"user\"," +
               "    \"content\": \"" + escapedPrompt + "\"" +
               "  }]" +
               "}";
    }

    private String extractTextFromResponse(String jsonResponse) {
        Pattern pattern = Pattern.compile("\"content\":\\s*\"(.*?)\"");
        Matcher matcher = pattern.matcher(jsonResponse);
        
        if (matcher.find()) {
            String raw = matcher.group(1);
            return raw.replace("\\n", "\n")
                      .replace("\\\"", "\"")
                      .replace("\\t", "\t");
        }
        return "Could not parse AI response.";
    }
    
    private String buildPrompt(String sourceCode, String errorMessage) {
        String cleanError = cleanErrorMessage(errorMessage);
        int errorLine = extractLineNumber(errorMessage);
        String relevantCode = extractRelevantCode(sourceCode, errorLine);
        
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are a helpful Java programming tutor. A student has this compiler error:\n");
        prompt.append(cleanError).append("\n\n");
        if (!relevantCode.isEmpty()) {
            prompt.append("Code at line " + errorLine + ":\n").append(relevantCode).append("\n\n");
        }
        prompt.append("Focus ONLY on the specific compiler error message above. ");
        prompt.append("Explain clearly what syntax is missing or wrong in 1 sentence. ");
        prompt.append("Do not provide the full corrected code, just a hint.");
        return prompt.toString();
    }
    
    private String cleanErrorMessage(String errorMessage) {
        String[] lines = errorMessage.split("\n");
        StringBuilder cleaned = new StringBuilder();
        for (String line : lines) {
            if (!line.trim().isEmpty() && !line.startsWith("^") && !line.contains("error:")) {
               // Skip irrelevant lines
            }
            if (line.contains("error")) cleaned.append(line).append(" ");
        }
        return cleaned.toString();
    }
    
    private int extractLineNumber(String errorMessage) {
        Pattern pattern = Pattern.compile(":(\\d+):");
        Matcher matcher = pattern.matcher(errorMessage);
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : -1;
    }
    
    private String extractRelevantCode(String sourceCode, int errorLine) {
        if (errorLine <= 0) return "";
        String[] lines = sourceCode.split("\n");
        if (errorLine > lines.length) return "";
        int start = Math.max(0, errorLine - 2);
        int end = Math.min(lines.length, errorLine + 1);
        StringBuilder relevant = new StringBuilder();
        for (int i = start; i < end; i++) relevant.append(lines[i]).append("\n");
        return relevant.toString();
    }
    
    public interface AICallback {
        void onSuccess(String hint);
        void onError(String errorMessage);
    }
}