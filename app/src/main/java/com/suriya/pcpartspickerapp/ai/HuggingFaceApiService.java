package com.suriya.pcpartspickerapp.ai;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface HuggingFaceApiService {

    /**
     * Calls the Hugging Face Router API (OpenAI compatible).
     * The URL is fixed at /v1/chat/completions
     */
    @POST("v1/chat/completions")
    Call<ChatResponse> chatCompletion(
            @Header("Authorization") String bearerToken,
            @Body ChatRequest request
    );
}
