package com.fusheng.controller;

import com.fusheng.service.BaseChat;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BaseChatController {

    @Resource
    private BaseChat baseChat;

    @GetMapping("/chat")
    public String chat(@RequestParam("input") String input) {
        return baseChat.ChatWithModel(input);
    }
}
