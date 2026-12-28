//package com.fusheng.config;
//
//import dev.langchain4j.model.openai.OpenAiChatModel;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
// //会和自动配置创建的模型冲突(单例)
//@Configuration
//public class ModelConfig {
//
//    @Value("${langchain4j.open-ai.chat-model.api-key}")
//    private String apiKey;
//
//    @Value("${langchain4j.open-ai.chat-model.model-name}")
//    private String modelName;
//
//    @Value("${langchain4j.open-ai.chat-model.base-url}")
//    private String baseUrl;
//
//    @Bean
//    public OpenAiChatModel chatModel() {
//        return OpenAiChatModel.builder()
//                .apiKey(apiKey)
//                .modelName(modelName)
//                .baseUrl(baseUrl)
//                .build();
//    }
//}
//
