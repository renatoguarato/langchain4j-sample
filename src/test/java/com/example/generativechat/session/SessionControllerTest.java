package com.example.generativechat.session;

import com.example.generativechat.exception.ResourceNotFoundException;
import com.example.generativechat.session.dto.CreateSessionRequest;
import com.example.generativechat.session.dto.UpdateSessionRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SessionController.class)
class SessionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SessionService sessionService;

    @Test
    void shouldCreateSessionWithTitle() throws Exception {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        ChatSession session = new ChatSession(id, "My Chat", now, now);
        when(sessionService.create("My Chat")).thenReturn(session);
        when(sessionService.getMessageCount(id)).thenReturn(0L);

        mockMvc.perform(post("/api/v1/chat/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateSessionRequest("My Chat"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.title").value("My Chat"));
    }

    @Test
    void shouldCreateSessionWithoutTitle() throws Exception {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        ChatSession session = new ChatSession(id, null, now, now);
        when(sessionService.create(null)).thenReturn(session);
        when(sessionService.getMessageCount(id)).thenReturn(0L);

        mockMvc.perform(post("/api/v1/chat/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.title").isEmpty());
    }

    @Test
    void shouldListSessions() throws Exception {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        ChatSession session = new ChatSession(id, "Chat 1", now, now);
        SessionPage page = new SessionPage(List.of(session), 0, 20, 1, 1);
        when(sessionService.listAll(0, 20)).thenReturn(page);
        when(sessionService.getMessageCount(id)).thenReturn(3L);

        mockMvc.perform(get("/api/v1/chat/sessions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(id.toString()))
                .andExpect(jsonPath("$.content[0].messageCount").value(3))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    void shouldGetSessionById() throws Exception {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        ChatSession session = new ChatSession(id, "My Session", now, now);
        when(sessionService.getById(id)).thenReturn(session);
        when(sessionService.getMessageCount(id)).thenReturn(5L);

        mockMvc.perform(get("/api/v1/chat/sessions/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.title").value("My Session"))
                .andExpect(jsonPath("$.messageCount").value(5));
    }

    @Test
    void shouldReturn404ForNonExistingSession() throws Exception {
        UUID id = UUID.randomUUID();
        when(sessionService.getById(id)).thenThrow(new ResourceNotFoundException("Session not found: " + id));

        mockMvc.perform(get("/api/v1/chat/sessions/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateSessionTitle() throws Exception {
        UUID id = UUID.randomUUID();
        Instant now = Instant.now();
        ChatSession updated = new ChatSession(id, "New Title", now, now);
        when(sessionService.updateTitle(id, "New Title")).thenReturn(updated);
        when(sessionService.getMessageCount(id)).thenReturn(2L);

        mockMvc.perform(patch("/api/v1/chat/sessions/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateSessionRequest("New Title"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New Title"));
    }

    @Test
    void shouldDeleteSession() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/chat/sessions/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturn404WhenDeletingNonExistingSession() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ResourceNotFoundException("Session not found: " + id))
                .when(sessionService).delete(id);

        mockMvc.perform(delete("/api/v1/chat/sessions/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldGetMessages() throws Exception {
        UUID sessionId = UUID.randomUUID();
        UUID msgId = UUID.randomUUID();
        Instant now = Instant.now();
        ChatMessageEntity msg = new ChatMessageEntity(msgId, sessionId, "USER", "Hello", now);
        when(sessionService.getMessages(sessionId)).thenReturn(List.of(msg));

        mockMvc.perform(get("/api/v1/chat/sessions/{id}/messages", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(msgId.toString()))
                .andExpect(jsonPath("$[0].role").value("USER"))
                .andExpect(jsonPath("$[0].content").value("Hello"));
    }

    @Test
    void shouldReturn404ForMessagesOfNonExistingSession() throws Exception {
        UUID id = UUID.randomUUID();
        when(sessionService.getMessages(id)).thenThrow(new ResourceNotFoundException("Session not found: " + id));

        mockMvc.perform(get("/api/v1/chat/sessions/{id}/messages", id))
                .andExpect(status().isNotFound());
    }
}
