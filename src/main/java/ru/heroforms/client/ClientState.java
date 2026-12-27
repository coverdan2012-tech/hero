package ru.heroforms.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import ru.heroforms.Form;
import ru.heroforms.Net;
import java.util.*;

public class ClientState {
    public static class View {
        public Form form = Form.NONE;
        public int anim, ticks;
        public boolean flying;
    }
    private static final Map<UUID, View> VIEWS = new HashMap<>();
    private static int cinematic;
    private static CameraType previous;

    public static View get(UUID id) { return VIEWS.get(id); }
    public static boolean sideView() { return cinematic > 0; }

    public static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath("heroforms", "textures/entity/" + name + ".png");
    }

    public static void apply(Net.Sync p) {
        View v = VIEWS.computeIfAbsent(p.player(), id -> new View());
        v.form = Form.byId(p.form());
        v.flying = p.flying();
        if (p.anim() == 0) return;
        v.anim = p.anim();
        v.ticks = p.anim() == 1 ? 60 : 45;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.getUUID().equals(p.player())) {
            if (cinematic == 0) previous = mc.options.getCameraType();
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            cinematic = Math.max(cinematic, p.anim() == 2 ? 105 : 65);
        }
    }

    public static void tick(Minecraft mc) {
        for (View v : VIEWS.values()) if (v.ticks > 0 && --v.ticks == 0) v.anim = 0;
        if (cinematic > 0 && --cinematic == 0) mc.options.setCameraType(previous);
    }

    public static void clear(Minecraft mc) {
        if (cinematic > 0) mc.options.setCameraType(previous);
        cinematic = 0;
        VIEWS.clear();
    }
}
