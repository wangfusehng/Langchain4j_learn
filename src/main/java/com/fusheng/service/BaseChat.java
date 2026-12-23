package com.fusheng.service;

import dev.langchain4j.model.openai.OpenAiChatModel;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class BaseChat {

    @Resource
    OpenAiChatModel chatModel;

    public String ChatWithModel(String input) {
        return chatModel.chat(input);
    }
}
