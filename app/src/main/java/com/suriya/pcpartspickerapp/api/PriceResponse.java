package com.suriya.pcpartspickerapp.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Matches the JSON response from:
 * GET https://real-time-amazon-data.p.rapidapi.com/product-offers
 *
 * Top-level: { "status": "OK", "request_id": "...", "data": { ... } }
 * data: { "asin": "...", "product_title": "...", "product_offers": [ ... ] }
 * product_offers[0]: { "price": "₹1,23,456", "seller_name": "...", ... }
 */
public class PriceResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("data")
    private Data data;

    public String getStatus() { return status; }
    public Data getData() { return data; }

    // --- Nested: data ---
    public static class Data {
        @SerializedName("asin")
        private String asin;

        @SerializedName("product_title")
        private String productTitle;

        @SerializedName("product_offers")
        private List<Offer> productOffers;

        public String getAsin() { return asin; }
        public String getProductTitle() { return productTitle; }
        public List<Offer> getProductOffers() { return productOffers; }

        /**
         * Gets the lowest available price string from the offers list.
         * Returns null if no offers are available.
         */
        public String getLowestPriceString() {
            if (productOffers == null || productOffers.isEmpty()) return null;
            return productOffers.get(0).getPrice();
        }

        /**
         * Parses the price string (e.g. "₹23,999" or "$249.99") into an integer (no decimals).
         * Returns -1 if parsing fails.
         */
        public int getLowestPriceInt() {
            String raw = getLowestPriceString();
            if (raw == null || raw.isEmpty()) return -1;
            try {
                // Strip all non-digit and non-decimal characters (currency symbols, commas, spaces)
                String cleaned = raw.replaceAll("[^\\d.]", "");
                if (cleaned.isEmpty()) return -1;
                return (int) Double.parseDouble(cleaned);
            } catch (NumberFormatException e) {
                return -1;
            }
        }
    }

    // --- Nested: product_offers item ---
    public static class Offer {
        @SerializedName("product_price")
        private String price;

        @SerializedName("seller_name")
        private String sellerName;

        @SerializedName("is_prime")
        private boolean isPrime;

        @SerializedName("availability")
        private String availability;

        public String getPrice() { return price; }
        public String getSellerName() { return sellerName; }
        public boolean isPrime() { return isPrime; }
        public String getAvailability() { return availability; }
    }
}
