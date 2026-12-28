package com.fusheng;

import com.fusheng.service.AiServiceChat;
import com.fusheng.service.Assistant;
import com.fusheng.service.BaseChat;
import dev.langchain4j.model.chat.ChatModel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {
        "langchain4j.open-ai.chat-model.api-key=test-key",
        "langchain4j.open-ai.chat-model.model-name=test-model",
        "langchain4j.open-ai.chat-model.base-url=http://localhost:1/v1",
        "langchain4j.open-ai.streaming-chat-model.api-key=test-key",
        "langchain4j.open-ai.streaming-chat-model.model-name=test-model",
        "langchain4j.open-ai.streaming-chat-model.base-url=http://localhost:1/v1"
})
class ApplicationContextTest {

    @Autowired
    private ApplicationContext context;

    @Test
    void autoConfiguredModelIsUniqueAndServicesAreAvailable() {
        assertThat(context.getBeansOfType(ChatModel.class)).containsOnlyKeys("openAiChatModel");
        assertThat(context.getBean(Assistant.class)).isNotNull();
        assertThat(context.getBean(BaseChat.class)).isNotNull();
        assertThat(context.getBean(AiServiceChat.class)).isNotNull();
    }
}
