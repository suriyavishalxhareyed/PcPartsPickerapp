package com.suriya.pcpartspickerapp.model;

import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;

public class RealmSyncedPrice extends RealmObject {
    @PrimaryKey
    private String asin;
    private int livePriceInr;
    private long timestamp;

    public RealmSyncedPrice() {}

    public RealmSyncedPrice(String asin, int livePriceInr) {
        this.asin = asin;
        this.livePriceInr = livePriceInr;
        this.timestamp = System.currentTimeMillis();
    }

    public String getAsin() { return asin; }
    public void setAsin(String asin) { this.asin = asin; }

    public int getLivePriceInr() { return livePriceInr; }
    public void setLivePriceInr(int livePriceInr) { this.livePriceInr = livePriceInr; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
