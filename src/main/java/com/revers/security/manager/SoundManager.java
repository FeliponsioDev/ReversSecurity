package com.revers.security.manager;

import com.revers.security.ReversSecurity;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class SoundManager {

    private final ReversSecurity plugin;

    public SoundManager(ReversSecurity plugin) {
        this.plugin = plugin;
    }

    private boolean isEnabled() {
        return plugin.getSettings().isSoundEffectsEnabled();
    }

    public void playStaffModeOn(Player player) {
        if (!isEnabled()) return;
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.0f);
    }

    public void playStaffModeOff(Player player) {
        if (!isEnabled()) return;
        player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.5f, 0.8f);
    }

    public void playFreeze(Player target) {
        if (!isEnabled()) return;
        target.playSound(target.getLocation(), Sound.BLOCK_GLASS_BREAK, 1.0f, 0.5f);
    }

    public void playUnfreeze(Player target) {
        if (!isEnabled()) return;
        target.playSound(target.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.5f, 1.2f);
    }

    public void playMute(Player target) {
        if (!isEnabled()) return;
        target.playSound(target.getLocation(), Sound.ENTITY_STRIDER_HURT, 0.5f, 0.8f);
    }

    public void playUnmute(Player target) {
        if (!isEnabled()) return;
        target.playSound(target.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.5f, 1.5f);
    }

    public void playBan(Player target) {
        if (!isEnabled()) return;
        target.playSound(target.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 0.8f);
    }

    public void playKick(Player target) {
        if (!isEnabled()) return;
        target.playSound(target.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 0.5f, 0.5f);
    }

    public void playWarn(Player target) {
        if (!isEnabled()) return;
        target.playSound(target.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.5f, 1.0f);
    }

    public void playReport(Player reporter) {
        if (!isEnabled()) return;
        reporter.playSound(reporter.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.5f);
    }

    public void playSos(Player sender) {
        if (!isEnabled()) return;
        sender.playSound(sender.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.3f, 1.0f);
    }

    public void playVanishOn(Player player) {
        if (!isEnabled()) return;
        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 0.3f, 1.2f);
    }

    public void playVanishOff(Player player) {
        if (!isEnabled()) return;
        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 0.3f, 0.8f);
    }
}