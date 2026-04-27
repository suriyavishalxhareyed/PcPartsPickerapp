package com.suriya.pcpartspickerapp.cart;

import com.suriya.pcpartspickerapp.model.RealmCartItem;
import io.realm.Realm;
import io.realm.RealmResults;
import android.util.Log;

import java.util.ArrayList;

public class CartItem {

    private String itemName;
    private String pricePerUnit;
    private int quantity;
    private String totalPrice;
    private String amazonUrl;
    private String asin;

    private static ArrayList<CartItem> cart = new ArrayList<>();
    private static boolean isLoaded = false;

    public CartItem(String itemName, String pricePerUnit, int quantity) {
        this.itemName = itemName != null ? itemName.trim() : "";
        this.pricePerUnit = pricePerUnit;
        this.quantity = quantity;
        this.totalPrice = calcTotal();
    }

    public CartItem(String itemName, String pricePerUnit, int quantity, String amazonUrl, String asin) {
        this.itemName = itemName != null ? itemName.trim() : "";
        this.pricePerUnit = pricePerUnit;
        this.quantity = quantity;
        this.totalPrice = calcTotal();
        this.amazonUrl = amazonUrl;
        this.asin = asin != null ? asin.trim().toUpperCase() : null;
    }

    private String calcTotal() {
        try {
            String cleanPrice = pricePerUnit.replaceAll("[^\\d]", "");
            int unit = cleanPrice.isEmpty() ? 0 : Integer.parseInt(cleanPrice);
            return String.valueOf(unit * quantity);
        } catch (Exception e) {
            return "0";
        }
    }

    public String getItemName() { return itemName; }
    public String getPricePerUnit() { return pricePerUnit; }
    public int getQuantity() { return quantity; }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.totalPrice = calcTotal();
    }

    public String getTotalPrice() { return totalPrice; }
    public String getAmazonUrl() { return amazonUrl; }
    public String getAsin() { return asin; }

    public void updateQuantity(int newQty) {
        this.quantity = newQty;
        this.totalPrice = calcTotal();
        
        // Sync to MongoDB Realm
        syncToRealm();
    }

    public void updateInfo(int newQty, String amz, String asin) {
        this.quantity = newQty;
        this.totalPrice = calcTotal();
        if (this.amazonUrl == null || this.amazonUrl.isEmpty()) this.amazonUrl = amz;
        if (this.asin == null || this.asin.isEmpty()) this.asin = asin;
        syncToRealm();
    }

    private void syncToRealm() {
        try (Realm realm = Realm.getDefaultInstance()) {
            realm.executeTransaction(r -> {
                RealmCartItem item = r.where(RealmCartItem.class)
                        .equalTo("itemName", this.itemName)
                        .findFirst();
                if (item != null) {
                    item.setQuantity(this.quantity);
                    item.setTotalPrice(this.totalPrice);
                    item.setAmazonUrl(this.amazonUrl);
                    item.setAsin(this.asin);
                } else {
                    RealmCartItem rci = new RealmCartItem(this.itemName, this.pricePerUnit, this.quantity, this.totalPrice, this.amazonUrl, this.asin);
                    r.insertOrUpdate(rci);
                }
            });
        } catch (Exception e) {
            Log.e("CartItem", "Failed to sync to Realm", e);
        }
    }

    public static void add(String name, String price, int qty, String amz, String asin) {
        if (name == null) return;
        
        // Ensure initial load from DB once per app session
        if (!isLoaded) loadFromMongoDB();

        String trimmedName = name.trim();
        String finalAsin = asin != null ? asin.trim().toUpperCase() : null;

        CartItem existing = find(trimmedName);
        if (existing == null) {
            CartItem newItem = new CartItem(trimmedName, price, qty, amz, finalAsin);
            cart.add(newItem);
            newItem.syncToRealm();
        } else {
            existing.updateInfo(existing.getQuantity() + qty, amz, finalAsin);
        }
    }

    public static void add(String name, String price, int qty) {
        add(name, price, qty, null, null);
    }
    
    public static void add(String name, String price, int qty, String amz) {
        add(name, price, qty, amz, null);
    }

    public static void removeOne(String name) {
        if (!isLoaded) loadFromMongoDB();
        CartItem existing = find(name);
        if (existing == null) return;
        int q = existing.getQuantity() - 1;
        if (q <= 0) {
            cart.remove(existing);
            // Delete from MongoDB
            try (Realm realm = Realm.getDefaultInstance()) {
                realm.executeTransaction(r -> {
                    RealmCartItem item = r.where(RealmCartItem.class).equalTo("itemName", name).findFirst();
                    if (item != null) item.deleteFromRealm();
                });
            }
        } else {
            existing.updateQuantity(q);
        }
    }


    public static CartItem find(String name) {
        if (name == null) return null;
        String trimmedName = name.trim();
        for (CartItem item : cart) {
            if (item.getItemName().trim().equalsIgnoreCase(trimmedName)) return item;
        }
        return null;
    }

    public static ArrayList<CartItem> getCart() {
        if (!isLoaded) loadFromMongoDB();
        return cart;
    }

    public static void clear() {
        cart.clear();
        try (Realm realm = Realm.getDefaultInstance()) {
            realm.executeTransaction(r -> r.delete(RealmCartItem.class));
        } catch (Exception e) {
            Log.e("CartItem", "Failed to clear Realm cart", e);
        }
    }

    private static void loadFromMongoDB() {
        try (Realm realm = Realm.getDefaultInstance()) {
            RealmResults<RealmCartItem> results = realm.where(RealmCartItem.class).findAll();
            
            // Only clear and update memory if we actually have a valid Realm instance
            cart.clear();
            for (RealmCartItem rci : results) {
                cart.add(new CartItem(rci.getItemName(), rci.getPricePerUnit(), 
                        rci.getQuantity(), rci.getAmazonUrl(), rci.getAsin()));
            }
            isLoaded = true; // Mark as successfully loaded
            Log.d("CartItem", "Successfully loaded " + cart.size() + " items from Realm");
        } catch (Exception e) {
            Log.e("CartItem", "Failed to load from MongoDB Realm", e);
            // Do NOT set isLoaded = true, so we can try again later
        }
    }
}
