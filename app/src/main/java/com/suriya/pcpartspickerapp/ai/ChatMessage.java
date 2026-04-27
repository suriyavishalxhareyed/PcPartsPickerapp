package com.suriya.pcpartspickerapp.ai;

import com.suriya.pcpartspickerapp.model.Product;

public class ChatMessage {
    private String text;
    private boolean isUser;
    private Product product;

    public ChatMessage(String text, boolean isUser) {
        this(text, isUser, null);
    }

    public ChatMessage(String text, boolean isUser, Product product) {
        this.text = text;
        this.isUser = isUser;
        this.product = product;
    }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public String getText() {
        return text;
    }

    public boolean isUser() {
        return isUser;
    }
}
