package com.suriya.pcpartspickerapp.model;

import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;

public class RealmProductCache extends RealmObject {
    @PrimaryKey
    private String asin;
    private String name;
    private int priceInr;
    private String imageUrl;
    private String amazonUrl;
    private double rating;
    private String category;
    private long fetchedAt; // Unix timestamp in ms

    public RealmProductCache() {}

    public RealmProductCache(String asin, String name, int priceInr,
                              String imageUrl, String amazonUrl,
                              double rating, String category) {
        this.asin = asin;
        this.name = name;
        this.priceInr = priceInr;
        this.imageUrl = imageUrl;
        this.amazonUrl = amazonUrl;
        this.rating = rating;
        this.category = category;
        this.fetchedAt = System.currentTimeMillis();
    }

    public String getAsin() { return asin; }
    public void setAsin(String asin) { this.asin = asin; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getPriceInr() { return priceInr; }
    public void setPriceInr(int priceInr) { this.priceInr = priceInr; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getAmazonUrl() { return amazonUrl; }
    public void setAmazonUrl(String amazonUrl) { this.amazonUrl = amazonUrl; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public long getFetchedAt() { return fetchedAt; }
    public void setFetchedAt(long fetchedAt) { this.fetchedAt = fetchedAt; }
}
