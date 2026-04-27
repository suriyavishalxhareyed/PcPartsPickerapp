package com.suriya.pcpartspickerapp.ai;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class HuggingFaceRequest {

    @SerializedName("inputs")
    private String inputs;

    @SerializedName("parameters")
    private Parameters parameters;

    public HuggingFaceRequest(String inputs) {
        this.inputs = inputs;
        this.parameters = new Parameters();
    }

    public static class Parameters {
        @SerializedName("max_new_tokens")
        private int maxNewTokens = 1024;

        @SerializedName("temperature")
        private float temperature = 0.7f;

        @SerializedName("return_full_text")
        private boolean returnFullText = false;
    }
}
