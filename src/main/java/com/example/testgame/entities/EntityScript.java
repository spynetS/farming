package com.example.testgame.entities;

import java.util.List;
import java.util.ArrayList;

import com.example.testgame.inventory.Inventory;
import com.example.testgame.inventory.ItemStack;
import com.example.testgame.items.Item;
import com.example.testgame.items.ItemScript;
import com.github.spynets.speler.Vector2;
import com.github.spynets.speler.animations.Animatable;
import com.github.spynets.speler.animations.AnimationListener;
import com.github.spynets.speler.animations.AnimationTrack;
import com.github.spynets.speler.animations.TimeTrackedAnimation;
import com.github.spynets.speler.animations.AnimationTrack.Keyframe;
import com.github.spynets.speler.ecs.CollisionEvent;
import com.github.spynets.speler.ecs.components.AnimationComponent;
import com.github.spynets.speler.ecs.components.ColliderComponent;
import com.github.spynets.speler.ecs.components.ScriptComponent;
import com.github.spynets.speler.ecs.components.SpriteComponent;
import com.github.spynets.speler.scripting.GameObject;
import com.github.spynets.speler.scripting.Script;

public class EntityScript extends Script implements AnimationListener {


    SpriteComponent spriteComponent = new SpriteComponent();
    ColliderComponent collider = new ColliderComponent();
    Vector2 ogSize = null;
    AnimationComponent animationComponent = new AnimationComponent();

    public Inventory inventory = new Inventory(3);

    float health = 10;
    
    public EntityScript(String sprite){
        spriteComponent.image = sprite;
    }

    @Override
    public void start() {
        super.start();
        ogSize = transform.worldScale;
        gameObject.addComponent(spriteComponent);

        collider.isTrigger = true;
        gameObject.addComponent(collider);

        createHitAnimation();
        gameObject.addComponent(animationComponent);
    }

    public void getHit() {
        animationComponent.currentTrack = 1;
        health --;
        if (health <= 0) {
            die();
        }
    }

    public void die() {

        for (ItemStack stack : inventory.getStacks()) {
            Item item = stack.getItem();
            for (int i = 0; i < stack.getAmount(); i ++){
                GameObject obj = new GameObject(gameObject.getEcs());
                obj.transform.position = transform.position;
                obj.addComponent(new ScriptComponent(new ItemScript(stack.getItem())));
            }
        }
        
        gameObject.getEcs().removeEntity(gameObject.id);
    }


    public void createHitAnimation() {
        Animatable<Vector2> spriteAnimateable = new Animatable<Vector2>() {
                @Override
                public void apply(Vector2 value) {
                    transform.worldScale = value;
                }
            };
        ArrayList<Keyframe<Vector2>> normalFrames = new ArrayList<>();
        ArrayList<Keyframe<Vector2>> hitFrames = new ArrayList<>();
        hitFrames.add(new Keyframe<>(0, ogSize));
        hitFrames.add(new Keyframe<>(0.05f, ogSize.multiply(0.9f)));
        hitFrames.add(new Keyframe<>(0.2f, ogSize));
        
        List<AnimationTrack<?>> tracks = new ArrayList<>();
        tracks.add(new TimeTrackedAnimation<Vector2>(normalFrames, spriteAnimateable, true));
        tracks.add(new TimeTrackedAnimation<Vector2>(hitFrames, spriteAnimateable, true));
        animationComponent.currentTrack = 0;
        animationComponent.tracks = tracks;
        animationComponent.tracks.get(1).addListener(this);

    }
    
    @Override
    public void animationEnded() {
        if (animationComponent.currentTrack == 1) {
            animationComponent.currentTrack = 0;
        }
    }

    @Override
    public void animationStarted() {
        
    }

}
