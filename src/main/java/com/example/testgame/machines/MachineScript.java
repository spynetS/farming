package com.example.testgame.machines;

import java.util.ArrayList;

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
import com.github.spynets.speler.input.Input;
import com.github.spynets.speler.input.Keys;
import com.github.spynets.speler.resources.ResourceManager;
import com.github.spynets.speler.resources.SpriteSheet;
import com.github.spynets.speler.resources.ResourceManager.Sprite;
import com.github.spynets.speler.scripting.*;

import com.example.testgame.inventory.ItemStack;
import java.util.Set;
import java.util.List;

import com.example.testgame.items.*;


public class MachineScript extends Script implements AnimationListener, MachineListener {

    SpriteComponent spriteComponent = new SpriteComponent();
    AnimationComponent animationComponent = new AnimationComponent();
    public Machine machine = new Machine();

    ColliderComponent colliderComponent = new ColliderComponent();

    @Override
    public void start() {
        machine.addListener(this);
        transform.worldScale = new Vector2(50,50);
        createAnimation();
        gameObject.addComponent(animationComponent);
        gameObject.addComponent(spriteComponent);
        colliderComponent.isTrigger = true;
        gameObject.addComponent(colliderComponent);
    }

    @Override
    public void animationEnded() { }

    @Override
    public void animationStarted() { }

    @Override
    public void onTrigger(CollisionEvent event) {
        super.onTrigger(event);
        if(event.transformB.tag == "item") {

            ScriptComponent sc = gameObject.getEcs().getComponent(event.b, ScriptComponent.class);

            if(machine.input.addItems(sc.getScript(ItemScript.class).item, 1)) {
                gameObject.getEcs().removeEntity(event.b);
            }

        }
    }

    @Override
    public void update(float deltatime) {
        super.update(deltatime);

        if(machine.can_start()) {
            animationComponent.currentTrack = 1;
        } else {
            animationComponent.currentTrack = 0;
        }
        if(animationComponent.currentTrack == 1) {
            machine.tick(deltatime);
        }
        
    }

    private void createAnimation() {
        ArrayList<Keyframe<String>> idle = new ArrayList<>();
        ArrayList<Keyframe<String>> working = new ArrayList<>();
        SpriteSheet sheet = new SpriteSheet(ResourceManager.loadImage("./farm/wood_machine.png"), 16,16);

        for(int i = 0; i < 4;i ++) {
            try {
                idle.add(new Keyframe<String>(i*0.2f, Sprite.getSprite(sheet, 0, i)));
                working.add(new Keyframe<String>(i*0.2f, Sprite.getSprite(sheet, 1, i)));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        animationComponent.tracks.add(new TimeTrackedAnimation<>(idle, new Animatable<String>() {
                public void apply(String value) {
                    spriteComponent.image = value;
                };
            }, true));

        animationComponent.tracks.add(new TimeTrackedAnimation<>(working, new Animatable<String>() {
                public void apply(String value) {
                    spriteComponent.image = value;
                };
            }, true));

        animationComponent.tracks.get(1).addListener(this);
    }

    @Override
    public void onRecipeCompleted(Recipe recipe) {
        animationComponent.currentTrack = 0;

        for(ItemStack stack : recipe.getOutput()) {
            System.out.println("dropping " + stack.getAmount() +" of " + stack.getItem() );

            GameObject ob = new GameObject();
            ob.instantiate(gameObject.getEcs());
            ob.addComponent(new ScriptComponent(new ItemScript(stack.getItem())));
            ob.transform.worldScale = new Vector2(30,30);
            ob.transform.position = transform.position.add(new Vector2(0, -100));
        }
    }
}
