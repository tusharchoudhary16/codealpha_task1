package com.riya.chatbot;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class GeminiClient {
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent";
    private static String API_KEY;

    static {
        try (InputStream input = GeminiClient.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            Properties prop = new Properties();
            if (input == null) throw new RuntimeException("config.properties not found");
            prop.load(input);
            API_KEY = prop.getProperty("GEMINI_API_KEY");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String getGeminiResponse(String userMessage) {
        try {
            URL url = new URL(API_URL + "?key=" + API_KEY);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("POST");
            con.setRequestProperty("Content-Type", "application/json");
            con.setDoOutput(true);

            String jsonInputString = """
                {
                    "contents": [
                        {
                            "parts": [{"text": "%s"}]
                        }
                    ]
                }
                """.formatted(userMessage);

            try (OutputStream os = con.getOutputStream()) {
                byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(con.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }

                JsonObject jsonObject = JsonParser.parseString(response.toString()).getAsJsonObject();
                JsonArray candidates = jsonObject.getAsJsonArray("candidates");
                if (candidates.size() > 0) {
                    JsonObject message = candidates.get(0).getAsJsonObject().getAsJsonObject("content");
                    JsonArray parts = message.getAsJsonArray("parts");
                    return parts.get(0).getAsJsonObject().get("text").getAsString();
                } else {
                    return "No response from Gemini.";
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "Error communicating with Gemini: " + e.getMessage();
        }
    }
}
