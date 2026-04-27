package com.suriya.pcpartspickerapp.ai;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class HuggingFaceResponse {

    // The API returns a JSON array, so this represents one item in the array.
    @SerializedName("generated_text")
    private String generatedText;

    public String getGeneratedText() {
        return generatedText;
    }
}
