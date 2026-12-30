package com.example.testgame.machines;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.example.testgame.inventory.ItemStack;
import com.example.testgame.items.Item;

/**
 * Recipe
 */
public class Recipe {
    private List<Ingredient> input;
    private List<ItemStack> output;

    private final String id;

    int time;

    public Recipe(String id, int time, List<Ingredient> input, List<ItemStack> output) {
        this.time = time;
        this.input = input;
        this.output = output;
        this.id = id;
    }

    public String getId(){
        return id;
    }

    public Set<Item> getItemSet() {
        return input.stream()
            .map(Ingredient::getItem)
            .collect(Collectors.toSet());
    }
    
    public List<Ingredient> getInput() {
        return input;
    }

    public List<ItemStack> getOutput() {
        return output;
    }


    public int getTime() {
        return time;
    }



    
}
