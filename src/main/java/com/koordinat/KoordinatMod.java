package com.koordinat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;

import java.util.Map;
import java.util.TreeMap;

public class KoordinatMod implements ClientModInitializer {
    public record Oyuncu(String ad, String x, String y, String z, String boyut, long gorulme) {}

    // Isme gore sirali; menzilden cikan oyuncunun son konumu burada kalir
    public static final Map<String, Oyuncu> OYUNCULAR = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof GameMenuScreen) {
                Screens.getButtons(screen).add(ButtonWidget
                        .builder(Text.literal("Koordinatlar"), b -> client.setScreen(new KoordinatScreen(screen)))
                        .dimensions(4, 4, 90, 20)
                        .build());
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null || client.player == null) return;
            String boyut = client.world.getRegistryKey().getValue().toString();
            for (PlayerEntity p : client.world.getPlayers()) {
                if (p == client.player) continue;
                String ad = p.getName().getString();
                OYUNCULAR.put(ad, new Oyuncu(ad,
                        String.valueOf(p.getBlockX()),
                        String.valueOf(p.getBlockY()),
                        String.valueOf(p.getBlockZ()),
                        boyut, System.currentTimeMillis()));
            }
        });

        // Baska sunucuya gecince eski konumlari sil
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> OYUNCULAR.clear());
    }
}
