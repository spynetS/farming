package com.example.testgame;

import java.util.HashMap;
import java.util.Map;

import com.example.testgame.inventory.Inventory;
import com.example.testgame.inventory.InventoryListener;
import com.example.testgame.inventory.ItemStack;
import com.github.spynets.speler.scripting.GameObject;
import com.github.spynets.speler.scripting.Script;
import com.github.spynets.speler.Vector2;
import com.github.spynets.speler.ecs.components.ui.Alignment;
import com.github.spynets.speler.ecs.components.ui.SpriteUiComponent;
import com.github.spynets.speler.ecs.components.ui.TextElement;
import com.github.spynets.speler.ecs.components.ui.UIPanel;
import com.github.spynets.speler.resources.ResourceManager.Sprite;



/**
 * InventoryPanel
 */
public class InventoryPanel extends Script implements InventoryListener {

    private static class Slot {
        final GameObject selector;
        final TextElement countText;

        Slot(GameObject selector, TextElement countText) {
            this.selector = selector;
            this.countText = countText;
        }
    }

    Inventory inventory;
    UIPanel panel = new UIPanel();
    Map<ItemStack, Slot> itemObjects = new HashMap<>();
    TextElement te = new TextElement("Iron", 32);

    public int selected_index = 0;

    public InventoryPanel(Inventory inventory) {
        setInventory(inventory);

    }

    public void setInventory(Inventory inventory){
        this.inventory = inventory;
    }

    private void create_child(ItemStack stack) {
        GameObject selector = new GameObject(gameObject.getEcs());
        selector.transform.tag = stack.getItem().getSprite();
        try {
            UIPanel selectorPanel = new UIPanel();
            selectorPanel.image = Sprite.getSprite("./farm/tileselector.png");
            selector.addComponent(selectorPanel);
            gameObject.addChild(selector);

            GameObject child = new GameObject(this.gameObject.getEcs());
            child.addComponent(new SpriteUiComponent(stack.getItem().getSprite()));

            TextElement text = new TextElement(String.format("%d", stack.getAmount()), 32);
            GameObject textChild = new GameObject(this.gameObject.getEcs());
            textChild.addComponent(text);

            selector.addChild(textChild);
            selector.addChild(child);
            itemObjects.put(stack, new Slot(selector, text));
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Override
    public void start() {
        transform.position = new Vector2(200, 500);
        transform.worldScale = new Vector2(100, 400);
        panel.padding = new Vector2(10, 10);
        panel.spacing = 0;
        panel.alignment = Alignment.TOP;

        GameObject tg = new GameObject(gameObject.getEcs());
        tg.transform.position = transform.position;
        tg.addComponent(te);

        gameObject.addComponent(panel);

        try {
            gameObject.addComponent(new SpriteUiComponent(Sprite.getSprite("/home/spy/dev/farming/src/main/resources/inventory.png")));
        } catch (Exception e) {
            e.printStackTrace();
        }



        // Register after the panel/gameObject exists, then show anything that
        // was already in the inventory before this script started.
        inventory.addListener(this);
        for (ItemStack stack : inventory.getStacks()) {
            onItemAdded(stack);
        }
    }

    @Override
    public void onItemAdded(ItemStack item) {
        if (item == null)
            return;
        Slot slot = itemObjects.get(item);
        if (slot != null) {
            slot.countText.text = String.format("%d", item.getAmount());
            return;
        }

        create_child(item);
    }

    @Override
    public void update(float deltatime) {
        super.update(deltatime);

        String selectedName = "";
        for (int i = 0; i < inventory.getStacks().size(); i++) {
            ItemStack stack = inventory.getStacks().get(i);
            Slot slot = itemObjects.get(stack);
            if (slot == null) continue;

            UIPanel selectorPanel = slot.selector.getComponent(UIPanel.class);
            if (selectorPanel != null) {
                selectorPanel.enabled = (i == selected_index);
            }

            if (i == selected_index) {
                selectedName = stack.getItem().toString();
            }
        }
        te.text = selectedName;
    }


    @Override
    public void onItemRemoved(ItemStack item) {
        Slot slot = itemObjects.get(item);
        if (slot == null)
            return;

        // The listener fires on every withdrawal; only remove the visual when
        // this stack is empty.
        if (item.getAmount() > 0) {
            slot.countText.text = String.format("%d", item.getAmount());
            return;
        }

        itemObjects.remove(item);
        removeObject(slot.selector);
    }

    private void removeObject(GameObject object) {
        for (GameObject child : object.getChildren()) {
            removeObject(child);
        }
        gameObject.getEcs().removeEntity(object.getId());
    }

}
