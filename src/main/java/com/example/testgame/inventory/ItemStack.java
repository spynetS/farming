package com.example.testgame.inventory;

import com.example.testgame.items.Item;

public class ItemStack {
    private final Item item;
    private int amount;
    private int maxAmount;

    public ItemStack(Item item, int amount) {
        this.item = item;
        this.amount = amount;
        item.setItemStack(this);
    }

    public Item getItem() {
        return item;
    }

    public Item withDrawItem() {
        return this.withDrawItems(1);
    }

    public Item withDrawItems(int amount) {
        if ((this.amount-amount) < 0) return null;
        this.amount -= amount;
        if ((this.amount-amount) < 0) item.setItemStack(null);
        return item;
    }

    public boolean addItems(Item item, int amount){
        if(!canAdd(item)) return false;
        item.setItemStack(this);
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
