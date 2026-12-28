package com.fusheng.service;

import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class AiServiceChat {
    @Resource
    OpenAiChatModel chatModel;
    @Resource
    OpenAiStreamingChatModel streamingChatModel;

    public String chat(String userInput){
        AiServiceDemo aiServiceDemo = AiServices.create(AiServiceDemo.class,chatModel);
        String response = aiServiceDemo.chat(userInput);
        return response;
    }
    //使用流式输出模型聊天
    public Flux<String> streamChat(String userInput) {
        // 订阅时发起请求，每收到一段模型输出就向下游发送。
        return Flux.defer(() -> AiServices.builder(StreamingAiServiceDemo.class)
                .streamingChatModel(streamingChatModel)
                .build()
                .chat(userInput));
    }

}
