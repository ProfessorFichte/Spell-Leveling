package com.spell_leveling.xp;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.spell_leveling.mixin.SpellCloudAccess;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.spell_engine.entity.SpellCloud;
import net.spell_engine.entity.SpellProjectile;
import net.spell_engine.internals.SpellExecution;
import net.spell_engine.internals.delivery.arrow.ArrowExtension;

public final class DeliveryXp {
    private static final class Tracker {
        final Set<UUID> hits = new HashSet<>();
        boolean missed;
    }

    private static final Map<UUID, Tracker> TRACKERS = new HashMap<>();
    private static final ThreadLocal<Deque<Entity>> STACK = ThreadLocal.withInitial(ArrayDeque::new);

    public static void enter(Entity entity) {
        if (!entity.level().isClientSide && (entity instanceof SummonLaunchAccess access && access.spell_leveling$launchSpell() != null || carriesSpell(entity))) {
            STACK.get().push(entity);
            if (entity instanceof SpellCloud cloud && ownerOf(entity) instanceof ServerPlayer player && carriesSpell(entity)) {
                ChannelXp.keepAlive(player, cloud.getSpellEntry());
            }
        }
    }

    public static void exit(Entity entity) {
        Deque<Entity> stack = STACK.get();
        if (stack.peek() == entity) {
            stack.pop();
        }
    }

    public static void resetStack() {
        STACK.get().clear();
    }

    public static void clear() {
        TRACKERS.clear();
        STACK.get().clear();
    }

    public static Entity currentDelivery() {
        return STACK.get().peek();
    }

    public static boolean inCloud() {
        return STACK.get().peek() instanceof SpellCloud cloud && carriesSpell(cloud);
    }

    public static void recordHit(Entity target) {
        Entity delivery = STACK.get().peek();
        if (delivery == null || !(ownerOf(delivery) instanceof ServerPlayer)) {
            return;
        }
        if (XpDebug.on()) {
            XpDebug.log("delivery " + delivery.getType().builtInRegistryHolder().key().location().getPath() + " recorded hit on " + XpDebug.who(target.getUUID()));
        }
        TRACKERS.computeIfAbsent(delivery.getUUID(), id -> new Tracker()).hits.add(target.getUUID());
    }

    public static void openArrowHit(AbstractArrow arrow, Entity target) {
        List<ResourceLocation> ids = arrow.level().isClientSide || !(arrow.getOwner() instanceof ServerPlayer player) || target == player ? List.of() : spellIds(arrow);
        if (ids.isEmpty()) {
            XpScope.open(null, null);
        } else {
            XpScope.open((ServerPlayer) arrow.getOwner(), ids.get(0));
        }
    }

    public static void closeArrowHit(AbstractArrow arrow, Entity target, boolean completed) {
        XpScope.close();
        if (!completed || arrow.level().isClientSide || !(arrow.getOwner() instanceof ServerPlayer player) || target == player || spellIds(arrow).isEmpty()) {
            return;
        }
        if (TRACKERS.computeIfAbsent(arrow.getUUID(), id -> new Tracker()).hits.add(target.getUUID()) && XpDebug.on()) {
            XpDebug.log("arrow of " + player.getName().getString() + " hit " + XpDebug.who(target.getUUID()) + ", spells " + spellIds(arrow));
        }
    }

    public static void onArrowBlockHit(AbstractArrow arrow) {
        if (arrow.level().isClientSide || !(arrow.getOwner() instanceof ServerPlayer player)) {
            return;
        }
        List<ResourceLocation> ids = spellIds(arrow);
        if (ids.isEmpty()) {
            return;
        }
        Tracker tracker = TRACKERS.computeIfAbsent(arrow.getUUID(), id -> new Tracker());
        if (!tracker.hits.isEmpty() || tracker.missed) {
            return;
        }
        tracker.missed = true;
        ids.forEach(id -> awardMiss(player, id));
    }

    public static void onRemoved(Entity entity, Entity.RemovalReason reason) {
        if (entity.level().isClientSide) {
            return;
        }
        if (!reason.shouldDestroy()) {
            TRACKERS.remove(entity.getUUID());
            return;
        }
        if (!(entity instanceof SpellProjectile || entity instanceof SpellCloud || entity instanceof AbstractArrow)) {
            return;
        }
        Tracker tracker = TRACKERS.remove(entity.getUUID());
        if (!(ownerOf(entity) instanceof ServerPlayer player)) {
            return;
        }
        int hits = tracker == null ? 0 : tracker.hits.size();
        boolean missed = tracker != null && tracker.missed;
        XpConfig config = XpSettings.get();
        if (XpDebug.on()) {
            XpDebug.log("delivery " + entity.getType().builtInRegistryHolder().key().location().getPath() + " of " + player.getName().getString() + " ended: " + hits + " distinct hits" + (missed ? ", miss already paid" : "") + ", spells " + spellIds(entity));
        }
        for (ResourceLocation id : spellIds(entity)) {
            if (hits == 0) {
                if (!missed) {
                    awardMiss(player, id);
                }
            } else if (entity instanceof SpellCloud) {
                STACK.get().push(entity);
                XpEngine.award(player, id, groupXp(config.delivery.cloud.target_xp, hits, config.delivery.cloud.max_targets, config), XpDebug.on() ? "cloud " + hits + " targets" : null);
                exit(entity);
            } else {
                XpEngine.award(player, id, extraXp(config.delivery.projectile.extra_hit_xp, hits, config.delivery.projectile.extra_hit_max, config), XpDebug.on() ? "extra_hit " + hits + " targets" : null);
            }
        }
    }

    public static void onMelee(ServerPlayer player, ResourceLocation spellId, int targets) {
        XpConfig config = XpSettings.get();
        if (XpDebug.on()) {
            XpDebug.log(player.getName().getString() + " " + spellId.getPath() + " melee strike with " + targets + " targets");
        }
        if (targets <= 1 || !XpThrottle.allowMelee(player.getUUID(), spellId, player.level().getGameTime(), config.delivery.melee.throttle_ticks)) {
            return;
        }
        XpEngine.award(player, spellId, extraXp(config.delivery.melee.extra_target_bonus_xp, targets, config.delivery.melee.max_extra_targets, config), XpDebug.on() ? "melee_extra " + targets + " targets" : null);
    }

    private static void awardMiss(ServerPlayer player, ResourceLocation spellId) {
        XpConfig config = XpSettings.get();
        if (XpThrottle.allowMiss(player.getUUID(), spellId, player.level().getGameTime(), config.delivery.projectile.miss_throttle_ticks)) {
            XpEngine.award(player, spellId, config.delivery.projectile.miss_bonus_xp, "miss");
        }
    }

    private static double extraXp(double base, int hits, int cap, XpConfig config) {
        double total = 0;
        for (int i = 1; i < hits && i <= cap; i++) {
            total += base * factor(i, config);
        }
        return total;
    }

    private static double groupXp(double base, int hits, int cap, XpConfig config) {
        double total = 0;
        for (int i = 0; i < hits && i < cap; i++) {
            total += base * factor(i, config);
        }
        return total;
    }

    private static double factor(int index, XpConfig config) {
        return Math.max(config.server.anti_farm.repeat_min_factor, Math.pow(config.server.anti_farm.multi_target_decay, index));
    }

    private static Entity ownerOf(Entity entity) {
        return entity instanceof TraceableEntity traceable ? traceable.getOwner() : null;
    }

    private static boolean summoned(Entity entity) {
        SpellExecution.ImpactContext context = null;
        if (entity instanceof SpellProjectile projectile) {
            context = projectile.getImpactContext();
        } else if (entity instanceof SpellCloud cloud) {
            context = ((SpellCloudAccess) cloud).spell_leveling$context();
        }
        return context != null && context.effectiveCaster(entity.level()) != null;
    }

    private static boolean carriesSpell(Entity entity) {
        if (entity instanceof AbstractArrow && entity instanceof ArrowExtension extension) {
            return !extension.getCarriedSpells().isEmpty();
        }
        if (entity instanceof SpellProjectile projectile) {
            return projectile.getSpellEntry() != null && !summoned(entity);
        }
        if (entity instanceof SpellCloud cloud) {
            return cloud.getSpellEntry() != null && !summoned(entity);
        }
        return false;
    }

    private static List<ResourceLocation> spellIds(Entity entity) {
        List<ResourceLocation> ids = new ArrayList<>();
        if (summoned(entity)) {
            return ids;
        }
        if (entity instanceof SpellProjectile projectile && projectile.getSpellEntry() != null) {
            XpEngine.idOf(projectile.getSpellEntry()).ifPresent(ids::add);
        } else if (entity instanceof SpellCloud cloud && cloud.getSpellEntry() != null) {
            XpEngine.idOf(cloud.getSpellEntry()).ifPresent(ids::add);
        } else if (entity instanceof AbstractArrow && entity instanceof ArrowExtension extension) {
            extension.getCarriedSpells().forEach(spell -> XpEngine.idOf(spell).ifPresent(ids::add));
        }
        return ids;
    }
}
