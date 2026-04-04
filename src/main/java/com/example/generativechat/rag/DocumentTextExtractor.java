package com.example.generativechat.rag;

import com.example.generativechat.config.AiProperties;
import com.example.generativechat.exception.DocumentIngestionException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Component
public class DocumentTextExtractor {

    private final AiProperties aiProperties;

    public DocumentTextExtractor(AiProperties aiProperties) {
        this.aiProperties = aiProperties;
    }

    public String extract(MultipartFile file) {
        validate(file);
        try {
            return new String(file.getBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new DocumentIngestionException("Falha ao ler o arquivo enviado.", ex);
        }
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new DocumentIngestionException("Envie um arquivo nao vazio para indexacao.");
        }

        String filename = file.getOriginalFilename();
        if (!StringUtils.hasText(filename)) {
            throw new DocumentIngestionException("O arquivo enviado precisa ter nome.");
        }

        String contentType = file.getContentType();
        if (StringUtils.hasText(contentType) && aiProperties.getRag().getIngestion().getSupportedContentTypes().contains(contentType)) {
            return;
        }

        String lowercase = filename.toLowerCase(Locale.ROOT);
        if (lowercase.endsWith(".txt") || lowercase.endsWith(".md") || lowercase.endsWith(".json")
                || lowercase.endsWith(".csv") || lowercase.endsWith(".xml")) {
            return;
        }

        throw new DocumentIngestionException("Tipo de arquivo nao suportado para indexacao: " + contentType);
    }
}
