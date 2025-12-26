package com.example.pcpartspickercc.otherparts;
public class VariantModel {

    private String name;
    private int price;
    private int quantity;
    private boolean selected;
    private String componentType;

    public VariantModel(String name, int price, String componentType) {
        this.name = name;
        this.price = price;
        this.componentType = componentType;
        this.quantity = 0;
        this.selected = false;
    }

    public String getName() { return name; }
    public int getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public boolean isSelected() { return selected; }
    public String getComponentType() { return componentType; }

    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setSelected(boolean selected) { this.selected = selected; }
}

