package com.fusheng.service;

import dev.langchain4j.service.spring.AiService;

//使用@AiService注解快速创建ai服务
@AiService
public interface Assistant {

    String ask(String userInput);
}
