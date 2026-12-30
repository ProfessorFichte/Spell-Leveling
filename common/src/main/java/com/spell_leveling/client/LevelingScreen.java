package com.spell_leveling.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.spell_leveling.group.LevelingGroup;
import com.spell_leveling.group.LevelingGroups;
import com.spell_leveling.level.GroupLevel;
import com.spell_leveling.level.PlayerSpellProgress;
import com.spell_leveling.level.SpellProgress;
import com.spell_leveling.network.ClientRequests;
import com.spell_leveling.network.ClientState;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.spell_engine.api.spell.Spell;
import net.spell_engine.api.spell.registry.SpellRegistry;
import net.spell_engine.client.util.SpellRender;

public final class LevelingScreen extends Screen {
    private static final int VISIBLE_ROWS = GuiTextures.LIST_HEIGHT / GuiTextures.ENTRY_HEIGHT;
    private static final int ROWS_HEIGHT = VISIBLE_ROWS * GuiTextures.ENTRY_HEIGHT;
    private static final int TAB_SPACING = GuiTextures.TAB_WIDTH + 2;
    private static final int ARROW_WIDTH = 12;
    private static final int TABS_WITHOUT_ARROWS = (GuiTextures.WINDOW_WIDTH - 12) / TAB_SPACING;
    private static final int TABS_WITH_ARROWS = (GuiTextures.WINDOW_WIDTH - 2 * (ARROW_WIDTH + 2) - 4) / TAB_SPACING;
    private static final int TAB_RISE = 28;

    private record Row(ResourceLocation id, LevelingGroup.SpellEntry entry, SpellProgress progress, Component name, String sortName, int maxLevel, long needed,
                       ResourceLocation primary, List<ResourceLocation> others, boolean groupRow) {
        boolean atMax() {
            return maxLevel >= 0 && progress.level() >= maxLevel;
        }
    }

    private record Tab(ResourceLocation id, LevelingGroup group, ItemStack icon, Component name, List<Row> rows, int groupLevel) {
        ResourceLocation texture() {
            return group.iconTexture().or(() -> group.spellIcon().map(SpellRender::iconTexture)).orElse(null);
        }
    }

    private List<Tab> tabs = List.of();
    private ResourceLocation selectedGroup;
    private int left;
    private int top;
    private boolean tabChanged;
    private int tabOffset;
    private PlayerSpellProgress builtFrom;
    private Map<ResourceLocation, LevelingGroup> builtGroups;
    private boolean revealSelected = true;
    private Button tabLeft;
    private Button tabRight;
    private int scroll;
    private boolean draggingScroller;
    private int ticks;
    private final Screen parent;

    public LevelingScreen() {
        this(null);
    }

    public LevelingScreen(@Nullable Screen parent) {
        super(Component.translatable("spell_leveling.screen.title"));
        this.parent = parent;
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }

    @Override
    public void removed() {
        if (tabChanged) {
            tabChanged = false;
            ClientSettings.save();
        }
    }

    @Override
    protected void init() {
        selectedGroup = ResourceLocation.tryParse(ClientSettings.get().gui.last_tab);
        revealSelected = true;
        left = (width - GuiTextures.WINDOW_WIDTH) / 2;
        top = Math.max(TAB_RISE, (height - GuiTextures.WINDOW_HEIGHT) / 2);
        tabLeft = addRenderableWidget(Button.builder(Component.literal("<"), button -> shiftTabs(-1)).bounds(left, tabY() + 4, ARROW_WIDTH, 20).build());
        tabRight = addRenderableWidget(Button.builder(Component.literal(">"), button -> shiftTabs(1)).bounds(left + GuiTextures.WINDOW_WIDTH - ARROW_WIDTH, tabY() + 4, ARROW_WIDTH, 20).build());
        refreshData();
        ClientRequests.requestProgress();
    }

    @Override
    public void tick() {
        refreshData();
        if (++ticks % Math.max(1, ClientSettings.get().gui.refresh_ticks) == 0 && minecraft != null && minecraft.getConnection() != null) {
            ClientRequests.requestProgress();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void refreshData() {
        PlayerSpellProgress current = ClientState.progress();
        Map<ResourceLocation, LevelingGroup> currentGroups = LevelingGroups.all();
        if (current != builtFrom || currentGroups != builtGroups) {
            builtFrom = current;
            builtGroups = currentGroups;
            tabs = buildTabs(current);
        }
        updateSelection();
    }

    private List<Tab> buildTabs(PlayerSpellProgress progress) {
        List<Tab> found = new ArrayList<>();
        if (minecraft != null && minecraft.level != null) {
            Registry<Spell> registry = SpellRegistry.from(minecraft.level);
            LevelingGroups.all().entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(group -> {
                        List<Row> rows = new ArrayList<>();
                        group.getValue().spells().forEach((spellId, entry) -> {
                            SpellProgress spellProgress = progress.spells().get(spellId);
                            if (spellProgress == null || !spellProgress.discovered() || !registry.containsKey(spellId)) {
                                return;
                            }
                            LevelingGroups.Resolved primary = LevelingGroups.forSpell(spellId).filter(resolved -> resolved.entry() != null).orElse(null);
                            if (primary == null) {
                                return;
                            }
                            int maxLevel = primary.group().maxLevelOf(primary.entry());
                            if (maxLevel >= 0 && spellProgress.level() > maxLevel) {
                                spellProgress = new SpellProgress(maxLevel, 0);
                            }
                            long needed = primary.group().xpCurveOf(primary.entry()).xpToReach(spellProgress.level() + 1);
                            Component name = Component.translatable("spell." + spellId.getNamespace() + "." + spellId.getPath() + ".name");
                            List<ResourceLocation> others = LevelingGroups.groupsOf(spellId).stream().filter(id -> !id.equals(group.getKey())).toList();
                            rows.add(new Row(spellId, primary.entry(), spellProgress, name, name.getString(), maxLevel, needed, primary.groupId(), others, false));
                        });
                        rows.sort(Comparator.<Row>comparingInt(row -> -row.progress().level()).thenComparingLong(row -> -row.progress().xp()).thenComparing(Row::sortName));
                        Component name = Component.translatable(LevelingGroup.translationKey(group.getKey()));
                        if (GroupLevel.pooled(group.getValue())) {
                            SpellProgress pool = progress.spells().get(GroupLevel.poolKey(group.getKey()));
                            if (pool != null && pool.discovered()) {
                                int poolMax = GroupLevel.poolMaxLevel(group.getValue());
                                if (poolMax >= 0 && pool.level() > poolMax) {
                                    pool = new SpellProgress(poolMax, 0);
                                }
                                long poolNeeded = GroupLevel.poolCurve(group.getValue()).xpToReach(pool.level() + 1);
                                rows.add(0, new Row(group.getKey(), null, pool, name, name.getString(), poolMax, poolNeeded, group.getKey(), List.of(), true));
                            }
                        }
                        if (rows.isEmpty()) {
                            return;
                        }
                        ItemStack icon = new ItemStack(BuiltInRegistries.ITEM.get(group.getValue().icon()));
                        int groupLevel = group.getValue().groupLevel().isPresent() ? GroupLevel.of(minecraft.player, group.getKey(), group.getValue()) : -1;
                        found.add(new Tab(group.getKey(), group.getValue(), icon, name, rows, groupLevel));
                    });
        }
        return found;
    }

    private void updateSelection() {
        if (selectedGroup == null || tabs.stream().noneMatch(tab -> tab.id().equals(selectedGroup))) {
            selectedGroup = tabs.isEmpty() ? null : tabs.get(0).id();
        }
        if (revealSelected && !tabs.isEmpty()) {
            revealSelected = false;
            int index = 0;
            for (int i = 0; i < tabs.size(); i++) {
                if (tabs.get(i).id().equals(selectedGroup)) {
                    index = i;
                }
            }
            tabOffset = Math.max(0, index - visibleTabs() + 1);
        }
        tabOffset = Mth.clamp(tabOffset, 0, Math.max(0, tabs.size() - visibleTabs()));
        boolean arrows = hasArrows();
        tabLeft.visible = arrows;
        tabRight.visible = arrows;
        tabLeft.active = tabOffset > 0;
        tabRight.active = tabOffset + visibleTabs() < tabs.size();
        scroll = Mth.clamp(scroll, 0, maxScroll());
    }

    private Tab selectedTab() {
        return tabs.stream().filter(tab -> tab.id().equals(selectedGroup)).findFirst().orElse(null);
    }

    private int maxScroll() {
        Tab tab = selectedTab();
        return tab == null ? 0 : Math.max(0, tab.rows().size() - VISIBLE_ROWS);
    }

    private boolean hasArrows() {
        return tabs.size() > TABS_WITHOUT_ARROWS;
    }

    private int visibleTabs() {
        return hasArrows() ? TABS_WITH_ARROWS : TABS_WITHOUT_ARROWS;
    }

    private void shiftTabs(int direction) {
        tabOffset = Mth.clamp(tabOffset + direction, 0, Math.max(0, tabs.size() - visibleTabs()));
    }

    private int tabX(int visibleIndex) {
        return left + (hasArrows() ? ARROW_WIDTH + 4 : 6) + visibleIndex * TAB_SPACING;
    }

    private int tabY() {
        return top - TAB_RISE;
    }

    private int trackX() {
        return left + GuiTextures.TRACK_X;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        drawWindow(graphics);
        Tab selected = selectedTab();
        drawTabs(graphics, selected);
        graphics.drawString(font, title, left + GuiTextures.TRACK_X + GuiTextures.SCROLLER_WIDTH - font.width(title), top + 7, 0xFF404040, false);
        if (selected == null) {
            drawEmpty(graphics);
            return;
        }
        int titleLeft = left + GuiTextures.TRACK_X + GuiTextures.SCROLLER_WIDTH - font.width(title);
        Component groupName = ellipsis(selected.name(), titleLeft - 6 - left - GuiTextures.LIST_X);
        drawShadowed(graphics, groupName, left + GuiTextures.LIST_X, top + 7, 0xFF000000 | selected.group().color());
        if (selected.groupLevel() >= 0 && !GroupLevel.pooled(selected.group())) {
            int levelX = left + GuiTextures.LIST_X + font.width(groupName) + 8;
            int free = titleLeft - 6 - levelX;
            Component levelLabel = Component.translatable("spell_leveling.screen.group_level", selected.groupLevel());
            if (font.width(levelLabel) > free) {
                levelLabel = Component.translatable("spell_leveling.screen.group_level_short", selected.groupLevel());
            }
            if (font.width(levelLabel) <= free) {
                graphics.drawString(font, levelLabel, levelX, top + 7, 0xFF707070, false);
            }
        }
        drawRows(graphics, selected, mouseX, mouseY);
        drawScrollbar(graphics, selected);
        renderTooltips(graphics, selected, mouseX, mouseY);
    }

    private void drawWindow(GuiGraphics graphics) {
        graphics.blit(GuiTextures.BACKGROUND, left, top, 0f, 0f, GuiTextures.WINDOW_WIDTH, GuiTextures.WINDOW_HEIGHT, GuiTextures.ATLAS_SIZE, GuiTextures.ATLAS_SIZE);
    }

    private void drawTabs(GuiGraphics graphics, Tab selected) {
        for (int i = 0; i < visibleTabs() && i + tabOffset < tabs.size(); i++) {
            Tab tab = tabs.get(i + tabOffset);
            boolean active = tab == selected;
            int x = tabX(i);
            int y = tabY();
            ResourceLocation texture = active ? GuiTextures.TAB_SELECTED : GuiTextures.TAB;
            graphics.blit(texture, x, y, 0f, 0f, GuiTextures.TAB_WIDTH, GuiTextures.TAB_HEIGHT, GuiTextures.TAB_WIDTH, GuiTextures.TAB_HEIGHT);
            if (tab.texture() != null) {
                graphics.blit(tab.texture(), x + 6, y + 8, 0f, 0f, 16, 16, 16, 16);
            } else {
                graphics.renderItem(tab.icon(), x + 6, y + 8);
            }
        }
    }

    private void drawShadowed(GuiGraphics graphics, Component text, int x, int y, int shadow) {
        graphics.drawString(font, text, x + 1, y + 1, shadow, false);
        graphics.drawString(font, text, x, y, 0xFF404040, false);
    }

    private void drawEmpty(GuiGraphics graphics) {
        List<FormattedCharSequence> lines = font.split(Component.translatable("spell_leveling.screen.empty"), GuiTextures.WINDOW_WIDTH - 40);
        int y = top + GuiTextures.WINDOW_HEIGHT / 2 - lines.size() * font.lineHeight / 2;
        for (FormattedCharSequence line : lines) {
            graphics.drawString(font, line, left + (GuiTextures.WINDOW_WIDTH - font.width(line)) / 2, y, 0xFFB0B0B0, false);
            y += font.lineHeight;
        }
    }

    private void drawRows(GuiGraphics graphics, Tab tab, int mouseX, int mouseY) {
        int listLeft = left + GuiTextures.LIST_X;
        int listTop = top + GuiTextures.LIST_Y;
        graphics.enableScissor(listLeft, listTop, listLeft + GuiTextures.LIST_WIDTH, listTop + ROWS_HEIGHT);
        for (int i = 0; i < VISIBLE_ROWS && i + scroll < tab.rows().size(); i++) {
            drawRow(graphics, tab, tab.rows().get(i + scroll), listLeft, listTop + i * GuiTextures.ENTRY_HEIGHT);
        }
        graphics.disableScissor();
    }

    private void drawRow(GuiGraphics graphics, Tab tab, Row row, int x, int y) {
        int color = 0xFF000000 | tab.group().color();
        int textX = x + 26;
        if (row.groupRow()) {
            ResourceLocation texture = tab.texture();
            if (texture != null) {
                graphics.blit(texture, x + 5, y + 7, 0f, 0f, 16, 16, 16, 16);
            } else {
                graphics.renderItem(tab.icon(), x + 5, y + 7);
            }
        } else {
            graphics.blit(SpellRender.iconTexture(row.id()), x + 5, y + 7, 0f, 0f, 16, 16, 16, 16);
        }
        tint(graphics, color);
        graphics.blit(GuiTextures.SPELL_FRAME, x, y + 2, 0f, 0f, GuiTextures.FRAME_SIZE, GuiTextures.FRAME_SIZE, GuiTextures.FRAME_SIZE, GuiTextures.FRAME_SIZE);
        graphics.setColor(1f, 1f, 1f, 1f);
        graphics.drawString(font, Language.getInstance().getVisualOrder(font.substrByWidth(row.name(), GuiTextures.LIST_WIDTH - 4 - 26)), textX, y + 3, 0xFFFFFFFF, true);
        drawBar(graphics, row, textX, y + 13, color);
        Component level = levelText(row);
        Component xp = row.atMax()
                ? Component.translatable("spell_leveling.screen.max")
                : Component.translatable("spell_leveling.screen.xp", row.progress().xp(), row.needed());
        if (font.width(level) + font.width(xp) + 4 > GuiTextures.BAR_WIDTH && !row.atMax()) {
            xp = Component.translatable("spell_leveling.screen.xp", compact(row.progress().xp()), compact(row.needed()));
        }
        if (font.width(level) + font.width(xp) + 4 > GuiTextures.BAR_WIDTH) {
            level = Component.translatable("spell_leveling.screen.group_level_short", row.progress().level());
        }
        graphics.drawString(font, level, textX, y + 20, color, true);
        graphics.drawString(font, xp, textX + GuiTextures.BAR_WIDTH - font.width(xp), y + 20, 0xFFB0B0B0, false);
    }

    private void drawBar(GuiGraphics graphics, Row row, int x, int y, int color) {
        double ratio = row.atMax() ? 1 : Mth.clamp(row.progress().xp() / (double) Math.max(1, row.needed()), 0, 1);
        int filled = (int) Math.round(GuiTextures.BAR_WIDTH * ratio);
        graphics.blit(GuiTextures.BAR_EMPTY, x, y, 0f, 0f, GuiTextures.BAR_WIDTH, GuiTextures.BAR_HEIGHT, GuiTextures.BAR_WIDTH, GuiTextures.BAR_HEIGHT);
        if (filled <= 0) {
            return;
        }
        tint(graphics, color);
        graphics.blit(GuiTextures.BAR_FILL, x, y, 0f, 0f, filled, GuiTextures.BAR_HEIGHT, GuiTextures.BAR_WIDTH, GuiTextures.BAR_HEIGHT);
        graphics.setColor(1f, 1f, 1f, 1f);
    }

    private void drawScrollbar(GuiGraphics graphics, Tab tab) {
        if (maxScroll() <= 0) {
            return;
        }
        int x = trackX();
        int y = top + GuiTextures.LIST_Y;
        graphics.blit(GuiTextures.BACKGROUND, x + GuiTextures.TRACK_LINE_X, top + GuiTextures.TRACK_LINE_V, GuiTextures.TRACK_LINE_U, GuiTextures.TRACK_LINE_V, GuiTextures.TRACK_LINE_WIDTH, GuiTextures.TRACK_LINE_HEIGHT, GuiTextures.ATLAS_SIZE, GuiTextures.ATLAS_SIZE);
        int thumbY = y + Math.round((GuiTextures.LIST_HEIGHT - GuiTextures.SCROLLER_HEIGHT) * (scroll / (float) maxScroll()));
        tint(graphics, 0xFF000000 | tab.group().color());
        graphics.blit(GuiTextures.SCROLLER, x, thumbY, 0f, 0f, GuiTextures.SCROLLER_WIDTH, GuiTextures.SCROLLER_HEIGHT, GuiTextures.SCROLLER_WIDTH, GuiTextures.SCROLLER_HEIGHT);
        graphics.setColor(1f, 1f, 1f, 1f);
    }

    private static void tint(GuiGraphics graphics, int color) {
        graphics.setColor(((color >> 16) & 0xFF) / 255f, ((color >> 8) & 0xFF) / 255f, (color & 0xFF) / 255f, 1f);
    }

    private void renderTooltips(GuiGraphics graphics, Tab selected, int mouseX, int mouseY) {
        for (int i = 0; i < visibleTabs() && i + tabOffset < tabs.size(); i++) {
            if (isOver(mouseX, mouseY, tabX(i), tabY(), GuiTextures.TAB_WIDTH, GuiTextures.TAB_VISIBLE_HEIGHT)) {
                Tab tab = tabs.get(i + tabOffset);
                graphics.renderComponentTooltip(font, List.of(
                        tab.name().copy().withStyle(style -> style.withColor(tab.group().color())),
                        Component.translatable("spell_leveling.screen.group_spells", tab.rows().stream().filter(row -> !row.groupRow()).count()).withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
                return;
            }
        }
        Row hovered = rowAt(selected, mouseX, mouseY);
        if (hovered != null) {
            graphics.renderComponentTooltip(font, rowTooltip(selected, hovered), mouseX, mouseY);
        }
    }

    private Component ellipsis(Component text, int maxWidth) {
        if (font.width(text) <= maxWidth) {
            return text;
        }
        return Component.literal(font.plainSubstrByWidth(text.getString(), maxWidth - font.width("…")).stripTrailing() + "…");
    }

    private static String compact(long value) {
        String[] units = {"", "k", "M", "B", "T", "Q"};
        double scaled = value;
        int unit = 0;
        while (scaled >= 1000 && unit < units.length - 1) {
            scaled /= 1000;
            unit++;
        }
        return unit == 0 ? String.valueOf(value) : String.format(Locale.ROOT, scaled < 100 ? "%.1f%s" : "%.0f%s", scaled, units[unit]);
    }

    private static Component levelText(Row row) {
        if (row.groupRow()) {
            return row.maxLevel() >= 0
                    ? Component.translatable("spell_leveling.screen.group_row_level", row.progress().level(), row.maxLevel())
                    : Component.translatable("spell_leveling.screen.group_row_level_unbounded", row.progress().level());
        }
        return row.maxLevel() >= 0
                ? Component.translatable("spell_leveling.screen.level", row.progress().level(), row.maxLevel())
                : Component.translatable("spell_leveling.screen.level_unbounded", row.progress().level());
    }

    private List<Component> groupTooltip(Tab tab, Row row) {
        List<Component> lines = new ArrayList<>();
        LevelingGroup.GroupLevelSettings settings = tab.group().groupLevel().orElseThrow();
        lines.add(row.name().copy().withStyle(style -> style.withColor(tab.group().color())));
        lines.add(levelText(row).copy().withStyle(ChatFormatting.WHITE));
        lines.add(row.atMax()
                ? Component.translatable("spell_leveling.screen.max_reached").withStyle(ChatFormatting.GRAY)
                : Component.translatable("spell_leveling.screen.xp_detail", row.progress().xp(), row.needed(), row.progress().level() + 1).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("spell_leveling.screen.group_xp_source", Math.round(settings.xpShare() * 100)).withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC));
        List<Component> modifiers = new ArrayList<>(ModifierDisplay.lines(settings.modifiers(), row.progress().level(), row.maxLevel()));
        modifiers.addAll(ModifierDisplay.attributeLines(settings.attributes(), row.progress().level(), row.maxLevel()));
        if (!modifiers.isEmpty()) {
            lines.add(Component.empty());
            lines.add(Component.translatable("spell_leveling.screen.group_modifiers").withStyle(ChatFormatting.GOLD));
            lines.addAll(modifiers);
        }
        if (!settings.rewards().isEmpty()) {
            lines.add(Component.empty());
            lines.add(Component.translatable("spell_leveling.screen.rewards").withStyle(ChatFormatting.GOLD));
            settings.rewards().stream()
                    .sorted(Comparator.comparingInt(LevelingGroup.LevelReward::level))
                    .forEach(reward -> reward.spells().forEach(spell -> lines.add(Component.translatable("spell_leveling.screen.reward", reward.level(),
                                    Component.translatable("spell." + spell.getNamespace() + "." + spell.getPath() + ".name"))
                            .withStyle(row.progress().level() >= reward.level() ? ChatFormatting.GREEN : ChatFormatting.GRAY))));
        }
        if (minecraft != null && minecraft.level != null) {
            Registry<Spell> registry = SpellRegistry.from(minecraft.level);
            List<ResourceLocation> passives = settings.passiveSpells().stream().filter(registry::containsKey).toList();
            if (!passives.isEmpty()) {
                lines.add(Component.empty());
                lines.add(Component.translatable("spell_leveling.screen.group_passives").withStyle(ChatFormatting.GOLD));
                passives.forEach(spell -> lines.add(Component.literal(" ").append(Component.translatable("spell." + spell.getNamespace() + "." + spell.getPath() + ".name")).withStyle(ChatFormatting.GRAY)));
            }
        }
        return lines;
    }

    private List<Component> rowTooltip(Tab tab, Row row) {
        if (row.groupRow()) {
            return groupTooltip(tab, row);
        }
        List<Component> lines = new ArrayList<>();
        lines.add(row.name().copy().withStyle(ChatFormatting.WHITE));
        lines.add(row.maxLevel() >= 0
                ? Component.translatable("spell_leveling.screen.level", row.progress().level(), row.maxLevel()).withStyle(style -> style.withColor(tab.group().color()))
                : Component.translatable("spell_leveling.screen.level_unbounded", row.progress().level()).withStyle(style -> style.withColor(tab.group().color())));
        lines.add(row.atMax()
                ? Component.translatable("spell_leveling.screen.max_reached").withStyle(ChatFormatting.GRAY)
                : Component.translatable("spell_leveling.screen.xp_detail", row.progress().xp(), row.needed(), row.progress().level() + 1).withStyle(ChatFormatting.GRAY));
        if (!row.others().isEmpty() || !row.primary().equals(tab.id())) {
            lines.add(hint(tab, row));
        }
        List<Component> modifiers = ModifierDisplay.lines(row.entry(), row.progress().level(), row.maxLevel());
        if (!modifiers.isEmpty()) {
            lines.add(Component.empty());
            lines.add(Component.translatable("spell_leveling.screen.modifiers").withStyle(ChatFormatting.GOLD));
            lines.addAll(modifiers);
        }
        LevelingGroup primaryGroup = LevelingGroups.all().get(row.primary());
        if (primaryGroup != null && primaryGroup.groupLevel().isPresent()) {
            LevelingGroup.GroupLevelSettings groupSettings = primaryGroup.groupLevel().get();
            int groupLevel = GroupLevel.of(minecraft.player, row.primary(), primaryGroup);
            List<Component> groupModifiers = new ArrayList<>(ModifierDisplay.lines(groupSettings.modifiers(), groupLevel, -1));
            groupModifiers.addAll(ModifierDisplay.attributeLines(groupSettings.attributes(), groupLevel, -1));
            if (!groupModifiers.isEmpty()) {
                lines.add(Component.empty());
                lines.add(Component.translatable("spell_leveling.screen.group_modifiers").withStyle(ChatFormatting.GOLD));
                lines.addAll(groupModifiers);
            }
        }
        if (!row.entry().levelRewards().isEmpty()) {
            lines.add(Component.empty());
            lines.add(Component.translatable("spell_leveling.screen.rewards").withStyle(ChatFormatting.GOLD));
            row.entry().levelRewards().stream()
                    .sorted(Comparator.comparingInt(LevelingGroup.LevelReward::level))
                    .forEach(reward -> reward.spells().forEach(spell -> lines.add(Component.translatable("spell_leveling.screen.reward", reward.level(),
                                    Component.translatable("spell." + spell.getNamespace() + "." + spell.getPath() + ".name"))
                            .withStyle(row.progress().level() >= reward.level() ? ChatFormatting.GREEN : ChatFormatting.GRAY))));
        }
        return lines;
    }

    private static Component hint(Tab tab, Row row) {
        if (!row.primary().equals(tab.id())) {
            return Component.translatable("spell_leveling.screen.values_from", Component.translatable(LevelingGroup.translationKey(row.primary())))
                    .withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC);
        }
        Component names = Component.empty();
        for (int i = 0; i < row.others().size(); i++) {
            names = ((net.minecraft.network.chat.MutableComponent) names).append(i == 0 ? Component.empty() : Component.literal(", "))
                    .append(Component.translatable(LevelingGroup.translationKey(row.others().get(i))));
        }
        return Component.translatable("spell_leveling.screen.shared_with", names).withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC);
    }

    private Row rowAt(Tab tab, int mouseX, int mouseY) {
        int listLeft = left + GuiTextures.LIST_X;
        int listTop = top + GuiTextures.LIST_Y;
        if (!isOver(mouseX, mouseY, listLeft, listTop, GuiTextures.LIST_WIDTH, ROWS_HEIGHT)) {
            return null;
        }
        int index = scroll + (mouseY - listTop) / GuiTextures.ENTRY_HEIGHT;
        return index < tab.rows().size() ? tab.rows().get(index) : null;
    }

    private static boolean isOver(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int i = 0; i < visibleTabs() && i + tabOffset < tabs.size(); i++) {
                if (isOver((int) mouseX, (int) mouseY, tabX(i), tabY(), GuiTextures.TAB_WIDTH, GuiTextures.TAB_VISIBLE_HEIGHT)) {
                    selectedGroup = tabs.get(i + tabOffset).id();
                    ClientSettings.get().gui.last_tab = selectedGroup.toString();
                    tabChanged = true;
                    scroll = 0;
                    return true;
                }
            }
            if (maxScroll() > 0 && isOver((int) mouseX, (int) mouseY, trackX(), top + GuiTextures.LIST_Y, GuiTextures.SCROLLER_WIDTH, GuiTextures.LIST_HEIGHT)) {
                draggingScroller = true;
                scrollTo(mouseY);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingScroller) {
            scrollTo(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingScroller = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void scrollTo(double mouseY) {
        double ratio = (mouseY - (top + GuiTextures.LIST_Y) - GuiTextures.SCROLLER_HEIGHT / 2.0) / (GuiTextures.LIST_HEIGHT - GuiTextures.SCROLLER_HEIGHT);
        scroll = Mth.clamp((int) Math.round(ratio * maxScroll()), 0, maxScroll());
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int direction = scrollY > 0 ? -1 : 1;
        if (mouseY < top) {
            shiftTabs(direction);
        } else {
            scroll = Mth.clamp(scroll + direction, 0, maxScroll());
        }
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (LevelingKeys.OPEN.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
