package com.example.testgame.items;

import java.util.List;
import java.util.Set;

import com.example.testgame.inventory.ItemStack;
import com.example.testgame.machines.Ingredient;
import com.example.testgame.machines.MachineScript;
import com.example.testgame.machines.Recipe;
import com.github.spynets.speler.Vector2;
import com.github.spynets.speler.ecs.components.ScriptComponent;
import com.github.spynets.speler.input.Input;
import com.github.spynets.speler.resources.ResourceManager;
import com.github.spynets.speler.resources.SpriteSheet;
import com.github.spynets.speler.resources.ResourceManager.Sprite;
import com.github.spynets.speler.scripting.GameObject;

public abstract class ItemFactory {

    public static Item createItem(String name) {

        SpriteSheet itemsheet = new SpriteSheet(ResourceManager.loadImage("./farm/objects&items/items free.png"), 16,16);
        SpriteSheet wood_machine_sheet = new SpriteSheet(ResourceManager.loadImage("./farm/objects&items/wood_machine.png"), 16,16);
        
        try {
            switch(name) {
            case "wood":          return new Item("wood", "wood", Set.of(ItemTag.FUEL), 10, Sprite.getSprite(itemsheet, 2, 0), false);
            case "planks":        return new Item("planks", "planks", Set.of(ItemTag.FUEL), 10, Sprite.getSprite("./farm/objects&items/planks.png"), false);
            case "iron ore":      return new Item("iron ore", "iron ore", Set.of(ItemTag.ORE), 10,  Sprite.getSprite(itemsheet, 0, 5), false);
            case "iron":          return new Item("iron", "iron", Set.of(ItemTag.METAL), 10,  Sprite.getSprite(itemsheet, 0, 1), false);
            case "machine":       return new PlaceableItem("machine", "machine", Set.of(ItemTag.METAL), 1,  Sprite.getSprite(wood_machine_sheet, 0, 0), true) {
                    @Override
                    public boolean useSecondary(GameObject gameObject, Vector2 position) {

                        System.out.println("BLALL");

                        GameObject machine = new GameObject();
                        machine.instantiate(gameObject.getEcs());
                        MachineScript machineScript = new MachineScript();
                        machine.addComponent(new ScriptComponent(machineScript));

            
                        // Recipe r1 = new Recipe(2,List.of(new Ingredient(ItemFactory.createItem("wood"), ItemTag.FUEL, 1),new Ingredient(ItemFactory.createItem("iron"), ItemTag.FUEL, 1)), List.of(new ItemStack(ItemFactory.createItem("plank machine"), 32)));
                        // machineScript.machine.setLoadedRecipe(r1);

                        machine.transform.position = position;
                        return true;
                    }
                };
            case "plank recipe": return new RecipeItem("plank recipe",
                                                       "plank recipe",
                                                       Set.of(ItemTag.METAL), 1,
                                                       Sprite.getSprite(itemsheet, 2, 3), true,
                                                       new Recipe("plank recipe", 2,
                                                                  List.of(new Ingredient(ItemFactory.createItem("wood"), ItemTag.FUEL, 1)),
                                                                  List.of(new ItemStack(ItemFactory.createItem("planks"), 10))));
            case "machine recipe": return new RecipeItem("machine recipe",
                                                       "machine recipe",
                                                       Set.of(ItemTag.METAL), 1,
                                                       Sprite.getSprite(itemsheet, 2, 3), true,
                                                         new Recipe("machine recipe", 2,
                                                                  List.of(new Ingredient(ItemFactory.createItem("planks"), ItemTag.FUEL, 10),
                                                                          new Ingredient(ItemFactory.createItem("iron"), ItemTag.METAL, 10)),
                                                                  List.of(new ItemStack(ItemFactory.createItem("machine"), 1))));

            case "iron recipe": return new RecipeItem("iron recipe",
                                                       "iron recipe",
                                                       Set.of(ItemTag.METAL), 1,
                                                       Sprite.getSprite(itemsheet, 2, 3), true,
                                                         new Recipe("iron recipe", 2,
                                                                  List.of(new Ingredient(ItemFactory.createItem("iron ore"), ItemTag.METAL, 1)),
                                                                  List.of(new ItemStack(ItemFactory.createItem("iron"), 1))));

            }
        }
        catch(Exception e) {

        }
        return null;
    }
}
    
