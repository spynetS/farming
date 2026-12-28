package com.example.testgame.items;

import java.util.Objects;
import java.util.Set;

import com.example.testgame.inventory.ItemStack;
import com.github.spynets.speler.scripting.GameObject;


/**
 * Item
 */
public class Item {
    private final String id;
    private final String name;
    private final Set<ItemTag> tags;
    private final int maxStackSize;
    private final String sprite;
    private ItemStack myStack;

    public Item(String id, String name, Set<ItemTag> tags, int maxStackSize, String sprite) {
        this.id = id;
        this.name = name;
        this.tags = tags;
        this.maxStackSize = maxStackSize;
        this.sprite = sprite;
        
    }

    public String getSprite() {
        return this.sprite;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Item other)) return false;

        return id == other.id && Objects.equals(name, other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    public int getMaxStackSize() {
        return this.maxStackSize;
    }

    @Override
    public String toString(){
        return name;
    }

    public ItemStack getItemStack() {
        return this.myStack;
    }
    
    public void setItemStack(ItemStack stack) {
        this.myStack = stack;
    }

    public void usePrimary(GameObject gameObject) { }
    public void useSecondary(GameObject gameObject) { }

}
