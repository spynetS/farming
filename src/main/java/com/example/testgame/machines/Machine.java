package com.example.testgame.machines;

import java.util.ArrayList;
import java.util.Set;

import com.example.testgame.inventory.Inventory;
import com.example.testgame.inventory.Inventory.InventoryFilter;

/**
   A machine is a object that takes in items and after working on them,
   produces another.

   A machine follows a recipe on whats needed and what it should output.

*/

public class Machine {
    Recipe loadedRecipe;
    float elapsedTime = 0;

    Inventory input = new Inventory(3000);

    private ArrayList<MachineListener> listeners = new ArrayList<>();
    
    public Machine() {
        input.setFilter(new InventoryFilter(false, Set.of()));
    }

    public boolean can_start() {
        if (loadedRecipe == null) return false;
        for (Ingredient ingredient : loadedRecipe.getInput()) {
            if (!input.hasItem(ingredient.getItem(), ingredient.getAmount())){
                return false;
            }
        }
        return true;
    }

    public void tick(float dt) {
        if(this.loadedRecipe == null) return;
        if (!can_start()) return;

        System.out.println("tick");

        this.elapsedTime += dt;
        if(this.elapsedTime > loadedRecipe.time) {

            this.elapsedTime = 0;
            recipeCompleted();
        }
    }


    private void recipeCompleted() {
        for (Ingredient ingredient : loadedRecipe.getInput()) {
            if (input.hasItem(ingredient.getItem(), ingredient.getAmount())){
                input.removeItem(ingredient.getItem(), ingredient.getAmount());
            }
        }

        for(MachineListener l : listeners) l.onRecipeCompleted(loadedRecipe);
    }


    public void addListener(MachineListener listener) {
        listeners.add(listener);
    }

    public Recipe getLoadedRecipe() {
        return loadedRecipe;
    }

    public void setLoadedRecipe(Recipe loadedRecipe) {
        input.setFilter(new InventoryFilter(false, loadedRecipe.getItemSet()));

        this.loadedRecipe = loadedRecipe;
    }
    
}
