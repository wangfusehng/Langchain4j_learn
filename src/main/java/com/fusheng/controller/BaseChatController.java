package com.fusheng.controller;

import com.fusheng.service.AiServiceChat;
import com.fusheng.service.BaseChat;
import jakarta.annotation.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

@RestController
public class BaseChatController {

    @Resource
    private BaseChat baseChat;
    @Resource
    private AiServiceChat aiServiceChat;

    @GetMapping("/chat")
    public Mono<String> chat(@RequestParam("input") String input) {
        // 同步模型调用需要在允许阻塞的线程上执行。
        return Mono.fromCallable(() -> baseChat.ChatWithModel(input))
                .subscribeOn(Schedulers.boundedElastic());
    }
    @GetMapping("/aiservice")
    public Mono<String> aiservicechat(@RequestParam("input") String input){
        return Mono.fromCallable(() -> aiServiceChat.chat(input))
                .subscribeOn(Schedulers.boundedElastic());
    }

//    @GetMapping(value = "/aiservice/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @GetMapping(value = "/aiservice/stream", produces = "text/html;charset=utf-8")
    public Flux<String> streamChat(@RequestParam("input") String input) {
        return aiServiceChat.streamChat(input);
    }
}
