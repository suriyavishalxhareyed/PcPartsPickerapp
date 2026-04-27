package com.suriya.pcpartspickerapp.ai;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ChatResponse {
    @SerializedName("choices")
    private List<Choice> choices;

    public String getContent() {
        if (choices != null && !choices.isEmpty()) {
            return choices.get(0).message.content;
        }
        return "";
    }

    private static class Choice {
        @SerializedName("message")
        private Message message;
    }

    private static class Message {
        @SerializedName("content")
        private String content;
    }
}
