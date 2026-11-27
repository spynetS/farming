package com.example.testgame.inventory;

import com.example.testgame.items.Item;

public class ItemStack {
    private final Item item;
    private int amount;
    private int maxAmount;

    public ItemStack(Item item, int amount) {
        this.item = item;
        this.amount = amount;
    }

    public Item getItem() {
        return item;
    }

    public boolean addItems(Item item, int amount){
        if(!canAdd(item)) return false;
        this.amount += amount;
        return true;
    }

    public int getAmount() {
        return amount;
    }

    public boolean canAdd(Item item) {
        if (this.amount >= this.item.getMaxStackSize()) return false;
        if (!this.item.equals(item)) return false;
        return true;
    }

    @Override
    public String toString(){
        return String.format("%s<%d>", item.toString(), amount);
    }
}
