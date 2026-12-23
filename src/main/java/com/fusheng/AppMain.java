package com.fusheng;

import dev.langchain4j.model.openai.OpenAiChatModel;

public class AppMain {
    public static void main(String[] args) {
        OpenAiChatModel model = OpenAiChatModel.builder()
                .apiKey(System.getenv("OPENAI_API_KEY"))
                .baseUrl()
                .modelName()
                .build();
    }
}
