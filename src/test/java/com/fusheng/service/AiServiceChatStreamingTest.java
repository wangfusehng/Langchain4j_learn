package com.fusheng.service;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.StreamingChatResponseHandler;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verifyNoInteractions;

class AiServiceChatStreamingTest {

    private AiServiceChat service;
    private OpenAiStreamingChatModel model;
    private CompletableFuture<StreamingChatResponseHandler> handler;

    @BeforeEach
    void setUp() {
        model = spy(OpenAiStreamingChatModel.builder()
                .apiKey("test-key").modelName("test-model")
                .baseUrl("http://localhost:1/v1").build());
        handler = new CompletableFuture<>();
        // 替换网络调用，由测试逐段推送模型响应。
        doAnswer(invocation -> {
            handler.complete(invocation.getArgument(1));
            return null;
        }).when(model).chat(any(ChatRequest.class), any(StreamingChatResponseHandler.class));
        service = new AiServiceChat();
        service.streamingChatModel = model;
    }

    @Test
    void emitsChunksBeforeModelCompletesAndStartsOnlyOnSubscription() throws Exception {
        Flux<String> stream = service.streamChat("hello");
        verifyNoInteractions(model);

        List<String> chunks = new CopyOnWriteArrayList<>();
        AtomicBoolean completed = new AtomicBoolean();
        CompletableFuture<Throwable> error = new CompletableFuture<>();
        var subscription = stream.subscribe(chunks::add, error::complete, () -> completed.set(true));
        try {
            StreamingChatResponseHandler callback = handler.get(2, TimeUnit.SECONDS);
            callback.onPartialResponse("你");
            assertThat(chunks).containsExactly("你");
            assertThat(completed).isFalse();

            callback.onPartialResponse("好");
            callback.onCompleteResponse(ChatResponse.builder().aiMessage(AiMessage.from("你好")).build());
            assertThat(chunks).containsExactly("你", "好");
            assertThat(completed).isTrue();
            assertThat(error).isNotDone();
        } finally {
            subscription.dispose();
        }
    }

    @Test
    void propagatesModelErrorsToSubscriber() throws Exception {
        CompletableFuture<Throwable> error = new CompletableFuture<>();
        var subscription = service.streamChat("hello").subscribe(ignored -> {}, error::complete);
        try {
            RuntimeException failure = new RuntimeException("stream failed");
            handler.get(2, TimeUnit.SECONDS).onError(failure);
            assertThat(error.get(2, TimeUnit.SECONDS)).isSameAs(failure);
        } finally {
            subscription.dispose();
        }
    }
}
