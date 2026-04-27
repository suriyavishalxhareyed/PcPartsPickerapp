package com.suriya.pcpartspickerapp.model;

import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;

public class RealmCartItem extends RealmObject {
    @PrimaryKey
    private String itemName;
    private String pricePerUnit;
    private int quantity;
    private String totalPrice;
    private String amazonUrl;
    private String asin;

    public RealmCartItem() {}

    public RealmCartItem(String itemName, String pricePerUnit, int quantity, String totalPrice, String amazonUrl, String asin) {
        this.itemName = itemName;
        this.pricePerUnit = pricePerUnit;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.amazonUrl = amazonUrl;
        this.asin = asin;
    }

    public String getAsin() { return asin; }
    public void setAsin(String asin) { this.asin = asin; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getPricePerUnit() { return pricePerUnit; }
    public void setPricePerUnit(String pricePerUnit) { this.pricePerUnit = pricePerUnit; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getTotalPrice() { return totalPrice; }
    public void setTotalPrice(String totalPrice) { this.totalPrice = totalPrice; }

    public String getAmazonUrl() { return amazonUrl; }
    public void setAmazonUrl(String amazonUrl) { this.amazonUrl = amazonUrl; }
}
