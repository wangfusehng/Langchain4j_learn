package com.fusheng.service;


import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AssistantTest {
    @Resource
    private Assistant assistant;
    @Test
    void ask() {
        String resp = assistant.ask("你是谁？");
        System.out.println(resp);
    }
}
