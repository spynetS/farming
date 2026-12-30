package com.example.testgame;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import com.example.testgame.inventory.Inventory;
import com.example.testgame.inventory.InventoryListener;
import com.example.testgame.inventory.ItemStack;
import com.example.testgame.items.Item;
import com.example.testgame.machines.Ingredient;
import com.example.testgame.machines.Recipe;
import com.github.spynets.speler.Vector2;
import com.github.spynets.speler.ecs.components.ui.Alignment;
import com.github.spynets.speler.ecs.components.ui.Layout;
import com.github.spynets.speler.ecs.components.ui.SpriteUiComponent;
import com.github.spynets.speler.ecs.components.ui.TextElement;
import com.github.spynets.speler.ecs.components.ui.UIPanel;
import com.github.spynets.speler.resources.ResourceManager.Sprite;
import com.github.spynets.speler.scripting.GameObject;
import com.github.spynets.speler.scripting.Script;

/**
 * Shows the currently selected recipe: what it needs, what it produces and,
 * when an inventory is provided, how much of each ingredient the player has.
 */
public class RecipePanel extends Script implements InventoryListener {

    private static final float PANEL_WIDTH = 380f;
    private static final float PANEL_HEIGHT = 280f;
    private static final float ROW_HEIGHT = 30f;
    private static final float ICON_SIZE = 24f;

    private static final Color TITLE_COLOR = new Color(235, 235, 235);
    private static final Color HEADER_COLOR = new Color(180, 180, 180);
    private static final Color OUTPUT_COLOR = new Color(255, 230, 140);
    private static final Color OK_COLOR = new Color(130, 220, 130);
    private static final Color MISSING_COLOR = new Color(240, 120, 120);

    public Recipe recipe;

    private final UIPanel panel = new UIPanel();
    private final TextElement titleEl = new TextElement("", 24);
    private final List<GameObject> dynamicChildren = new ArrayList<>();

    private Inventory inventory;
    private Recipe shownRecipe;
    private boolean listenerRegistered = false;

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public void start() {
        super.start();

        gameObject.addComponent(panel);
        panel.padding = new Vector2(16f, 14f);
        panel.spacing = 6f;
        panel.alignment = Alignment.TOP;
        gameObject.transform.worldScale = new Vector2(PANEL_WIDTH, PANEL_HEIGHT);
        gameObject.transform.position = new Vector2(500f, 190f);

        try {
            panel.image = Sprite.getSprite("farm/panel.png");
        } catch (Exception e) {
            e.printStackTrace();
        }

        titleEl.color = TITLE_COLOR;
        GameObject title = new GameObject(gameObject.getEcs());
        title.addComponent(titleEl);
        gameObject.addChild(title);

        if (inventory != null && !listenerRegistered) {
            inventory.addListener(this);
            listenerRegistered = true;
        }

        panel.enabled = false;
    }

    @Override
    public void update(float deltatime) {
        if (recipe != shownRecipe) {
            shownRecipe = recipe;
            rebuild();
        }
    }

    private void rebuild() {
        clearDynamicChildren();

        if (shownRecipe == null) {
            panel.enabled = false;
            titleEl.text = "";
            return;
        }

        panel.enabled = true;
        titleEl.text = String.format("%s  -  %ds", shownRecipe.getId(), shownRecipe.getTime());

        addHeader("Needs");
        for (Ingredient ingredient : shownRecipe.getInput()) {
            int have = count(ingredient.getItem());
            int need = ingredient.getAmount();
            boolean satisfied = have >= need;

            String label;
            Color color;
            if (inventory != null) {
                label = String.format("%s   %d / %d", ingredient.getItem(), have, need);
                color = satisfied ? OK_COLOR : MISSING_COLOR;
            } else {
                label = String.format("%s   x%d", ingredient.getItem(), need);
                color = TITLE_COLOR;
            }
            addItemRow(ingredient.getItem(), label, color);
        }

        addHeader("Makes");
        for (ItemStack output : shownRecipe.getOutput()) {
            String label = String.format("%s   x%d", output.getItem(), output.getAmount());
            addItemRow(output.getItem(), label, OUTPUT_COLOR);
        }
    }

    private void addHeader(String text) {
        GameObject row = new GameObject(gameObject.getEcs());
        TextElement label = new TextElement(text, 18);
        label.color = HEADER_COLOR;
        row.addComponent(label);
        gameObject.addChild(row);
        dynamicChildren.add(row);
    }

    private void addItemRow(Item item, String text, Color color) {
        GameObject row = new GameObject(gameObject.getEcs());

        UIPanel rowPanel = new UIPanel();
        rowPanel.layout = new RowLayout(10f);
        rowPanel.image = "";
        rowPanel.padding = new Vector2(0f, 0f);
        row.addComponent(rowPanel);
        gameObject.addChild(row);
        row.transform.worldScale = new Vector2(PANEL_WIDTH - 32f, ROW_HEIGHT);

        GameObject icon = new GameObject(gameObject.getEcs());
        icon.addComponent(new SpriteUiComponent(item.getSprite()));
        icon.transform.worldScale = new Vector2(ICON_SIZE, ICON_SIZE);
        row.addChild(icon);

        GameObject labelObject = new GameObject(gameObject.getEcs());
        TextElement label = new TextElement(text, 20);
        label.color = color;
        labelObject.addComponent(label);
        row.addChild(labelObject);

        dynamicChildren.add(row);
    }

    private int count(Item item) {
        if (inventory == null) return 0;

        int total = 0;
        for (ItemStack stack : inventory.getStacks()) {
            if (stack.getItem().equals(item)) {
                total += stack.getAmount();
            }
        }
        return total;
    }

    private void clearDynamicChildren() {
        for (GameObject child : dynamicChildren) {
            for (GameObject grandChild : child.getChildren()) {
                gameObject.getEcs().removeEntity(grandChild.getId());
            }
            gameObject.getEcs().removeEntity(child.getId());
        }
        dynamicChildren.clear();
    }

    @Override
    public void onItemAdded(ItemStack item) {
        if (shownRecipe != null) rebuild();
    }

    @Override
    public void onItemRemoved(ItemStack item) {
        if (shownRecipe != null) rebuild();
    }

    /** Lays children out in a single horizontal line. */
    private static class RowLayout implements Layout {
        private final float gap;

        RowLayout(float gap) {
            this.gap = gap;
        }

        @Override
        public void position(UIPanel panel) {
            if (panel.transform == null || panel.children == null) return;

            List<com.github.spynets.speler.ecs.components.ui.UIElement> children = new ArrayList<>();
            float totalWidth = 0f;
            for (com.github.spynets.speler.ecs.components.ui.UIElement child : panel.children) {
                if (child == null || child.transform == null) continue;
                children.add(child);
                totalWidth += child.getSize().getX();
            }
            if (children.isEmpty()) return;

            totalWidth += gap * (children.size() - 1);

            float left = panel.transform.position.getX() - panel.transform.worldScale.getX() * 0.5f
                    + panel.padding.getX();
            float centerY = panel.transform.position.getY();

            float x = left;
            for (com.github.spynets.speler.ecs.components.ui.UIElement child : children) {
                float width = child.getSize().getX();
                child.transform.position.setX(x + width * 0.5f);
                child.transform.position.setY(centerY);
                x += width + gap;
            }
        }
    }
}
