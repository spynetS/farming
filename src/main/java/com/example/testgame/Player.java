
package com.example.testgame;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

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
import com.github.spynets.speler.scripting.Script;

import com.example.testgame.inventory.Inventory;
import com.example.testgame.items.*;

public class Player extends Script {

    SpriteComponent comp = new SpriteComponent();
    AnimationComponent animationComponent = new AnimationComponent();
    BufferedImage image = ResourceManager.loadImage("./farm/characters/main character/walk and idle.png");
    SpriteSheet playerSheet = new SpriteSheet(image, 197/8, 72/3);
    Rigidbody rb = new Rigidbody(false);
    TextElement invText = new TextElement("", 32);
    
    float speed = 20;

    Inventory inventory = new Inventory(3);
    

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


        // init the camera object
        GameObject cameraObject = new GameObject(gameObject.getEcs());
        Camera camera = new Camera(0,0,1);
        cameraObject.addComponent(camera);
        cameraObject.addComponent(new ScriptComponent(new SmoothCamera(transform, new Vector2(0, 50))));


        GameObject textObject = new GameObject(gameObject.getEcs());
        textObject.addComponent(invText);
        textObject.transform.position = new Vector2(100,300);

        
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

    @Override
    public void update(float deltatime) {
        boolean walking = false;
        Vector2 walk = new Vector2(0,0);
        //Main.game.getSelectedScene().getCamera().setPosition(gameObject.transform.position.getX(),gameObject.transform.position.getY());

        invText.text = inventory.getStacks().toString();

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

        rb.acceleration = rb.acceleration.add(walk.getNormalized().multiply(speed));

        if (!walking){
            animationComponent.currentTrack = 1;
        }
    }

    @Override
    public void onTrigger(CollisionEvent event) {
        super.onTrigger(event);
        if(event.transformB.tag.equals("item")) {

            
            ScriptComponent sc = gameObject.getEcs().getComponent(event.b, ScriptComponent.class);
            if(sc == null) return;
            Item item = sc.getScript(ItemScript.class).item;


            System.out.println("Picked up a item: "+item);
            inventory.addItems(item,1);
        }
    }

    

}
