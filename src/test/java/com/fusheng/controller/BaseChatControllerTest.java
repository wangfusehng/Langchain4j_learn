package com.fusheng.controller;

import com.fusheng.service.AiServiceChat;
import com.fusheng.service.BaseChat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.http.MediaType;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebFluxTest(BaseChatController.class)
class BaseChatControllerTest {

    @Autowired
    private WebTestClient client;

    @MockitoBean
    private BaseChat baseChat;

    @MockitoBean
    private AiServiceChat aiServiceChat;

    @ParameterizedTest
    @ValueSource(strings = {"/chat", "/aiservice"})
    void synchronousCallsRunOutsideNonBlockingThreads(String path) {
        if (path.equals("/chat")) {
            when(baseChat.ChatWithModel("hello")).thenAnswer(invocation -> blockingResponse());
        } else {
            when(aiServiceChat.chat("hello")).thenAnswer(invocation -> blockingResponse());
        }

        client
                .get().uri(path + "?input=hello")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class).isEqualTo("reply");

        if (path.equals("/chat")) {
            verify(baseChat).ChatWithModel("hello");
        } else {
            verify(aiServiceChat).chat("hello");
        }
    }

    @Test
    void streamsTextAsServerSentEvents() {
        when(aiServiceChat.streamChat("hello")).thenReturn(Flux.just("你", "好"));

        var result = client.get().uri("/aiservice/stream?input=hello")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM)
                .returnResult(String.class);

        assertThat(result.getResponseBody().collectList().block(Duration.ofSeconds(2)))
                .containsExactly("你", "好");
        verify(aiServiceChat).streamChat("hello");
    }

    private String blockingResponse() {
        assertThat(Schedulers.isInNonBlockingThread()).isFalse();
        // 模拟同步客户端内部的阻塞等待，不请求外部模型。
        return Mono.delay(Duration.ofMillis(10)).map(ignored -> "reply")
                .block(Duration.ofSeconds(2));
    }
}
