package com.example.pcpartspickercc.cart;

import java.util.ArrayList;

public class CartItem {

    private String itemName;
    private String pricePerUnit;   // e.g. "30000"
    private int quantity;
    private String totalPrice;     // e.g. "60000"

    // Global cart stored inside CartItem itself
    private static ArrayList<CartItem> cart = new ArrayList<>();

    public CartItem(String itemName, String pricePerUnit, int quantity) {
        this.itemName = itemName;
        this.pricePerUnit = pricePerUnit;
        this.quantity = quantity;
        this.totalPrice = calcTotal();
    }

    // --- private helper to compute total ---
    private String calcTotal() {
        int unit = Integer.parseInt(pricePerUnit);
        return String.valueOf(unit * quantity);
    }

    // --- getters / setters ---

    public String getItemName() { return itemName; }
    public String getPricePerUnit() { return pricePerUnit; }
    public int getQuantity() { return quantity; }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.totalPrice = calcTotal();
    }

    public String getTotalPrice() { return totalPrice; }

    // Convenience method used by adapters
    public void updateQuantity(int newQty) {
        this.quantity = newQty;
        this.totalPrice = calcTotal();
    }

    // -------- static "add" & "remove" on the cart --------

    // CPU screen + button uses this (adds to existing quantity)
    public static void add(String name, String price, int qty) {
        CartItem existing = find(name);
        if (existing == null) {
            cart.add(new CartItem(name, price, qty));
        } else {
            existing.setQuantity(existing.getQuantity() + qty);
        }
    }

    // CPU screen − button uses this (remove one)
    public static void removeOne(String name) {
        CartItem existing = find(name);
        if (existing == null) return;
        int q = existing.getQuantity() - 1;
        if (q <= 0) {
            cart.remove(existing);
        } else {
            existing.setQuantity(q);
        }
    }

    // Checkbox: always force quantity to 1
    public static void setCheckedOne(String name, String price) {
        CartItem existing = find(name);
        if (existing == null) {
            cart.add(new CartItem(name, price, 1));
        } else {
            existing.setQuantity(1);
        }
    }
    public static CartItem find(String name) {
        for (CartItem item : cart) {
            if (item.getItemName().equals(name)) return item;
        }
        return null;
    }
    public static ArrayList<CartItem> getCart() {
        return cart;
    }
}
