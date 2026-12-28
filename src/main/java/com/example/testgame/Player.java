package com.example.testgame;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.github.spynets.speler.ecs.CollisionEvent;
import com.github.spynets.speler.Vector2;
import com.github.spynets.speler.animations.Animatable;
import com.github.spynets.speler.animations.AnimationTrack;
import com.github.spynets.speler.animations.TimeTrackedAnimation;
import com.github.spynets.speler.animations.AnimationTrack.Keyframe;
import com.github.spynets.speler.ecs.Camera;
import com.github.spynets.speler.ecs.components.*;
import com.github.spynets.speler.ecs.components.ui.*;
import com.github.spynets.speler.input.Input;
import com.github.spynets.speler.input.Keys;
import com.github.spynets.speler.resources.ResourceManager;
import com.github.spynets.speler.resources.SpriteSheet;
import com.github.spynets.speler.resources.ResourceManager.Sprite;
import com.github.spynets.speler.scripting.GameObject;
import com.github.spynets.speler.scripting.Raycast;
import com.github.spynets.speler.scripting.Script;
import com.github.spynets.speler.scripting.Raycast.Ray;
import com.github.spynets.speler.scripting.Raycast.RaycastHit;
import com.example.testgame.entities.EntityScript;
import com.example.testgame.inventory.Inventory;
import com.example.testgame.inventory.Inventory.InventoryFilter;
import com.example.testgame.inventory.ItemStack;
import com.example.testgame.items.*;

public class Player extends Script {

    SpriteComponent comp = new SpriteComponent();
    AnimationComponent animationComponent = new AnimationComponent();
    BufferedImage image = ResourceManager.loadImage("./farm/characters/main character/walk and idle.png");
    SpriteSheet playerSheet = new SpriteSheet(image, 197/8, 72/3);
    Rigidbody rb = new Rigidbody(false);
    TextElement invText = new TextElement("", 32);

    int selected_item = 0;

    float speed = 20;

    public Inventory inventory = new Inventory(9);
    InventoryPanel inventoryPanel = new InventoryPanel(inventory);

    private void createWalkAnimation() throws Exception {
        Animatable<String> spriteAnimateable = new Animatable<String>() {
                @Override
                public void apply(String value) {
                    comp.image = value;
                }
            };

        ArrayList<Keyframe<String>> walkKeyframe = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            walkKeyframe.add(new Keyframe<>(i * 0.1f, Sprite.getSprite(playerSheet, 1, i)));
        }

        ArrayList<Keyframe<String>> idleKeyframe = new ArrayList<>();
        for (int i = 0; i <= 2; i++) {
            idleKeyframe.add(new Keyframe<>(i * 0.3f, Sprite.getSprite(playerSheet, 0, i)));
        }

        List<AnimationTrack<?>> tracks = new ArrayList<>();
        tracks.add(new TimeTrackedAnimation<String>(walkKeyframe, spriteAnimateable, true));
        tracks.add(new TimeTrackedAnimation<String>(idleKeyframe, spriteAnimateable, true));
            
        animationComponent.currentTrack = 1;
        animationComponent.tracks = tracks;
    }

    @Override
    public void start() {

        GameObject test = new GameObject(gameObject.getEcs());
        test.addComponent(new ScriptComponent(inventoryPanel));


        // inventory.setFilter(new InventoryFilter(false, Set.of(ItemFactory.createItem("wood"))));
        // Item a = ItemFactory.createItem("wood");
        // Item b = ItemFactory.createItem("wood");

        // System.out.println(a.equals(b)); // Possibly false!
        // init the camera object
        GameObject cameraObject = new GameObject(gameObject.getEcs());
        Camera camera = new Camera(0,0,1.25f);
        cameraObject.addComponent(camera);
        cameraObject.addComponent(new ScriptComponent(new SmoothCamera(transform, new Vector2(0, -50))));

        GameObject textObject = new GameObject(gameObject.getEcs());
        textObject.addComponent(invText);
        textObject.transform.position = new Vector2(1920/2,1080-200);
        
        ColliderComponent cc = new ColliderComponent();
        cc.width = -50;
        cc.height = -50;
        gameObject.addComponent(cc);


        transform.tag = "player";

        rb.friction = new Vector2(0.9f,0.90f);
        gameObject.addComponent(rb);

        try{
            createWalkAnimation();
            gameObject.addComponent(comp);
            gameObject.addComponent(animationComponent);
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    public void inventory_keys() {

        if(Input.isKeyDown(Keys.ONE)) {
            selected_item = 0;
        }
        if(Input.isKeyDown(Keys.TWO)) {
            selected_item = 1;
        }
        if(Input.isKeyDown(Keys.THREE)) {
            selected_item = 2;
        }
        if(Input.isKeyDown(Keys.FOUR)) {
            selected_item = 3;
        }
        if(Input.isKeyDown(Keys.FIVE)) {
            selected_item = 4;
        }
        if(Input.isKeyDown(Keys.SIX)) {
            selected_item = 5;
        }
        if(Input.isKeyDown(Keys.SEVEN)) {
            selected_item = 6;
        }
        if(Input.isKeyDown(Keys.EIGHT)) {
            selected_item = 7;
        }
        if(Input.isKeyDown(Keys.NINE)) {
            selected_item = 8;
        }

    }

    public void drop_item(int index){
        Item item = inventory.withDrawItem(index);

        Vector2 dir = transform.position.lookAt(Input.getMousePosition()).getNormalized();

        if (item != null) {
            GameObject obj = new GameObject(gameObject.getEcs());
            obj.transform.position = transform.position.add(dir.multiply(100));
            obj.addComponent(new ScriptComponent(new ItemScript(item)));
        }
    }

    @Override
    public void update(float deltatime) {

        inventoryPanel.selected_index = selected_item;

        boolean walking = false;
        Vector2 walk = new Vector2(0,0);
        //Main.game.getSelectedScene().getCamera().setPosition(gameObject.transform.position.getX(),gameObject.transform.position.getY());

        String str = "";
        for(int i = 0; i < inventory.getStacks().size(); i ++) {
            ItemStack stack = inventory.getStacks().get(i);
            if (i == selected_item)
                str = String.format("%s [%s]",str, stack.toString());
            else
                str = String.format("%s %s",str, stack.toString());
        }
        invText.text = str;

        if(Input.isKeyPressed(Keys.E)) {
            Vector2 origin = transform.position;
            Vector2 direction = Input.getMousePosition().subtract(origin).getNormalized();

            RaycastHit hit = Raycast.raycast(gameObject.getEcs(), new Ray(origin.add(direction), direction), 200, gameObject.id);
            if(hit != null) {
                ScriptComponent scriptComponent = gameObject.getEcs().getComponent(hit.entity, ScriptComponent.class);
                EntityScript es = scriptComponent.getScript(EntityScript.class);
                if (es != null) {
                    System.out.println("HIT");
                    es.getHit();
                }
            }
        }

        if(Input.isKeyPressed(Keys.Q)) {
            System.out.println("pressed q");
            drop_item(selected_item);
        }

        if(Input.isKeyDown(Keys.D)) {
            comp.inverted = true;
            animationComponent.currentTrack = 0;
            walk = walk.add(new Vector2(speed,0));
            walking = true;
        }
        else if (Input.isKeyDown(Keys.A)) {
            comp.inverted = false;
            animationComponent.currentTrack = 0;
            walk = walk.add(new Vector2(-speed,0));
            walking = true;
        }

        if (Input.isKeyDown(Keys.W)) {
            animationComponent.currentTrack = 0;
            walk = walk.add(new Vector2(0, -speed));
            walking = true;

        } else if (Input.isKeyDown(Keys.S)) {
            animationComponent.currentTrack = 0;
            walk = walk.add(new Vector2(0, speed));
            walking = true;
        }

        inventory_keys();

        rb.acceleration = rb.acceleration.add(walk.getNormalized().multiply(speed));

        if (!walking){
            animationComponent.currentTrack = 1;
        }
    }

    @Override
    public void onTrigger(CollisionEvent event) {
        super.onTrigger(event);
        if(event.transformB != null && event.transformB.tag != null && event.transformB.tag.equals("item")) {
            ScriptComponent sc = gameObject.getEcs().getComponent(event.b, ScriptComponent.class);
            if(sc == null) return;
            Item item = sc.getScript(ItemScript.class).item;


            System.out.println("Picked up a item: "+item);
            if(inventory.addItems(item,1)){
                event.transformB.position = new Vector2(1000,1000);
                //gameObject.getEcs().removeEntity(event.b;)
            }
        }
    }

    

}
