package com.suriya.pcpartspickerapp.api;

import com.suriya.pcpartspickerapp.BuildConfig;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    // RapidAPI: Real-Time Amazon Data
    public static final String RAPIDAPI_KEY  = BuildConfig.RAPIDAPI_KEY;
    public static final String RAPIDAPI_HOST = "real-time-amazon-data.p.rapidapi.com";

    // Country code — change to "US" if you want US pricing
    public static final String COUNTRY = "IN";

    private static final String BASE_URL = "https://real-time-amazon-data.p.rapidapi.com/";
    private static Retrofit retrofit = null;

    public static PricingApiService getApiService() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(PricingApiService.class);
    }
}

