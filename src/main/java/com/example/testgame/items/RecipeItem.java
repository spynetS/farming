package com.example.testgame.items;

import java.util.Set;
import java.util.List;

import com.github.spynets.speler.ecs.components.ScriptComponent;
import com.example.testgame.inventory.ItemStack;
import com.example.testgame.machines.Ingredient;
import com.example.testgame.machines.MachineScript;
import com.example.testgame.machines.Recipe;
import com.github.spynets.speler.Vector2;
import com.github.spynets.speler.scripting.GameObject;

public class RecipeItem extends PlaceableItem {

    
    public final Recipe recipe;

    public RecipeItem(String id, String name, Set<ItemTag> tags, int maxStackSize, String sprite, boolean consumeable, Recipe recipe) {
		super(id, name, tags, maxStackSize, sprite, consumeable);
    this.recipe = recipe;
		//TODO Auto-generated constructor stub
	}

	@Override
    public boolean useSecondary(GameObject gameObject, Vector2 position) {

        MachineScript ms = getScriptAt(gameObject.getEcs(), position, MachineScript.class);

        if (ms != null) {
            Recipe oldRecipe = ms.machine.getLoadedRecipe();
            ms.machine.setLoadedRecipe(this.recipe);

            if (oldRecipe != null) {
                GameObject recipeGo = new GameObject(gameObject.getEcs());
                recipeGo.addComponent(new ScriptComponent(new ItemScript(ItemFactory.createItem(oldRecipe.getId()))));
                recipeGo.transform.position = ms.gameObject.transform.position.add(new Vector2(0,-50));
            }

            return true;
        }
        return false;
    }
    
}
