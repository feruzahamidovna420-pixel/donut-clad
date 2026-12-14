package dev.nova.setting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import net.minecraft.block.Block;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.util.LinkedHashSet;
import java.util.Set;

/** Tanlangan bloklar to'plami (Block Selector oynasi bilan tahrirlanadi). */
public class BlockListSetting extends Setting {
    private final Set<Block> blocks = new LinkedHashSet<>();

    public BlockListSetting(String name) {
        super(name);
    }

    public boolean contains(Block block) {
        return blocks.contains(block);
    }

    public void toggle(Block block) {
        if (!blocks.remove(block)) {
            blocks.add(block);
        }
    }

    public void clear() {
        blocks.clear();
    }

    public int size() {
        return blocks.size();
    }

    public boolean isEmpty() {
        return blocks.isEmpty();
    }

    @Override
    public JsonElement save() {
        JsonArray arr = new JsonArray();
        for (Block b : blocks) {
            arr.add(new JsonPrimitive(Registries.BLOCK.getId(b).toString()));
        }
        return arr;
    }

    @Override
    public void load(JsonElement element) {
        if (element == null || !element.isJsonArray()) return;
        blocks.clear();
        for (JsonElement e : element.getAsJsonArray()) {
            Identifier id = Identifier.tryParse(e.getAsString());
            if (id != null) {
                Registries.BLOCK.getOrEmpty(id).ifPresent(blocks::add);
            }
        }
    }
}
