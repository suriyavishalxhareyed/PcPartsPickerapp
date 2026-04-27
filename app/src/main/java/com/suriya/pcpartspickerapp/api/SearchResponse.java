package com.suriya.pcpartspickerapp.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Matches the JSON response from:
 * GET https://real-time-amazon-data.p.rapidapi.com/search
 *
 * Top-level: { "status": "OK", "data": { "products": [ ... ] } }
 * products[i]: { "asin", "product_title", "product_price", "product_star_rating", "product_photo", "product_url" }
 */
public class SearchResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("data")
    private Data data;

    public String getStatus() { return status; }
    public Data getData() { return data; }

    public static class Data {
        @SerializedName("products")
        private List<SearchProduct> products;

        public List<SearchProduct> getProducts() { return products; }
    }

    public static class SearchProduct {
        @SerializedName("asin")
        private String asin;

        @SerializedName("product_title")
        private String productTitle;

        @SerializedName("product_price")
        private String productPrice;

        @SerializedName("product_minimum_offer_price")
        private String minimumOfferPrice;

        @SerializedName("product_star_rating")
        private String productStarRating;

        @SerializedName("product_photo")
        private String productPhoto;

        @SerializedName("product_url")
        private String productUrl;

        public String getAsin() { return asin; }
        public String getProductTitle() { return productTitle; }
        public String getProductUrl() { return productUrl; }
        public String getProductPhoto() { return productPhoto; }

        public double getStarRating() {
            try {
                return Double.parseDouble(productStarRating);
            } catch (Exception e) {
                return 0.0;
            }
        }

        /**
         * Returns the price in INR (converted from USD at ~83x).
         * Tries product_minimum_offer_price first, falls back to product_price.
         */
        public int getPriceInr() {
            String raw = (minimumOfferPrice != null && !minimumOfferPrice.isEmpty())
                    ? minimumOfferPrice : productPrice;
            if (raw == null || raw.isEmpty()) return 0;
            try {
                String cleaned = raw.replaceAll("[^\\d.]", "");
                if (cleaned.isEmpty()) return 0;
                double val = Double.parseDouble(cleaned);
                
                // Only multiply by 83 if we are fetching from the US store
                if (RetrofitClient.COUNTRY.equals("US")) {
                    return (int) (val * 83);
                } else {
                    return (int) val;
                }
            } catch (NumberFormatException e) {
                return 0;
            }
        }
    }
}
