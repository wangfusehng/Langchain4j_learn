package com.fusheng.service;

import reactor.core.publisher.Flux;

public interface StreamingAiServiceDemo {
    Flux<String> chat(String userMessage);
}
