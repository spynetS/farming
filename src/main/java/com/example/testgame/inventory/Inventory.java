package com.example.testgame.inventory;

import java.util.List;
import java.util.ArrayList;

import com.example.testgame.inventory.ItemStack;
import com.example.testgame.items.*;


public class Inventory {

    private List<ItemStack> stacks = new ArrayList<>();
    private int maxStackSize;


    public Inventory(int maxStackSize){
        this.maxStackSize = maxStackSize;
        
    }

    /**
       Go through all stacks and see if we can add a
       item to a existing stack. Otherwise we add a new
       stack if we can
     */
    public boolean addItems(Item item, int amount) {
        for(ItemStack stack : stacks) {
            if (stack.addItems(item, amount)) {
                return true;
            }
        }

        if(stacks.size() >= maxStackSize) return false;
        stacks.add(new ItemStack(item, amount));
        return true;
    }

    public List<ItemStack> getStacks(){
        return stacks;
    }

}
