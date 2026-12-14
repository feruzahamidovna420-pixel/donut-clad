package dev.nova.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class ModeSetting extends Setting {
    private final String[] modes;
    private int index;

    public ModeSetting(String name, String... modes) {
        super(name);
        this.modes = modes;
    }

    public String get() {
        return modes[index];
    }

    public int getIndex() {
        return index;
    }

    public void cycle() {
        index = (index + 1) % modes.length;
    }

    @Override
    public JsonElement save() {
        return new JsonPrimitive(modes[index]);
    }

    @Override
    public void load(JsonElement element) {
        if (element == null || !element.isJsonPrimitive()) return;
        String s = element.getAsString();
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equals(s)) {
                index = i;
                return;
            }
        }
    }
}
