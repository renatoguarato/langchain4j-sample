package com.example.generativechat.rag;

import java.util.List;

public interface EmbeddingClient {

    List<Float> embed(String text);
}
