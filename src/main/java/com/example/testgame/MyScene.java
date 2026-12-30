package com.example.testgame;


import com.github.spynets.speler.swing.SwingRenderer;

import java.util.List;

import com.example.testgame.entities.EntityScript;
import com.example.testgame.inventory.Inventory;
import com.example.testgame.inventory.ItemStack;
import com.example.testgame.items.ItemFactory;

import com.example.testgame.items.ItemScript;
import com.example.testgame.items.ItemTag;
import com.example.testgame.machines.Ingredient;
import com.example.testgame.machines.MachineScript;
import com.example.testgame.machines.Recipe;
import com.github.spynets.speler.Game;
import com.github.spynets.speler.Scene;
import com.github.spynets.speler.Vector2;
import com.github.spynets.speler.ecs.components.ColliderComponent;
import com.github.spynets.speler.ecs.components.Renderable;
import com.github.spynets.speler.ecs.components.Rigidbody;
import com.github.spynets.speler.ecs.components.ScriptComponent;
import com.github.spynets.speler.ecs.components.SpriteComponent;
import com.github.spynets.speler.ecs.components.ui.TextElement;
import com.github.spynets.speler.resources.ResourceManager;
import com.github.spynets.speler.resources.SpriteSheet;
import com.github.spynets.speler.resources.ResourceManager.Sprite;
import com.github.spynets.speler.scripting.GameObject;

public class MyScene extends Scene {

		@Override
		public void start (Game game) throws Exception {
				super.start(game);
        setRenderer(new SwingRenderer());


        GameObject player = new GameObject(game.getEcs());
        player.transform.position = new Vector2(120,0);
        Player playerScript = new Player();
        player.addComponent(new ScriptComponent(playerScript));


        GameObject mouse = new GameObject(game.getEcs());
        mouse.addComponent(new ScriptComponent(new Mouse()));

        
        // new GameObject(game.getEcs()).addComponent(new ScriptComponent(new ItemScript(ItemFactory.createItem("wood"))));
        // new GameObject(game.getEcs()).addComponent(new ScriptComponent(new ItemScript(ItemFactory.createItem("iron"))));
        // new GameObject(game.getEcs()).addComponent(new ScriptComponent(new ItemScript(ItemFactory.createItem("iron ore"))));
        // new GameObject(game.getEcs()).addComponent(new ScriptComponent(new ItemScript(ItemFactory.createItem("wood"))));


        SpriteSheet itemsheet = new SpriteSheet(ResourceManager.loadImage("./farm/objects&items/tree.png"), 40,60);
        GameObject tree = new GameObject(game.getEcs());
        var entityScript = new EntityScript(Sprite.getSprite(itemsheet, 0, 1));
        entityScript.inventory.addItems(ItemFactory.createItem("wood"), 10);
        tree.addComponent(new ScriptComponent(entityScript));
        tree.transform.worldScale = new Vector2(40*4,60*4);
        tree.transform.position = new Vector2(-120, 0);

        SpriteSheet objectsSheet = new SpriteSheet(ResourceManager.loadImage("./farm/objects&items/farm objects free.png"), 16,16);
        GameObject stone = new GameObject(game.getEcs());
        var entityScript1 = new EntityScript(Sprite.getSprite(objectsSheet, 5, 2));
        entityScript1.inventory.addItems(ItemFactory.createItem("iron ore"), 10);
        stone.addComponent(new ScriptComponent(entityScript1));
        stone.transform.worldScale = new Vector2(40*4,40*4);
        stone.transform.position = new Vector2(-120, -290);

        

        new GameObject(game.getEcs()).addComponent(new ScriptComponent(new ItemScript(ItemFactory.createItem("machine"))));

        new GameObject(game.getEcs()).addComponent(new ScriptComponent(new ItemScript(ItemFactory.createItem("plank recipe"))));
        new GameObject(game.getEcs()).addComponent(new ScriptComponent(new ItemScript(ItemFactory.createItem("machine recipe"))));
        new GameObject(game.getEcs()).addComponent(new ScriptComponent(new ItemScript(ItemFactory.createItem("iron recipe"))));
       
		}
}
