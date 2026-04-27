package com.suriya.pcpartspickerapp.api;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Query;

public interface PricingApiService {
    /**
     * Fetches product offers (with live prices) from RapidAPI's real-time Amazon Data endpoint.
     *
     * @param apiKey  Your x-rapidapi-key header
     * @param host    The x-rapidapi-host header
     * @param asin    The Amazon ASIN for the product
     * @param country Country code (e.g. "IN" for India, "US" for USA)
     */
    @GET("product-offers")
    Call<PriceResponse> getLivePrice(
            @Header("x-rapidapi-key")  String apiKey,
            @Header("x-rapidapi-host") String host,
            @Query("asin")    String asin,
            @Query("country") String country,
            @Query("limit")   String limit,
            @Query("page")    String page
    );

    /**
     * Searches Amazon for products matching the given query.
     *
     * @param apiKey  Your x-rapidapi-key header
     * @param host    The x-rapidapi-host header
     * @param query   The search term (e.g. "gaming cpu processor")
     * @param page    Page number (start at 1)
     * @param country Country code (e.g. "US")
     */
    @GET("search")
    Call<SearchResponse> searchProducts(
            @Header("x-rapidapi-key")  String apiKey,
            @Header("x-rapidapi-host") String host,
            @Query("query")   String query,
            @Query("page")    String page,
            @Query("country") String country
    );
}
