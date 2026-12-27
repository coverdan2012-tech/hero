package ru.heroforms;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import java.util.*;

public class HeroMod implements ModInitializer {
    private static class State {
        Form form = Form.NONE;
        boolean flying;
        int transform = -1, combo = -1;   // счётчики анимаций в тиках, -1 = не идёт
    }
    private static final Map<UUID, State> STATES = new HashMap<>();
    private static State state(ServerPlayer p) { return STATES.computeIfAbsent(p.getUUID(), id -> new State()); }

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(Net.Action.TYPE, Net.Action.CODEC);
        PayloadTypeRegistry.playS2C().register(Net.Sync.TYPE, Net.Sync.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(Net.Action.TYPE, (payload, ctx) ->
                ctx.server().execute(() -> handle(ctx.player(), payload.action())));
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                STATES.forEach((id, s) -> sender.sendPacket(new Net.Sync(id, s.form.ordinal(), 0, s.flying))));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayer p = handler.getPlayer();
            setFlight(p, state(p), false);
            state(p).form = Form.NONE;
            sync(p, 0);
            STATES.remove(p.getUUID());
        });
        ServerPlayerEvents.AFTER_RESPAWN.register((oldP, newP, alive) -> {
            State s = state(newP);
            s.flying = false; s.combo = -1; s.transform = -1;
            if (s.form == Form.NOVA) s.form = Form.LIRA;
            sync(newP, 0);
        });
    }

    private void handle(ServerPlayer p, int action) {
        if (!p.isAlive() || p.isSpectator()) return;
        State s = state(p);
        if (s.combo >= 0 || s.transform >= 0) return;
        if (action >= 0 && action <= 3) {
            setFlight(p, s, false);
            p.removeEffect(MobEffects.SLOWNESS);
            p.removeEffect(MobEffects.STRENGTH);
            p.removeEffect(MobEffects.RESISTANCE);
            s.form = Form.byId(action);
            s.transform = 0;
            sync(p, s.form == Form.NONE ? 0 : 1);
            sound(p, SoundEvents.BEACON_ACTIVATE, 1.4f);
        } else if (action == -1 && s.form == Form.AVREL) {
            setFlight(p, s, !s.flying);
            sound(p, s.flying ? SoundEvents.ENDER_DRAGON_FLAP : SoundEvents.AMETHYST_BLOCK_CHIME, 1.2f);
            sync(p, 0);
        } else if (action == -1 && s.form == Form.LIRA) {
            s.combo = 0;
            sync(p, 2);
            sound(p, SoundEvents.AMETHYST_BLOCK_CHIME, 1.6f);
        }
    }

    private void tick(MinecraftServer server) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            State s = STATES.get(p.getUUID());
            if (s == null || !p.isAlive()) continue;
            ServerLevel level = p.level();

            if (s.form == Form.NIKITA && server.getTickCount() % 10 == 0) {
                p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 0, false, false));
                p.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 30, 3, false, false));
                p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 30, 0, false, false));
            }
            if (s.flying) level.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 0.2, p.getZ(), 1, 0.2, 0.05, 0.2, 0.01);

            if (s.transform >= 0) {
                int t = s.transform++;
                if (s.form != Form.NONE) spiral(p, t, ParticleTypes.END_ROD);
                if (t == 20) sound(p, SoundEvents.ILLUSIONER_CAST_SPELL, 1.2f);
                if (t == 50) {
                    level.sendParticles(ParticleTypes.FIREWORK, p.getX(), p.getY() + 1, p.getZ(), 60, 0.3, 0.6, 0.3, 0.2);
                    sound(p, SoundEvents.PLAYER_LEVELUP, 1f);
                }
                if (t >= 60) s.transform = -1;
            }

            if (s.combo >= 0) {
                int t = s.combo++;
                if (t < 40 && t % 8 == 0) level.sendParticles(ParticleTypes.NOTE, p.getX(), p.getY() + 2.2, p.getZ(), 3, 0.5, 0.2, 0.5, 1);
                if (t == 40) wave(p, ParticleTypes.CHERRY_LEAVES);
                if (t == 55) { s.form = Form.NOVA; sync(p, 1); sound(p, SoundEvents.BEACON_POWER_SELECT, 1.5f); }
                if (t > 55 && t < 80) spiral(p, t, ParticleTypes.WITCH);
                if (t == 80) wave(p, ParticleTypes.WITCH);
                if (t == 100) { s.form = Form.LIRA; sync(p, 0); sound(p, SoundEvents.AMETHYST_BLOCK_CHIME, 1f); s.combo = -1; }
            }
        }
    }

    /** 30 урона всем мобам в радиусе 10 блоков */
    private void wave(ServerPlayer p, ParticleOptions particle) {
        ServerLevel level = p.level();
        for (Mob mob : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(10),
                m -> m.isAlive() && m.distanceToSqr(p) <= 100)) {
            mob.hurtServer(level, level.damageSources().playerAttack(p), 30f);
        }
        for (int r = 2; r <= 10; r += 2)
            for (int i = 0; i < 36; i++) {
                double a = Math.PI * i / 18;
                level.sendParticles(particle, p.getX() + Math.cos(a) * r, p.getY() + 0.5, p.getZ() + Math.sin(a) * r, 1, 0, 0, 0, 0);
            }
        sound(p, SoundEvents.FIREWORK_ROCKET_TWINKLE, 1f);
    }

    private void spiral(ServerPlayer p, int t, ParticleOptions particle) {
        for (int i = 0; i < 3; i++) {
            double a = t * 0.4 + i * Math.PI * 2 / 3;
            p.level().sendParticles(particle, p.getX() + Math.cos(a), p.getY() + (t % 30) / 13.0, p.getZ() + Math.sin(a), 1, 0, 0, 0, 0);
        }
    }

    private void setFlight(ServerPlayer p, State s, boolean on) {
        if (!on && !s.flying) return;
        s.flying = on;
        boolean creative = p.isCreative() || p.isSpectator();
        p.getAbilities().mayfly = on || creative;
        p.getAbilities().flying = on;
        p.onUpdateAbilities();
        if (on) p.setDeltaMovement(0, 0.5, 0);
        else p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0, false, false));
        p.hurtMarked = true;
    }

    private void sound(ServerPlayer p, SoundEvent sound, float pitch) {
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), sound, SoundSource.PLAYERS, 1f, pitch);
    }

    private void sync(ServerPlayer p, int anim) {
        State s = state(p);
        Net.Sync packet = new Net.Sync(p.getUUID(), s.form.ordinal(), anim, s.flying);
        for (ServerPlayer other : p.level().getServer().getPlayerList().getPlayers())
            ServerPlayNetworking.send(other, packet);
    }
}
