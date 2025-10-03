package com.example.service.chat;

import com.example.service.ai.OllamaClient;
import com.example.service.ai.OllamaMessage;
import com.example.service.chat.dto.ConversationSummary;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.when;

@SpringBootTest
@AutoConfigureMockMvc
class ChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OllamaClient ollamaClient;

    @Test
    void conversationLifecycle() throws Exception {
        when(ollamaClient.systemPrompt()).thenReturn(new OllamaMessage("system", "You help"));
        when(ollamaClient.generate(org.mockito.ArgumentMatchers.any())).thenReturn("Hello there!");

        MvcResult createResult = mockMvc.perform(post("/api/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("customerName", "Jamie Fox"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerName").value("Jamie Fox"))
                .andReturn();

        ConversationSummary summary = objectMapper.readValue(
                createResult.getResponse().getContentAsString(),
                ConversationSummary.class
        );

        UUID conversationId = summary.id();
        assertThat(conversationId).isNotNull();

        mockMvc.perform(post("/api/conversations/" + conversationId + "/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "sender", "AGENT",
                                "content", "Hi Jamie, how can I help?"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sender").value("AGENT"))
                .andExpect(jsonPath("$.content").value("Hi Jamie, how can I help?"));

        mockMvc.perform(get("/api/conversations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(conversationId.toString()))
                .andExpect(jsonPath("$[0].lastMessage").value("Hi Jamie, how can I help?"));

        mockMvc.perform(get("/api/conversations/" + conversationId + "/messages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sender").value("AGENT"))
                .andExpect(jsonPath("$[0].content").value("Hi Jamie, how can I help?"));

        mockMvc.perform(post("/api/conversations/" + conversationId + "/assist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("message", "Can you draft a reply?"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sender").value("AI"))
                .andExpect(jsonPath("$.content").value("Hello there!"));

        mockMvc.perform(get("/api/conversations/" + conversationId + "/messages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sender").value("AGENT"))
                .andExpect(jsonPath("$[1].sender").value("CUSTOMER"))
                .andExpect(jsonPath("$[1].content").value("Can you draft a reply?"))
                .andExpect(jsonPath("$[2].sender").value("AI"));
    }
}
