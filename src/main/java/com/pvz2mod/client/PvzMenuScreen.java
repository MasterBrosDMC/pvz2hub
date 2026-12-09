package com.pvz2mod.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class PvzMenuScreen extends Screen {
    public PvzMenuScreen() {
        super(Component.literal("Plantas vs Zombies 2"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2 - 100;
        int cy = this.height / 2 - 40;

        this.addRenderableWidget(Button.builder(Component.literal("Seguir Jugando / Siguiente Día"), b -> {
            if (this.minecraft != null && this.minecraft.player != null) {
                this.minecraft.player.connection.sendCommand("pvz siguiente");
                this.onClose();
            }
        }).bounds(cx, cy, 200, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Modo Supervivencia Infinita"), b -> {
            if (this.minecraft != null && this.minecraft.player != null) {
                this.minecraft.player.connection.sendCommand("pvz infinito");
                this.onClose();
            }
        }).bounds(cx, cy + 26, 200, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Salir"), b -> this.onClose())
                .bounds(cx, cy + 52, 200, 20).build());
    }
}
