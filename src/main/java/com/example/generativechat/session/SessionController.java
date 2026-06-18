package com.example.generativechat.session;

import com.example.generativechat.session.dto.CreateSessionRequest;
import com.example.generativechat.session.dto.SessionMessageResponse;
import com.example.generativechat.session.dto.SessionPageResponse;
import com.example.generativechat.session.dto.SessionResponse;
import com.example.generativechat.session.dto.UpdateSessionRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chat/sessions")
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping
    public ResponseEntity<SessionResponse> create(@RequestBody(required = false) CreateSessionRequest request) {
        String title = request != null ? request.title() : null;
        ChatSession session = sessionService.create(title);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(session, 0));
    }

    @GetMapping
    public ResponseEntity<SessionPageResponse> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        SessionPage sessionPage = sessionService.listAll(page, size);
        List<SessionResponse> content = sessionPage.content().stream()
                .map(s -> toResponse(s, sessionService.getMessageCount(s.id())))
                .toList();
        return ResponseEntity.ok(new SessionPageResponse(
                content,
                sessionPage.page(),
                sessionPage.size(),
                sessionPage.totalElements(),
                sessionPage.totalPages()
        ));
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<SessionResponse> getById(@PathVariable UUID sessionId) {
        ChatSession session = sessionService.getById(sessionId);
        long messageCount = sessionService.getMessageCount(sessionId);
        return ResponseEntity.ok(toResponse(session, messageCount));
    }

    @PatchMapping("/{sessionId}")
    public ResponseEntity<SessionResponse> updateTitle(
            @PathVariable UUID sessionId,
            @Valid @RequestBody UpdateSessionRequest request) {
        ChatSession session = sessionService.updateTitle(sessionId, request.title());
        long messageCount = sessionService.getMessageCount(sessionId);
        return ResponseEntity.ok(toResponse(session, messageCount));
    }

    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Void> delete(@PathVariable UUID sessionId) {
        sessionService.delete(sessionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{sessionId}/messages")
    public ResponseEntity<List<SessionMessageResponse>> getMessages(@PathVariable UUID sessionId) {
        List<ChatMessageEntity> messages = sessionService.getMessages(sessionId);
        List<SessionMessageResponse> response = messages.stream()
                .map(m -> new SessionMessageResponse(m.id(), m.role(), m.content(), m.createdAt()))
                .toList();
        return ResponseEntity.ok(response);
    }

    private SessionResponse toResponse(ChatSession session, long messageCount) {
        return new SessionResponse(
                session.id(),
                session.title(),
                session.createdAt(),
                session.updatedAt(),
                messageCount
        );
    }
}
