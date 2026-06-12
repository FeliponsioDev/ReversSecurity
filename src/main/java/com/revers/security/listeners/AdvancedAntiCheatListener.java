package com.revers.security.listeners;

import com.revers.security.ReversSecurity;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.util.Vector;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class AdvancedAntiCheatListener implements Listener {

    private final ReversSecurity plugin;
    
    private final Map<UUID, PlayerData> playerDataMap = new ConcurrentHashMap<>();
    private final Map<String, AtomicLong> lastAlertTime = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastAutoBanTime = new ConcurrentHashMap<>();

    public AdvancedAntiCheatListener(ReversSecurity plugin) {
        this.plugin = plugin;
        startViolationDecay();
    }

    private void startViolationDecay() {
        int decaySeconds = plugin.getSettings().getViolationDecaySeconds();
        if (decaySeconds <= 0) return;

        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (PlayerData data : playerDataMap.values()) {
                data.decayAutoBanViolations();
            }
        }, decaySeconds * 20L, decaySeconds * 20L);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        playerDataMap.remove(uuid);
        lastAlertTime.keySet().removeIf(k -> k.startsWith(uuid.toString()));
        lastAutoBanTime.remove(uuid);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        
        // Ignorar jugadores con permisos o en modos especiales
        if (!shouldCheck(player)) {
            return;
        }

        PlayerData data = playerDataMap.computeIfAbsent(player.getUniqueId(), k -> new PlayerData());
        Location from = event.getFrom();
        Location to = event.getTo();

        // Solo procesar si hay movimiento real
        if (from.getBlockX() == to.getBlockX() && 
            from.getBlockY() == to.getBlockY() && 
            from.getBlockZ() == to.getBlockZ()) {
            return;
        }

        // Detección de Speed
        checkSpeed(player, from, to, data);
        
        // Detección de Fly/Hover
        checkFly(player, from, to, data);
        
        // Detección de NoFall
        checkNoFall(player, from, to, data);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) {
            return;
        }

        if (!shouldCheck(attacker)) {
            return;
        }

        // Detección de Reach
        checkReach(attacker, event.getEntity(), event);
        
        // Detección de Killaura (CPS y ángulos)
        checkKillaura(attacker, event.getEntity(), event);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        if (!shouldCheck(player)) {
            return;
        }

        PlayerData data = playerDataMap.get(player.getUniqueId());
        if (data != null) {
            data.setLastDamageTime(System.currentTimeMillis());
        }
    }

    private boolean shouldCheck(Player player) {
        if (!plugin.getSettings().isAntiCheatEnabled()) return false;
        if (player.hasPermission("revers.bypass.anticheat")) return false;
        if (!plugin.getSettings().getCheckWorldBlacklist().isEmpty() &&
            plugin.getSettings().getCheckWorldBlacklist().contains(player.getWorld().getName())) return false;
        if (!plugin.getSettings().getCheckPlayerWhitelist().isEmpty() &&
            plugin.getSettings().getCheckPlayerWhitelist().contains(player.getName())) return false;
        return player.getGameMode() == GameMode.SURVIVAL &&
               !player.isFlying() &&
               !player.getAllowFlight();
    }

    private void checkSpeed(Player player, Location from, Location to, PlayerData data) {
        if (!plugin.getSettings().isAntiCheatSpeedEnabled()) {
            return;
        }

        // Calcular distancia horizontal
        Location fromHorizontal = from.clone();
        fromHorizontal.setY(0);
        Location toHorizontal = to.clone();
        toHorizontal.setY(0);
        double horizontalDistance = fromHorizontal.distance(toHorizontal);
        
        // Verificar si excede la velocidad máxima permitida
        if (horizontalDistance > plugin.getSettings().getMaxSpeed()) {
            long currentTime = System.currentTimeMillis();
            data.incrementSpeedViolations();
            
            // Alertar si hay múltiples violaciones
            if (data.getSpeedViolations() >= 3) {
                if (canSendAlert(player.getUniqueId(), "speed")) {
                    sendAlert("Speed", player, 
                        String.format("Velocidad anómala: %.3f bloques/tick", horizontalDistance));
                    data.resetSpeedViolations();
                }
            }
        } else {
            // Reducir violaciones si se mueve normalmente
            data.decrementSpeedViolations();
        }
    }

    private void checkFly(Player player, Location from, Location to, PlayerData data) {
        if (!plugin.getSettings().isAntiCheatFlyEnabled()) {
            return;
        }

        double verticalSpeed = to.getY() - from.getY();

        // Detección server-side de suelo (isOnGround del cliente es spoofeable por fly hacks)
        boolean serverOnGround = player.isOnGround()
            || to.getBlock().getType().isSolid()
            || to.clone().subtract(0, 0.1, 0).getBlock().getType().isSolid();

        if (to.getBlock().isLiquid() || to.clone().subtract(0, 1, 0).getBlock().isLiquid() || serverOnGround) {
            data.setAirTicks(0);
            data.setFlyHoverTicks(0);
            return;
        }

        data.incrementAirTicks();

        // Hover detection: flotando en el aire sin caer
        if (data.getAirTicks() > 10 && Math.abs(verticalSpeed) < 0.05) {
            data.incrementFlyHoverTicks();
            if (data.getFlyHoverTicks() > 5) {
                if (canSendAlert(player.getUniqueId(), "fly")) {
                    sendAlert("Fly", player,
                        String.format("Hover sospechoso: %d ticks en aire, velocidad vertical: %.3f",
                        data.getAirTicks(), verticalSpeed));
                }
            }
        } else {
            data.setFlyHoverTicks(0);
        }

        // Velocidad vertical anómala
        if (Math.abs(verticalSpeed) > plugin.getSettings().getMaxVerticalSpeed()) {
            if (canSendAlert(player.getUniqueId(), "fly")) {
                sendAlert("Fly", player,
                    String.format("Vuelo sospechoso: %d ticks en aire, velocidad vertical: %.3f",
                    data.getAirTicks(), verticalSpeed));
            }
        }
    }

    private void checkNoFall(Player player, Location from, Location to, PlayerData data) {
        if (!plugin.getSettings().isAntiCheatNoFallEnabled()) {
            return;
        }

        boolean nowOnGround = player.isOnGround();

        // Track manual de caída (Bukkit resetea getFallDistance() antes del handler)
        double yDiff = from.getY() - to.getY();
        if (yDiff > 0) {
            data.setFallDistance(data.getFallDistance() + yDiff);
        }

        // Detecta cuando el jugador aterriza tras una caída larga
        if (!data.isWasOnGround() && nowOnGround) {
            if (data.getFallDistance() > 3.0) {
                long timeSinceDamage = System.currentTimeMillis() - data.getLastDamageTime();

                // Si no recibió daño al aterrizar, probablemente usa NoFall
                if (timeSinceDamage > 1000) {
                    if (canSendAlert(player.getUniqueId(), "nofall")) {
                        sendAlert("NoFall", player,
                            String.format("Caída de %.1f bloques sin recibir daño", data.getFallDistance()));
                    }
                }
            }
            data.setFallDistance(0);
        }

        data.setWasOnGround(nowOnGround);
    }

    private void checkReach(Player attacker, Entity target, EntityDamageByEntityEvent event) {
        if (!plugin.getSettings().isAntiCheatReachEnabled()) {
            return;
        }

        double distance = attacker.getEyeLocation().distance(target.getBoundingBox().getCenter().toLocation(target.getWorld()));
        
        if (distance > plugin.getSettings().getMaxReach()) {
            if (canSendAlert(attacker.getUniqueId(), "reach")) {
                sendAlert("Reach", attacker, 
                    String.format("Golpeó a %s a %.2f bloques de distancia", 
                    target.getName(), distance));
            }
        }
    }

    private void checkKillaura(Player attacker, Entity target, EntityDamageByEntityEvent event) {
        if (!plugin.getSettings().isAntiCheatKillauraEnabled()) {
            return;
        }

        UUID uuid = attacker.getUniqueId();
        PlayerData data = playerDataMap.get(uuid);
        if (data == null) {
            data = new PlayerData();
            playerDataMap.put(uuid, data);
        }

        long currentTime = System.currentTimeMillis();
        
        // Detección de CPS (Clicks Per Second)
        if (data.getLastAttackTime() > 0) {
            long timeDiff = currentTime - data.getLastAttackTime();
            double cps = 1000.0 / timeDiff;
            
            if (cps > plugin.getSettings().getMaxCps()) {
                if (canSendAlert(uuid, "killaura_cps")) {
                    sendAlert("Killaura", attacker, 
                        String.format("CPS anómalo: %.1f clicks/segundo", cps));
                }
            }
        }
        
        // Detección de ángulos imposibles
        Vector attackerDir = attacker.getLocation().getDirection();
        Vector toTarget = target.getLocation().toVector().subtract(attacker.getLocation().toVector()).normalize();
        double dot = attackerDir.dot(toTarget);
        if (dot > 1.0) dot = 1.0;
        if (dot < -1.0) dot = -1.0;
        double angle = Math.toDegrees(Math.acos(dot));
        
        if (angle > plugin.getSettings().getMaxAngleChange()) {
            if (canSendAlert(uuid, "killaura_angle")) {
                sendAlert("Killaura", attacker, 
                    String.format("Ángulo de ataque imposible: %.1f grados", angle));
            }
        }
        
        data.setLastAttackTime(currentTime);
    }

    private boolean canSendAlert(UUID playerUuid, String checkType) {
        long currentTime = System.currentTimeMillis();
        String key = playerUuid.toString() + ":" + checkType;
        AtomicLong lastAlert = lastAlertTime.computeIfAbsent(key, k -> new AtomicLong(0));

        long cooldown = plugin.getSettings().getAlertCooldownMs();
        if (cooldown <= 0) return true;

        if (currentTime - lastAlert.get() < cooldown) {
            return false;
        }

        lastAlert.set(currentTime);
        return true;
    }

    private void sendAlert(String check, Player player, String details) {
        Map<String, String> placeholders = Map.of(
            "player", player.getName(),
            "check", check,
            "details", details,
            "time", java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))
        );

        plugin.getServer().getOnlinePlayers().stream()
                .filter(p -> p.hasPermission("revers.staff"))
                .forEach(p -> p.sendMessage(plugin.getConfigManager().message("anti-cheat.alert-chat", placeholders)));

        plugin.getWebhookManager().sendConfiguredEmbed("anticheat", placeholders);

        checkAutoBan(check, player);
    }

    private void checkAutoBan(String check, Player player) {
        int threshold = plugin.getSettings().getAutoBanThreshold(check);
        if (threshold <= 0) {
            return;
        }

        PlayerData data = playerDataMap.get(player.getUniqueId());
        if (data == null) {
            return;
        }

        int violations = data.incrementAutoBanViolations(check);
        if (violations < threshold) {
            return;
        }

        long now = System.currentTimeMillis();
        Long lastBan = lastAutoBanTime.get(player.getUniqueId());
        if (lastBan != null && (now - lastBan) < 30000) {
            return;
        }
        lastAutoBanTime.put(player.getUniqueId(), now);

        String reason = "AutoBan: " + check + " (Violaciones: " + violations + ")";
        String banCommand = "ban " + player.getName() + " " + reason;
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), banCommand);

        String broadcast = plugin.getConfigManager().message("auto-ban.broadcast")
                .replace("{player}", player.getName())
                .replace("{check}", check);
        Bukkit.broadcastMessage(broadcast);

        Map<String, String> banPlaceholders = Map.of(
            "player", player.getName(),
            "check", check,
            "details", reason,
            "time", java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))
        );
        plugin.getWebhookManager().sendConfiguredEmbed("staff-actions", banPlaceholders);

        data.resetAutoBanViolations();
        player.kickPlayer(plugin.getConfigManager().message("auto-ban.kick-message").replace("{check}", check));
    }

    private static class PlayerData {
        private long lastAttackTime = 0;
        private long lastDamageTime = 0;
        private int airTicks = 0;
        private int flyHoverTicks = 0;
        private int speedViolations = 0;
        private boolean wasOnGround = true;
        private double fallDistance = 0;
        private final Map<String, Integer> autoBanViolations = new ConcurrentHashMap<>();

        public void incrementAirTicks() {
            airTicks++;
        }
        
        public void setAirTicks(int airTicks) {
            this.airTicks = airTicks;
        }
        
        public int getAirTicks() {
            return airTicks;
        }

        public void incrementFlyHoverTicks() {
            flyHoverTicks++;
        }

        public void setFlyHoverTicks(int flyHoverTicks) {
            this.flyHoverTicks = flyHoverTicks;
        }

        public int getFlyHoverTicks() {
            return flyHoverTicks;
        }

        public void incrementSpeedViolations() {
            speedViolations = Math.min(speedViolations + 1, 10);
        }
        
        public void decrementSpeedViolations() {
            speedViolations = Math.max(0, speedViolations - 1);
        }
        
        public void resetSpeedViolations() {
            speedViolations = 0;
        }
        
        public int getSpeedViolations() {
            return speedViolations;
        }
        
        public void setLastAttackTime(long lastAttackTime) {
            this.lastAttackTime = lastAttackTime;
        }
        
        public long getLastAttackTime() {
            return lastAttackTime;
        }

        public double getFallDistance() {
            return fallDistance;
        }

        public void setFallDistance(double fallDistance) {
            this.fallDistance = fallDistance;
        }

        public void setLastDamageTime(long lastDamageTime) {
            this.lastDamageTime = lastDamageTime;
        }
        
        public long getLastDamageTime() {
            return lastDamageTime;
        }

        public boolean isWasOnGround() {
            return wasOnGround;
        }

        public void setWasOnGround(boolean wasOnGround) {
            this.wasOnGround = wasOnGround;
        }

        public int incrementAutoBanViolations(String check) {
            return autoBanViolations.merge(check, 1, Integer::sum);
        }

        public void resetAutoBanViolations() {
            autoBanViolations.clear();
        }

        public void decayAutoBanViolations() {
            autoBanViolations.replaceAll((check, count) -> Math.max(0, count - 1));
            autoBanViolations.values().removeIf(count -> count <= 0);
        }
        
    }
}
