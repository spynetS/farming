package com.example.testgame.inventory;

import java.util.List;
import java.util.Set;
import java.util.ArrayList;

import com.example.testgame.inventory.ItemStack;
import com.example.testgame.items.*;


public class Inventory {

    private List<ItemStack> stacks = new ArrayList<>();
    private int maxStackSize;
    private InventoryFilter filter = new InventoryFilter();
    private List<InventoryListener> listeners = new ArrayList<>();

    public Inventory(int maxStackSize){
        this.maxStackSize = maxStackSize;
    }

    public Inventory(int maxStackSize, InventoryFilter filter){
        this.maxStackSize = maxStackSize;
        this.filter = filter;
    }

    public void addListener(InventoryListener listener) {listeners.add(listener); }

    public boolean hasItem(Item item, int amount) {
        for (ItemStack stack : stacks) {
            if (stack.getItem().equals(item) && stack.getAmount() >= amount) {
                return true;
            }
        }
        return false;
    }
    /**
       Go through all stacks and see if we can add a
       item to a existing stack. Otherwise we add a new
       stack if we can
    */
    public boolean addItems(Item item, int amount) {

        if (filter.reject(item)) return false;

        for(ItemStack stack : stacks) {
            if (stack.addItems(item, amount)) {
                for (InventoryListener inventoryListener : listeners) {
                    inventoryListener.onItemAdded(stack);
                }
                return true;
            }
        }

        if(stacks.size() >= maxStackSize) return false;
        ItemStack stack = new ItemStack(item, amount);
        stacks.add(stack);
        for (InventoryListener inventoryListener : listeners) {
            inventoryListener.onItemAdded(stack);
        }
        return true;
    }

    public List<ItemStack> getStacks(){
        return stacks;
    }

    public void removeItem(Item item, int amount) {
        for (ItemStack stack : stacks) {
            if(stack.getItem().equals(item)) {
                stack.withDrawItems(amount);
                for (InventoryListener inventoryListener : listeners) {
                    inventoryListener.onItemRemoved(stack);
                }

            }
        }
    }

    public Item withDrawItem(int index) {
        return withDrawItem(stacks.get(index));
    }

    public Item withDrawItem(ItemStack stack) {
        Item item = stack.withDrawItem();
        for (InventoryListener inventoryListener : listeners) {
            inventoryListener.onItemRemoved(stack);
        }


        if(stack.getAmount() == 0) {
            stacks.remove(stack);            
        }
        return item;
    }

    public int getMaxStackSize() {
        return maxStackSize;
    }

    public InventoryFilter getFilter() {
        return filter;
    }

    public void setFilter(InventoryFilter filter) {
        this.filter = filter;
    }
   

    public record InventoryFilter(boolean exclude, Set<Item> items) {
        public InventoryFilter {
            items = Set.copyOf(items);
        }
        public InventoryFilter() {
            this(true, Set.of());
        }
        public boolean reject(Item item) {

            boolean contains = items.contains(item);

            System.out.println("Item: " + item);
            System.out.println("Filter: " + items);
            System.out.println("Contains: " + contains);
            System.out.println("Exclude: " + exclude);

            return exclude == contains;
        }
    }
}
