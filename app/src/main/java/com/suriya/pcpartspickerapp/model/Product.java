package com.suriya.pcpartspickerapp.model;

public class Product {
    private String id;
    private String category;
    private String name;
    private int price;
    private String imageUrl;
    private String amazonUrl;
    private double rating;
    private String asin; // Amazon Standard Identification Number for live pricing

    // Required empty constructor for Firestore
    public Product() {}

    public Product(String id, String category, String name, int price, String imageUrl, String amazonUrl, double rating, String asin) {
        this.id = id;
        this.category = category;
        this.name = name;
        this.price = price;
        this.imageUrl = imageUrl;
        this.amazonUrl = amazonUrl;
        this.rating = rating;
        this.asin = asin;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getAmazonUrl() { return amazonUrl; }
    public void setAmazonUrl(String amazonUrl) { this.amazonUrl = amazonUrl; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getAsin() { return asin; }
    public void setAsin(String asin) { this.asin = asin; }
}
