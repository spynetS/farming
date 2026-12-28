package com.example.testgame.items;

import java.util.ArrayList;
import java.util.List;

import com.github.spynets.speler.Vector2;
import com.github.spynets.speler.animations.Animatable;
import com.github.spynets.speler.animations.AnimationTrack;
import com.github.spynets.speler.animations.AnimationTrack.Keyframe;
import com.github.spynets.speler.animations.TimeTrackedAnimation;
import com.github.spynets.speler.ecs.CollisionEvent;
import com.github.spynets.speler.ecs.components.AnimationComponent;
import com.github.spynets.speler.ecs.components.ColliderComponent;
import com.github.spynets.speler.ecs.components.SpriteComponent;
import com.github.spynets.speler.ecs.systems.UpdateSystem;
import com.github.spynets.speler.scripting.Script;

/**
 * Item Script
 */
public class ItemScript extends Script {
    AnimationComponent component = new AnimationComponent();
    public Item item;

    public ItemScript(Item item) {
        this.item = item;
    }

    @Override
    public void start() {
        transform.tag = "item";
        if (gameObject.getComponent(SpriteComponent.class) == null) {
            SpriteComponent comp = new SpriteComponent();
            comp.image = item.getSprite();
            gameObject.addComponent(comp);
        }
        transform.worldScale = new Vector2(30,30);

        ColliderComponent cc = new ColliderComponent();
        cc.isTrigger = true;
        gameObject.addComponent(cc);
    }
}
