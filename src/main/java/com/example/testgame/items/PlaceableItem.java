package com.example.testgame.items;

import java.util.Set;
import java.util.UUID;

import com.github.spynets.speler.Vector2;
import com.github.spynets.speler.ecs.components.ScriptComponent;
import com.github.spynets.speler.ecs.components.Transform;
import com.github.spynets.speler.input.Input;
import com.github.spynets.speler.scripting.GameObject;
import com.github.spynets.speler.scripting.Script;
import com.github.spynets.speler.ecs.ECS;

public class PlaceableItem extends Item {


    Vector2 position = new Vector2();

    public PlaceableItem(String id, String name, Set<ItemTag> tags, int maxStackSize, String sprite, boolean consumeable) {
        super(id, name, tags, maxStackSize, sprite, consumeable);
        //TODO Auto-generated constructor stub
    }

    public <T extends Script> T getScriptAt(ECS ecs, Vector2 position, Class<T> scriptClass) {
        for(UUID i : ecs.getEntities()){
            Transform t = ecs.getComponent(i, Transform.class);
            if(t == null) continue;
            if (!position.equals(t.position)) continue;
            ScriptComponent sc = ecs.getComponent(i, ScriptComponent.class);
            if(sc == null) continue;
            T bla = sc.getScript(scriptClass);

            if (bla == null) continue;

            return bla;
        }
        return null;
    }

    public boolean canPlace(GameObject gameObject) {



        for(UUID i : gameObject.getEcs().getEntities()){
            Transform t = gameObject.getEcs().getComponent(i, Transform.class);
            if(t == null) continue;
            if (!position.equals(t.position)) continue;
                
            ScriptComponent sc = gameObject.getEcs().getComponent(i, ScriptComponent.class);
            if(sc == null) continue;
            return false;
        }
        return true;
    }

    public boolean useSecondary(GameObject gameObject, Vector2 position) {
        return false;
    }

    @Override
    public boolean useSecondary(GameObject gameObject) {
        Vector2 mouse = Input.getMousePosition();
        position = new Vector2(Math.round(mouse.getX() / 50f) * 50f, Math.round(mouse.getY() / 50f) * 50f);

        return useSecondary(gameObject, this.position);
    }

}
