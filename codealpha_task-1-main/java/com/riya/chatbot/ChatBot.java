package com.riya.chatbot;

public class ChatBot {
    public static String getResponse(String input) {
        return GeminiClient.getGeminiResponse(input);
    }
}
