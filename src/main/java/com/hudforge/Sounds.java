package com.hudforge;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

import java.util.HashMap;

/**
 * Sonidos del mod:
 *  - clicks / hover / burbujas del menú (10 opciones, la 0 es silencio)
 *  - 20 sonidos para golpe, crítico y barrido (la 0 es el sonido original de Minecraft)
 * Todos usan sonidos que ya trae Minecraft (no hace falta ningún archivo .ogg).
 */
public final class Sounds {
    private Sounds() {}

    // ------------------------------------------------------------------ menú
    public static final String[] CLICK_NAMES = {
            "Silencio", "Burbuja", "Clic clásico", "Gota", "Campanita",
            "Cristal", "Madera", "Palanca", "Pop", "Teclado"};
    private static final String[] CLICK_IDS = {
            null, "block.bubble_column.bubble_pop", "ui.button.click", "block.pointed_dripstone.drip_water",
            "block.note_block.chime", "block.amethyst_block.chime", "block.wooden_button.click_on",
            "block.lever.click", "entity.item.pickup", "block.note_block.hat"};
    private static final float[] CLICK_PITCH = {1f, 1.0f, 1.2f, 1.4f, 1.5f, 1.3f, 1.2f, 1.4f, 1.5f, 1.2f};
    private static final float[] CLICK_VOL = {0f, 0.9f, 0.7f, 0.8f, 0.55f, 0.45f, 0.7f, 0.5f, 0.45f, 0.7f};

    // ------------------------------------------------------------------ golpe / crítico / barrido
    /** índice 0 = original de Minecraft; 1..20 = sonidos personalizados. */
    public static final String[] HIT_NAMES = {
            "Original",
            "Burbuja", "Burbuja aguda", "Burbuja grave", "Gota de agua", "Chapoteo",
            "Burbujeo", "Campanita", "Cristal", "Amatista", "Orbe de XP",
            "Pling", "Campana", "Xilófono", "Cencerro", "Clic suave",
            "Pop", "Flecha", "Destello", "Slime", "Subir nivel"};
    private static final String[] HIT_IDS = {
            null,
            "block.bubble_column.bubble_pop", "block.bubble_column.bubble_pop", "block.bubble_column.bubble_pop",
            "block.pointed_dripstone.drip_water", "entity.fishing_bobber.splash",
            "block.bubble_column.upwards_inside", "block.note_block.chime", "block.amethyst_block.chime",
            "block.amethyst_cluster.hit", "entity.experience_orb.pickup",
            "block.note_block.pling", "block.note_block.bell", "block.note_block.xylophone",
            "block.note_block.cow_bell", "ui.button.click",
            "entity.item.pickup", "entity.arrow.hit_player", "entity.firework_rocket.twinkle",
            "entity.slime.squish", "entity.player.levelup"};
    private static final float[] HIT_PITCH = {
            1f,
            1.0f, 1.6f, 0.6f, 1.2f, 1.3f,
            1.4f, 1.5f, 1.2f, 1.1f, 1.0f,
            1.4f, 1.2f, 1.0f, 1.0f, 1.3f,
            1.4f, 1.5f, 1.0f, 1.4f, 1.6f};
    private static final float[] HIT_VOL = {
            1f,
            0.9f, 0.9f, 0.9f, 0.8f, 0.6f,
            0.5f, 0.6f, 0.5f, 0.7f, 0.7f,
            0.6f, 0.6f, 0.7f, 0.6f, 0.7f,
            0.6f, 0.4f, 0.6f, 0.6f, 0.4f};

    private static final HashMap<String, SoundEvent> EVENTS = new HashMap<>();
    private static final java.util.Random RNG = new java.util.Random();
    private static long lastHover, lastHit;

    private static SoundEvent event(String id) {
        SoundEvent ev = EVENTS.get(id);
        if (ev == null) {
            ev = SoundEvent.of(Identifier.ofVanilla(id));
            EVENTS.put(id, ev);
        }
        return ev;
    }

    private static float menuVol() { return Cfg.get().menu.volume; }

    /** Reproduce un sonido sin posición (interfaz). */
    private static void ui(String id, float pitch, float vol) {
        if (id == null || vol <= 0f) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.getSoundManager() == null) return;
        mc.getSoundManager().play(PositionedSoundInstance.master(event(id), pitch, Math.min(1f, vol)));
    }

    private static float jitter(float amount) { return 1f + (RNG.nextFloat() - 0.5f) * 2f * amount; }

    // ------------------------------------------------------------------ API del menú
    /** Click en una opción del menú (con el sonido elegido en la personalización). */
    public static void click(float pitchMul) {
        int i = Cfg.get().menu.clickSound;
        if (i <= 0 || i >= CLICK_IDS.length) return;
        float jit = i == 1 ? jitter(0.18f) : 1f;
        ui(CLICK_IDS[i], CLICK_PITCH[i] * pitchMul * jit, CLICK_VOL[i] * menuVol());
    }

    public static void click() { click(1f); }

    public static void previewClick(int i) {
        if (i <= 0 || i >= CLICK_IDS.length) return;
        ui(CLICK_IDS[i], CLICK_PITCH[i], CLICK_VOL[i] * menuVol());
    }

    /** Burbujita suave al pasar el mouse por encima de una opción. */
    public static void hover() {
        if (!Cfg.get().menu.hoverSound) return;
        long now = System.currentTimeMillis();
        if (now - lastHover < 70) return;
        lastHover = now;
        int i = Cfg.get().menu.clickSound;
        if (i <= 0) return;
        String id = i == 1 ? "block.bubble_column.bubble_pop" : CLICK_IDS[i];
        ui(id, 1.9f * jitter(0.1f), 0.18f * menuVol());
    }

    /** Se revienta una burbuja de fondo / se abre una ventana. */
    public static void pop() {
        ui("block.bubble_column.bubble_pop", 0.8f + RNG.nextFloat() * 0.9f, 0.9f * menuVol());
    }

    public static void open() { ui("block.bubble_column.bubble_pop", 1.5f, 0.8f * menuVol()); }

    public static void close() { ui("block.bubble_column.bubble_pop", 0.7f, 0.8f * menuVol()); }

    // ------------------------------------------------------------------ golpe / crítico / barrido
    /** Prueba un sonido de la lista (para escucharlo al elegirlo). */
    public static void preview(int i) {
        if (i <= 0 || i >= HIT_IDS.length) return;
        Cfg.SoundCfg s = Cfg.get().sound;
        ui(HIT_IDS[i], HIT_PITCH[i] * s.pitch, HIT_VOL[i] * s.volume);
    }

    /**
     * Llamado desde SoundManagerMixin con cada sonido que se va a reproducir.
     * Si es un sonido de ataque del jugador y hay uno personalizado, lo reemplaza y devuelve true.
     */
    public static boolean replaceAttack(SoundInstance si, SoundManager manager) {
        Cfg.SoundCfg cfg = Cfg.get().sound;
        if (!cfg.enabled) return false;
        Identifier id = si.getId();
        if (id == null || !"minecraft".equals(id.getNamespace())) return false;
        String path = id.getPath();
        if (!path.startsWith("entity.player.attack.")) return false;

        int choice;
        boolean dedupe = false;
        switch (path) {
            case "entity.player.attack.crit": choice = cfg.crit; break;
            case "entity.player.attack.sweep": choice = cfg.sweep; break;
            case "entity.player.attack.strong":
            case "entity.player.attack.weak":
            case "entity.player.attack.knockback":
            case "entity.player.attack.nodamage":
                choice = cfg.hit; dedupe = true; break;
            default: return false;
        }
        if (choice <= 0 || choice >= HIT_IDS.length) return false; // 0 = original

        if (dedupe) {
            // un solo golpe puede mandar "strong" + "knockback" casi a la vez
            long now = System.currentTimeMillis();
            if (now - lastHit < 90) return true;
            lastHit = now;
        }

        float pitch = HIT_PITCH[choice] * cfg.pitch * (cfg.randomPitch ? jitter(0.12f) : 1f);
        float vol = Math.min(2f, si.getVolume() * HIT_VOL[choice] * cfg.volume);
        PositionedSoundInstance rep = new PositionedSoundInstance(
                event(HIT_IDS[choice]), si.getCategory(), vol, pitch, Random.create(),
                si.getX(), si.getY(), si.getZ());
        manager.play(rep);
        return true;
    }
}
