package com.example.generativechat.rag;

import com.example.generativechat.config.AiProperties;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TextChunker {

    private final AiProperties aiProperties;

    public TextChunker(AiProperties aiProperties) {
        this.aiProperties = aiProperties;
    }

    public List<String> chunk(String text) {
        String normalized = normalize(text);
        if (normalized.isEmpty()) {
            return List.of();
        }

        int maxCharacters = aiProperties.getRag().getChunking().getMaxCharacters();
        int overlap = Math.min(aiProperties.getRag().getChunking().getOverlapCharacters(), maxCharacters / 2);
        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < normalized.length()) {
            int end = Math.min(start + maxCharacters, normalized.length());
            if (end < normalized.length()) {
                int adjusted = normalized.lastIndexOf(' ', end);
                if (adjusted > start + (maxCharacters / 2)) {
                    end = adjusted;
                }
            }

            chunks.add(normalized.substring(start, end).trim());
            if (end >= normalized.length()) {
                break;
            }
            start = Math.max(end - overlap, start + 1);
        }
        return chunks.stream().filter(chunk -> !chunk.isBlank()).toList();
    }

    private String normalize(String text) {
        return text == null ? "" : text.replace("\r", "").replaceAll("\\n{3,}", "\n\n").trim();
    }
}
