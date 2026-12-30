package com.example.testgame.inventory;



public interface InventoryListener {

    public void onItemAdded(ItemStack item);
    public void onItemRemoved(ItemStack item);
}
