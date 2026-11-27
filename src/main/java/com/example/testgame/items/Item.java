package com.example.testgame.items;

import java.util.Set;


/**
 * Item
 */
public class Item {
    private final String id;
    private final String name;
    private final Set<ItemTag> tags;
    private final int maxStackSize;

    public Item(String id, String name, Set<ItemTag> tags, int maxStackSize) {
        this.id = id;
        this.name = name;
        this.tags = tags;
        this.maxStackSize = maxStackSize;
    }

    public boolean equals(Item item){
        // FIXME maybe more to check?
        if(this.id == item.id && this.name == item.name) return true;
        return false;
    }

    public int getMaxStackSize() {
        return this.maxStackSize;
    }

    @Override
    public String toString(){
        return name;
    }
    

}
