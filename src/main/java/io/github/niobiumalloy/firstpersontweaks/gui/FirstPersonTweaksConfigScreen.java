package io.github.niobiumalloy.firstpersontweaks.gui;

import io.github.niobiumalloy.firstpersontweaks.config.Config;
import io.github.niobiumalloy.firstpersontweaks.config.ConfigManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import com.mojang.blaze3d.platform.InputConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;

public class FirstPersonTweaksConfigScreen extends Screen {

    // Palette (explicit 0xAARRGGBB required in 26.x)
    private static final int COL_SCRIM          = 0x7806080E;
    private static final int COL_PANEL_BG       = 0xEE0F131C;
    private static final int COL_SIDEBAR_BG     = 0xF40B0E15;
    private static final int COL_HEADER_BG      = 0xF4121722;
    private static final int COL_BORDER         = 0xFF283246;
    private static final int COL_DIVIDER        = 0xFF1E2636;
    private static final int COL_CARD_BG        = 0xCC161C29;
    private static final int COL_CARD_HOVER     = 0xDD1B2333;
    private static final int COL_CARD_BORDER    = 0xFF242E42;
    private static final int COL_CARD_BORDER_HI = 0xFF344563;
    private static final int COL_ACCENT_A       = 0xFF38BDF8; // Cyan
    private static final int COL_ACCENT_B       = 0xFF818CF8; // Indigo
    private static final int COL_TEXT_PRIMARY   = 0xFFF1F5F9;
    private static final int COL_TEXT_SECONDARY = 0xFF8B97AD;
    private static final int COL_TEXT_MUTED     = 0xFF5D6980;
    private static final int COL_TOGGLE_OFF     = 0xFF283244;
    private static final int COL_STATUS_ON      = 0xFF34D399;
    private static final int COL_STATUS_OFF     = 0xFF475569;
    private static final int COL_DANGER         = 0xFFEF4444;
    private static final int COL_BTN_BG         = 0xFF1B2333;
    private static final int COL_BTN_HOVER      = 0xFF253047;
    private static final int COL_INPUT_BG       = 0xFF0C1018;

    private static final int HEADER_H  = 38;
    private static final int SIDEBAR_W = 122;
    private static final int CARD_GAP  = 8;
    private static final int PAD       = 12;

    private enum Tab {
        ALL("All Tweaks", "Overview"),
        CAMERA("Camera", "Custom FOV"),
        HANDS("Hands", "Swing & Offset"),
        FAST_USE("Fast Use", "Delay & Blacklist");

        final String label;
        final String subtitle;

        Tab(String label, String subtitle) {
            this.label = label;
            this.subtitle = subtitle;
        }
    }

    private final Screen parent;
    private Tab currentTab = Tab.ALL;
    private final List<Card> cards = new ArrayList<>();

    // Panel geometry
    private int panelX, panelY, panelW, panelH;
    private int contentX, contentY, contentW, contentH;

    // Scrolling & drag state
    private double scrollOffset = 0;
    private double targetScroll = 0;
    private double maxScroll = 0;
    private SliderCard draggingSlider = null;
    private boolean draggingScrollbar = false;
    private double scrollbarDragStartY = 0;
    private double scrollbarDragStartScroll = 0;

    // Animation timing
    private long lastFrameNanos = System.nanoTime();
    private float openAnim = 0f;

    // Blacklist input box + brief feedback toast
    private EditBox blacklistInput;
    private String savedInputText = "";
    private int inputBoxX, inputBoxY, inputBoxW, inputBoxH;
    private String statusMessage = "";
    private int statusColor = COL_STATUS_ON;
    private long statusExpiresAtMs = 0;

    public FirstPersonTweaksConfigScreen(Screen parent) {
        super(Component.literal("FirstPersonTweaks"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.panelW = Math.clamp(this.width - 32, 340, 560);
        this.panelH = Math.clamp(this.height - 32, 230, 350);
        this.panelX = (this.width - this.panelW) / 2;
        this.panelY = (this.height - this.panelH) / 2;

        this.contentX = panelX + SIDEBAR_W + PAD;
        this.contentY = panelY + HEADER_H + PAD;
        this.contentW = panelW - SIDEBAR_W - PAD * 2 - 8;
        this.contentH = panelH - HEADER_H - PAD * 2;

        if (blacklistInput != null) {
            savedInputText = blacklistInput.getValue();
        }
        blacklistInput = new EditBox(this.font, 0, 0, 140, 14, Component.literal("Blacklist item"));
        blacklistInput.setMaxLength(128);
        blacklistInput.setBordered(false);
        blacklistInput.setTextColor(COL_TEXT_PRIMARY);
        blacklistInput.setValue(savedInputText);
        blacklistInput.visible = false;
        blacklistInput.active = false;
        this.addWidget(blacklistInput);

        rebuildCards();
    }

    private void rebuildCards() {
        cards.clear();
        Config cfg = Config.INSTANCE;

        if (currentTab == Tab.ALL || currentTab == Tab.CAMERA) {
            if (currentTab == Tab.ALL) cards.add(new SectionHeaderCard("CAMERA"));
            cards.add(new ToggleCard(
                    "Custom FOV",
                    "Override vanilla FOV limits with a wider range",
                    () -> cfg.customFovEnabled,
                    v -> cfg.customFovEnabled = v,
                    () -> true
            ));
            cards.add(new SliderCard(
                    "FOV Value",
                    "Target base field of view before dynamic scaling",
                    30, 180, 1, 130,
                    () -> cfg.customFov,
                    v -> cfg.customFov = (int) Math.round(v),
                    v -> String.format(Locale.ROOT, "%d°", Math.round(v)),
                    () -> cfg.customFovEnabled
            ));
        }

        if (currentTab == Tab.ALL || currentTab == Tab.HANDS) {
            if (currentTab == Tab.ALL) cards.add(new SectionHeaderCard("HANDS & VIEWMODEL"));
            cards.add(new ToggleCard(
                    "Custom Swing Speed",
                    "Scale first-person hand swing animation speed",
                    () -> cfg.customSwingSpeedEnabled,
                    v -> cfg.customSwingSpeedEnabled = v,
                    () -> true
            ));
            cards.add(new SliderCard(
                    "Swing Speed Multiplier",
                    "Higher values make your hand swing faster",
                    0.1, 5.0, 0.05, 2.0,
                    () -> cfg.swingSpeedMultiplier,
                    v -> cfg.swingSpeedMultiplier = (float) v,
                    v -> String.format(Locale.ROOT, "%.2fx", v),
                    () -> cfg.customSwingSpeedEnabled
            ));
            cards.add(new ToggleCard(
                    "Custom Hand Offset",
                    "Reposition held items along X, Y, and Z axes",
                    () -> cfg.customHandOffsetEnabled,
                    v -> cfg.customHandOffsetEnabled = v,
                    () -> true
            ));
            cards.add(new SliderCard(
                    "Hand Offset X",
                    "Horizontal offset (mirrored for offhand)",
                    -1.0, 1.0, 0.02, 0.0,
                    () -> cfg.handOffsetX,
                    v -> cfg.handOffsetX = (float) v,
                    FirstPersonTweaksConfigScreen::formatSignedFloat,
                    () -> cfg.customHandOffsetEnabled
            ));
            cards.add(new SliderCard(
                    "Hand Offset Y",
                    "Vertical offset (positive moves hand up)",
                    -1.0, 1.0, 0.02, 0.0,
                    () -> cfg.handOffsetY,
                    v -> cfg.handOffsetY = (float) v,
                    FirstPersonTweaksConfigScreen::formatSignedFloat,
                    () -> cfg.customHandOffsetEnabled
            ));
            cards.add(new SliderCard(
                    "Hand Offset Z",
                    "Depth offset (negative moves hand forward)",
                    -1.0, 1.0, 0.02, 0.0,
                    () -> cfg.handOffsetZ,
                    v -> cfg.handOffsetZ = (float) v,
                    FirstPersonTweaksConfigScreen::formatSignedFloat,
                    () -> cfg.customHandOffsetEnabled
            ));
            cards.add(new ToggleCard(
                    "Hide Empty Hand",
                    "Completely hide your arm when holding nothing",
                    () -> cfg.hideEmptyHandEnabled,
                    v -> cfg.hideEmptyHandEnabled = v,
                    () -> true
            ));
        }

        if (currentTab == Tab.ALL || currentTab == Tab.FAST_USE) {
            if (currentTab == Tab.ALL) cards.add(new SectionHeaderCard("FAST USE"));
            cards.add(new ToggleCard(
                    "Fast Use",
                    "Reduce right-click repeat delay while holding use",
                    () -> cfg.fastUseEnabled,
                    v -> cfg.fastUseEnabled = v,
                    () -> true
            ));
            cards.add(new SliderCard(
                    "Fast Use Delay",
                    "Ticks between repeated right-clicks (vanilla is 4)",
                    0, 4, 1, 2,
                    () -> cfg.fastUseDelay,
                    v -> cfg.fastUseDelay = (int) Math.round(v),
                    v -> {
                        int t = (int) Math.round(v);
                        return t == 1 ? "1 tick" : t + " ticks";
                    },
                    () -> cfg.fastUseEnabled
            ));
            cards.add(new BlacklistCard());
        }

        scrollOffset = 0;
        targetScroll = 0;
        if (blacklistInput != null) {
            blacklistInput.setFocused(false);
        }
    }

    private static String formatSignedFloat(double value) {
        double clean = Math.abs(value) < 0.005 ? 0.0 : value;
        return String.format(Locale.ROOT, "%+.2f", clean);
    }

    @Override
    public boolean isPauseScreen() {
        return false; // Allows live preview of FOV / hand offset while in-game
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        graphics.fill(0, 0, this.width, this.height, COL_SCRIM);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        long now = System.nanoTime();
        float dt = Math.clamp((now - lastFrameNanos) / 1_000_000_000f, 0.001f, 0.05f);
        lastFrameNanos = now;

        // Smooth opening slide + scroll easing
        openAnim = Math.min(1f, openAnim + dt * 7.5f);
        float easedOpen = 1f - (1f - openAnim) * (1f - openAnim) * (1f - openAnim);
        int yShift = Math.round((1f - easedOpen) * 12f);

        updateMaxScroll();
        targetScroll = Math.clamp(targetScroll, 0, maxScroll);
        scrollOffset += (targetScroll - scrollOffset) * Math.min(1.0, dt * 16.0);
        if (Math.abs(targetScroll - scrollOffset) < 0.2) scrollOffset = targetScroll;

        extractBackground(graphics, mouseX, mouseY, a);

        int px = panelX;
        int py = panelY + yShift;

        // Soft outer drop shadow
        graphics.fill(px - 6, py - 4, px + panelW + 6, py + panelH + 8, 0x16000000);
        graphics.fill(px - 3, py - 2, px + panelW + 3, py + panelH + 4, 0x26000000);

        // Main panel body + sidebar + header
        graphics.fill(px, py, px + panelW, py + panelH, COL_PANEL_BG);
        graphics.fill(px, py + HEADER_H, px + SIDEBAR_W, py + panelH, COL_SIDEBAR_BG);
        graphics.fill(px, py, px + panelW, py + HEADER_H, COL_HEADER_BG);

        // Top gradient accent bar (horizontal cyan -> indigo approximation)
        drawHorizontalGradient(graphics, px, py, panelW, 2, COL_ACCENT_A, COL_ACCENT_B);

        // Dividers & crisp outer border
        graphics.fill(px, py + HEADER_H, px + panelW, py + HEADER_H + 1, COL_DIVIDER);
        graphics.fill(px + SIDEBAR_W, py + HEADER_H, px + SIDEBAR_W + 1, py + panelH, COL_DIVIDER);
        graphics.outline(px, py, panelW, panelH, COL_BORDER);

        // Header title + badge + buttons
        renderHeader(graphics, px, py, mouseX, mouseY);

        // Sidebar categories
        renderSidebar(graphics, px, py, mouseX, mouseY);

        // Hide EditBox by default; BlacklistCard will enable it if visible inside viewport
        if (blacklistInput != null) {
            blacklistInput.visible = false;
            blacklistInput.active = false;
        }

        // Scrollable card area
        int cy = contentY + yShift;
        graphics.enableScissor(contentX - 2, cy - 2, contentX + contentW + 2, cy + contentH + 2);
        int drawY = cy - (int) Math.round(scrollOffset);
        for (Card card : cards) {
            int h = card.getHeight();
            if (drawY + h >= cy - 10 && drawY <= cy + contentH + 10) {
                card.render(graphics, contentX, drawY, contentW, mouseX, mouseY, dt, a, cy, cy + contentH);
            }
            drawY += h + CARD_GAP;
        }
        graphics.disableScissor();

        // Scrollbar
        renderScrollbar(graphics, cy, mouseX, mouseY);
    }

    private void renderHeader(GuiGraphicsExtractor g, int px, int py, int mx, int my) {
        String title = "FirstPersonTweaks";
        g.text(this.font, title, px + 14, py + 14, COL_TEXT_PRIMARY);

        int badgeX = px + 14 + this.font.width(title) + 8;
        int badgeY = py + 12;
        String badge = "CONFIG";
        int badgeW = this.font.width(badge) + 10;
        g.fill(badgeX, badgeY, badgeX + badgeW, badgeY + 13, 0x3338BDF8);
        g.outline(badgeX, badgeY, badgeW, 13, 0x7738BDF8);
        g.text(this.font, badge, badgeX + 5, badgeY + 3, COL_ACCENT_A, false);

        // Done button
        int doneW = 54, doneH = 20;
        int doneX = px + panelW - doneW - 10;
        int doneY = py + 9;
        boolean doneHover = isInside(mx, my, doneX, doneY, doneW, doneH);
        g.fill(doneX, doneY, doneX + doneW, doneY + doneH, doneHover ? 0xFF38BDF8 : 0xFF1F6F96);
        g.outline(doneX, doneY, doneW, doneH, COL_ACCENT_A);
        g.centeredText(this.font, "Done", doneX + doneW / 2, doneY + 6, 0xFFFFFFFF);

        // Reset button
        int resetW = 68, resetH = 20;
        int resetX = doneX - resetW - 6;
        int resetY = py + 9;
        boolean resetHover = isInside(mx, my, resetX, resetY, resetW, resetH);
        g.fill(resetX, resetY, resetX + resetW, resetY + resetH, resetHover ? COL_BTN_HOVER : COL_BTN_BG);
        g.outline(resetX, resetY, resetW, resetH, resetHover ? COL_CARD_BORDER_HI : COL_BORDER);
        g.centeredText(this.font, "Reset Tab", resetX + resetW / 2, resetY + 6,
                resetHover ? COL_TEXT_PRIMARY : COL_TEXT_SECONDARY);
    }

    private void renderSidebar(GuiGraphicsExtractor g, int px, int py, int mx, int my) {
        int tabX = px + 8;
        int tabW = SIDEBAR_W - 16;
        int tabH = 30;
        int startY = py + HEADER_H + 10;

        for (int i = 0; i < Tab.values().length; i++) {
            Tab tab = Tab.values()[i];
            int ty = startY + i * (tabH + 4);
            boolean selected = (tab == currentTab);
            boolean hovered = isInside(mx, my, tabX, ty, tabW, tabH);

            if (selected) {
                g.fill(tabX, ty, tabX + tabW, ty + tabH, 0x2638BDF8);
                g.fill(tabX, ty + 4, tabX + 3, ty + tabH - 4, COL_ACCENT_A);
                g.outline(tabX, ty, tabW, tabH, 0x4438BDF8);
            } else if (hovered) {
                g.fill(tabX, ty, tabX + tabW, ty + tabH, 0x18FFFFFF);
            }

            int labelColor = selected ? COL_TEXT_PRIMARY : (hovered ? 0xFFD0D8E8 : COL_TEXT_SECONDARY);
            g.text(this.font, tab.label, tabX + 10, ty + 6, labelColor);
            g.text(this.font, tab.subtitle, tabX + 10, ty + 17, COL_TEXT_MUTED, false);

            // Live feature status dot for feature tabs
            if (tab != Tab.ALL) {
                boolean active = isTabFeatureActive(tab);
                int dotX = tabX + tabW - 10;
                int dotY = ty + 8;
                g.fill(dotX, dotY, dotX + 4, dotY + 4, active ? COL_STATUS_ON : COL_STATUS_OFF);
            }
        }

        // Sidebar footer hint
        g.text(this.font, "Live preview on", px + 12, py + panelH - 24, COL_TEXT_MUTED, false);
        g.text(this.font, "Auto-saves JSON", px + 12, py + panelH - 14, COL_TEXT_MUTED, false);
    }

    private boolean isTabFeatureActive(Tab tab) {
        Config cfg = Config.INSTANCE;
        return switch (tab) {
            case CAMERA -> cfg.customFovEnabled;
            case HANDS -> cfg.customSwingSpeedEnabled || cfg.customHandOffsetEnabled || cfg.hideEmptyHandEnabled;
            case FAST_USE -> cfg.fastUseEnabled;
            case ALL -> true;
        };
    }

    private void renderScrollbar(GuiGraphicsExtractor g, int cy, int mx, int my) {
        if (maxScroll <= 0) return;

        int barX = contentX + contentW + 4;
        int barW = 4;
        g.fill(barX, cy, barX + barW, cy + contentH, 0x441E2636);

        double totalH = maxScroll + contentH;
        int thumbH = Math.max(24, (int) Math.round((contentH / totalH) * contentH));
        int trackRange = contentH - thumbH;
        int thumbY = cy + (int) Math.round((scrollOffset / maxScroll) * trackRange);

        boolean hover = draggingScrollbar || isInside(mx, my, barX - 2, thumbY, barW + 4, thumbH);
        g.fill(barX, thumbY, barX + barW, thumbY + thumbH, hover ? COL_ACCENT_A : 0xFF3A4760);
    }

    private void updateMaxScroll() {
        int total = 0;
        for (int i = 0; i < cards.size(); i++) {
            total += cards.get(i).getHeight();
            if (i < cards.size() - 1) total += CARD_GAP;
        }
        maxScroll = Math.max(0, total - contentH);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);

        double mx = event.x();
        double my = event.y();

        // Check blacklist EditBox container first
        if (blacklistInput != null && blacklistInput.active
                && isInside(mx, my, inputBoxX, inputBoxY, inputBoxW, inputBoxH)) {
            blacklistInput.setFocused(true);
            this.setFocused(blacklistInput);
            super.mouseClicked(event, doubleClick);
            return true;
        }

        // Unfocus EditBox on any other click
        if (blacklistInput != null) {
            blacklistInput.setFocused(false);
        }
        this.setFocused(null);

        // Header: Done button
        int doneW = 54, doneH = 20;
        int doneX = panelX + panelW - doneW - 10;
        int doneY = panelY + 9;
        if (isInside(mx, my, doneX, doneY, doneW, doneH)) {
            playClick(1.0f);
            onClose();
            return true;
        }

        // Header: Reset Tab button
        int resetW = 68, resetH = 20;
        int resetX = doneX - resetW - 6;
        int resetY = panelY + 9;
        if (isInside(mx, my, resetX, resetY, resetW, resetH)) {
            playClick(0.9f);
            resetCurrentTab();
            return true;
        }

        // Sidebar tabs
        int tabX = panelX + 8;
        int tabW = SIDEBAR_W - 16;
        int tabH = 30;
        int startY = panelY + HEADER_H + 10;
        for (int i = 0; i < Tab.values().length; i++) {
            int ty = startY + i * (tabH + 4);
            if (isInside(mx, my, tabX, ty, tabW, tabH)) {
                Tab clicked = Tab.values()[i];
                if (clicked != currentTab) {
                    currentTab = clicked;
                    rebuildCards();
                    playClick(1.08f);
                }
                return true;
            }
        }

        // Scrollbar thumb drag
        if (maxScroll > 0) {
            int barX = contentX + contentW + 2;
            if (isInside(mx, my, barX, contentY, 8, contentH)) {
                draggingScrollbar = true;
                scrollbarDragStartY = my;
                scrollbarDragStartScroll = targetScroll;
                return true;
            }
        }

        // Content cards (clipped to viewport)
        if (isInside(mx, my, contentX, contentY, contentW, contentH)) {
            int drawY = contentY - (int) Math.round(scrollOffset);
            for (Card card : cards) {
                int h = card.getHeight();
                if (my >= drawY && my <= drawY + h) {
                    if (card.mouseClicked(mx, my, contentX, drawY, contentW)) {
                        return true;
                    }
                }
                drawY += h + CARD_GAP;
            }
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (draggingSlider != null) {
            draggingSlider.updateFromMouse(event.x());
            return true;
        }
        if (draggingScrollbar && maxScroll > 0) {
            double totalH = maxScroll + contentH;
            int thumbH = Math.max(24, (int) Math.round((contentH / totalH) * contentH));
            int trackRange = Math.max(1, contentH - thumbH);
            double delta = (event.y() - scrollbarDragStartY) / trackRange;
            targetScroll = Math.clamp(scrollbarDragStartScroll + delta * maxScroll, 0, maxScroll);
            scrollOffset = targetScroll;
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (draggingSlider != null) {
            draggingSlider = null;
            ConfigManager.save();
            return true;
        }
        if (draggingScrollbar) {
            draggingScrollbar = false;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (isInside(mouseX, mouseY, panelX + SIDEBAR_W, panelY + HEADER_H, panelW - SIDEBAR_W, panelH - HEADER_H)) {
            targetScroll = Math.clamp(targetScroll - scrollY * 26.0, 0, maxScroll);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (blacklistInput != null && blacklistInput.active && blacklistInput.isFocused()) {
            if (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER) {
                addBlacklistFromInput();
                return true;
            }
            if (event.isEscape()) {
                blacklistInput.setFocused(false);
                this.setFocused(null);
                return true;
            }
            return super.keyPressed(event);
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        ConfigManager.save();
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }

    private void resetCurrentTab() {
        Config cfg = Config.INSTANCE;
        if (currentTab == Tab.ALL || currentTab == Tab.CAMERA) {
            cfg.customFovEnabled = true;
            cfg.customFov = 130;
        }
        if (currentTab == Tab.ALL || currentTab == Tab.HANDS) {
            cfg.customSwingSpeedEnabled = true;
            cfg.swingSpeedMultiplier = 2.0f;
            cfg.customHandOffsetEnabled = false;
            cfg.handOffsetX = 0.0f;
            cfg.handOffsetY = 0.0f;
            cfg.handOffsetZ = 0.0f;
            cfg.hideEmptyHandEnabled = false;
        }
        if (currentTab == Tab.ALL || currentTab == Tab.FAST_USE) {
            cfg.fastUseEnabled = false;
            cfg.fastUseDelay = 2;
        }
        ConfigManager.save();
    }

    private void addBlacklistFromInput() {
        if (blacklistInput == null) return;
        String entry = blacklistInput.getValue().trim();
        if (entry.isEmpty()) {
            setStatus("Enter an item ID or display name first", COL_DANGER);
            return;
        }
        boolean exists = Config.INSTANCE.fastUseBlacklist.stream().anyMatch(s -> s.equalsIgnoreCase(entry));
        if (exists) {
            setStatus("Already in blacklist: " + entry, COL_TEXT_SECONDARY);
        } else {
            Config.INSTANCE.fastUseBlacklist.add(entry);
            ConfigManager.save();
            setStatus("Added: " + entry, COL_STATUS_ON);
            playClick(1.15f);
        }
        blacklistInput.setValue("");
    }

    private void addHeldItemToBlacklist() {
        if (this.minecraft == null || this.minecraft.player == null) {
            setStatus("Join a world to add your held item", COL_DANGER);
            return;
        }
        ItemStack held = this.minecraft.player.getMainHandItem();
        if (held.isEmpty()) {
            setStatus("You are not holding an item", COL_DANGER);
            return;
        }
        String itemId = BuiltInRegistries.ITEM.getKey(held.getItem()).toString();
        boolean exists = Config.INSTANCE.fastUseBlacklist.stream().anyMatch(s -> s.equalsIgnoreCase(itemId));
        if (exists) {
            setStatus("Already blacklisted: " + itemId, COL_TEXT_SECONDARY);
        } else {
            Config.INSTANCE.fastUseBlacklist.add(itemId);
            ConfigManager.save();
            setStatus("Added held item: " + itemId, COL_STATUS_ON);
            playClick(1.15f);
        }
    }

    private void setStatus(String message, int color) {
        this.statusMessage = message;
        this.statusColor = color;
        this.statusExpiresAtMs = System.currentTimeMillis() + 2600L;
    }

    private void playClick(float pitch) {
        if (this.minecraft != null) {
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, pitch));
        }
    }

    private static boolean isInside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static int lerpColor(int c1, int c2, float t) {
        t = Math.clamp(t, 0f, 1f);
        int a = Math.round(((c1 >>> 24) & 0xFF) + (((c2 >>> 24) & 0xFF) - ((c1 >>> 24) & 0xFF)) * t);
        int r = Math.round(((c1 >>> 16) & 0xFF) + (((c2 >>> 16) & 0xFF) - ((c1 >>> 16) & 0xFF)) * t);
        int g = Math.round(((c1 >>> 8) & 0xFF) + (((c2 >>> 8) & 0xFF) - ((c1 >>> 8) & 0xFF)) * t);
        int b = Math.round((c1 & 0xFF) + ((c2 & 0xFF) - (c1 & 0xFF)) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static void drawHorizontalGradient(GuiGraphicsExtractor g, int x, int y, int w, int h, int leftCol, int rightCol) {
        int steps = Math.max(1, Math.min(w, 48));
        for (int i = 0; i < steps; i++) {
            int x0 = x + (i * w) / steps;
            int x1 = x + ((i + 1) * w) / steps;
            float t = steps == 1 ? 0f : (float) i / (steps - 1);
            g.fill(x0, y, x1, y + h, lerpColor(leftCol, rightCol, t));
        }
    }

    // -------------------------------------------------------------------------
    // Setting Cards
    // -------------------------------------------------------------------------

    private interface Card {
        int getHeight();
        void render(GuiGraphicsExtractor g, int x, int y, int w, int mx, int my, float dt, float partialTick, int clipTop, int clipBottom);
        default boolean mouseClicked(double mx, double my, int x, int y, int w) { return false; }
    }

    private class SectionHeaderCard implements Card {
        private final String title;

        SectionHeaderCard(String title) {
            this.title = title;
        }

        @Override
        public int getHeight() {
            return 16;
        }

        @Override
        public void render(GuiGraphicsExtractor g, int x, int y, int w, int mx, int my, float dt, float partialTick, int clipTop, int clipBottom) {
            g.text(font, title, x + 2, y + 5, COL_ACCENT_A, false);
            int lineX = x + font.width(title) + 8;
            if (lineX < x + w) {
                g.fill(lineX, y + 9, x + w, y + 10, COL_DIVIDER);
            }
        }
    }

    private class ToggleCard implements Card {
        private final String title;
        private final String desc;
        private final BooleanSupplier getter;
        private final Consumer<Boolean> setter;
        private final BooleanSupplier activeCheck;
        private float anim;

        ToggleCard(String title, String desc, BooleanSupplier getter, Consumer<Boolean> setter, BooleanSupplier activeCheck) {
            this.title = title;
            this.desc = desc;
            this.getter = getter;
            this.setter = setter;
            this.activeCheck = activeCheck;
            this.anim = getter.getAsBoolean() ? 1f : 0f;
        }

        @Override
        public int getHeight() {
            return 42;
        }

        @Override
        public void render(GuiGraphicsExtractor g, int x, int y, int w, int mx, int my, float dt, float partialTick, int clipTop, int clipBottom) {
            int h = getHeight();
            boolean hovered = isInside(mx, my, x, y, w, h) && my >= clipTop && my <= clipBottom;
            boolean value = getter.getAsBoolean();
            boolean active = activeCheck.getAsBoolean();

            float target = value ? 1f : 0f;
            anim += (target - anim) * Math.min(1f, dt * 16f);

            g.fill(x, y, x + w, y + h, hovered ? COL_CARD_HOVER : COL_CARD_BG);
            g.outline(x, y, w, h, hovered ? COL_CARD_BORDER_HI : COL_CARD_BORDER);

            int titleCol = active ? COL_TEXT_PRIMARY : COL_TEXT_MUTED;
            int descCol = active ? COL_TEXT_SECONDARY : COL_TEXT_MUTED;
            g.text(font, title, x + 12, y + 9, titleCol);
            g.text(font, desc, x + 12, y + 23, descCol, false);

            // Animated pill switch
            int swW = 34, swH = 16;
            int swX = x + w - swW - 12;
            int swY = y + (h - swH) / 2;
            int trackCol = lerpColor(COL_TOGGLE_OFF, COL_ACCENT_A, anim);
            g.fill(swX, swY, swX + swW, swY + swH, trackCol);
            g.outline(swX, swY, swW, swH, lerpColor(0xFF39465E, 0xFF7DD3FC, anim));

            int knobSize = 12;
            int knobX = swX + 2 + Math.round(anim * (swW - knobSize - 4));
            int knobY = swY + 2;
            g.fill(knobX, knobY, knobX + knobSize, knobY + knobSize, 0xFFFFFFFF);
        }

        @Override
        public boolean mouseClicked(double mx, double my, int x, int y, int w) {
            boolean next = !getter.getAsBoolean();
            setter.accept(next);
            ConfigManager.save();
            playClick(next ? 1.1f : 0.9f);
            return true;
        }
    }

    private class SliderCard implements Card {
        private final String title;
        private final String desc;
        private final double min, max, step, defaultValue;
        private final DoubleSupplier getter;
        private final DoubleConsumer setter;
        private final DoubleFunction<String> formatter;
        private final BooleanSupplier activeCheck;

        private int trackX, trackY, trackW;
        private int resetX, resetY, resetW, resetH;

        SliderCard(String title, String desc, double min, double max, double step, double defaultValue,
                   DoubleSupplier getter, DoubleConsumer setter, DoubleFunction<String> formatter,
                   BooleanSupplier activeCheck) {
            this.title = title;
            this.desc = desc;
            this.min = min;
            this.max = max;
            this.step = step;
            this.defaultValue = defaultValue;
            this.getter = getter;
            this.setter = setter;
            this.formatter = formatter;
            this.activeCheck = activeCheck;
        }

        @Override
        public int getHeight() {
            return 56;
        }

        @Override
        public void render(GuiGraphicsExtractor g, int x, int y, int w, int mx, int my, float dt, float partialTick, int clipTop, int clipBottom) {
            int h = getHeight();
            boolean hovered = isInside(mx, my, x, y, w, h) && my >= clipTop && my <= clipBottom;
            boolean active = activeCheck.getAsBoolean();
            double value = Math.clamp(getter.getAsDouble(), min, max);
            double norm = (max > min) ? (value - min) / (max - min) : 0.0;

            g.fill(x, y, x + w, y + h, hovered ? COL_CARD_HOVER : COL_CARD_BG);
            g.outline(x, y, w, h, hovered ? COL_CARD_BORDER_HI : COL_CARD_BORDER);

            // Title & description
            g.text(font, title, x + 12, y + 8, active ? COL_TEXT_PRIMARY : COL_TEXT_MUTED);
            g.text(font, desc, x + 12, y + 20, active ? COL_TEXT_SECONDARY : COL_TEXT_MUTED, false);

            // Reset mini-button on top-right
            resetW = 16;
            resetH = 14;
            resetX = x + w - resetW - 10;
            resetY = y + 7;
            boolean resetHover = isInside(mx, my, resetX, resetY, resetW, resetH) && my >= clipTop && my <= clipBottom;
            g.fill(resetX, resetY, resetX + resetW, resetY + resetH, resetHover ? COL_BTN_HOVER : COL_BTN_BG);
            g.outline(resetX, resetY, resetW, resetH, resetHover ? COL_ACCENT_A : COL_BORDER);
            g.centeredText(font, "↺", resetX + resetW / 2, resetY + 3, resetHover ? COL_ACCENT_A : COL_TEXT_SECONDARY);

            // Live formatted value pill next to reset button
            String valStr = formatter.apply(value);
            int valW = font.width(valStr) + 10;
            int valX = resetX - valW - 5;
            int valY = y + 7;
            g.fill(valX, valY, valX + valW, valY + 14, 0xFF0E1420);
            g.outline(valX, valY, valW, 14, active ? 0x5538BDF8 : COL_BORDER);
            g.centeredText(font, valStr, valX + valW / 2, valY + 3, active ? COL_ACCENT_A : COL_TEXT_MUTED);

            // Slider track
            trackX = x + 12;
            trackY = y + 39;
            trackW = w - 24;
            int trackH = 6;
            g.fill(trackX, trackY, trackX + trackW, trackY + trackH, 0xFF232B3B);

            int fillW = (int) Math.round(norm * trackW);
            if (fillW > 0) {
                int fillLeft = active ? COL_ACCENT_A : 0xFF475569;
                int fillRight = active ? COL_ACCENT_B : 0xFF475569;
                drawHorizontalGradient(g, trackX, trackY, fillW, trackH, fillLeft, fillRight);
            }

            // Slider thumb
            boolean thumbActive = (draggingSlider == this) || (isInside(mx, my, trackX - 4, trackY - 5, trackW + 8, trackH + 10) && my >= clipTop && my <= clipBottom);
            int knobW = thumbActive ? 10 : 8;
            int knobH = thumbActive ? 14 : 12;
            int knobX = trackX + fillW - knobW / 2;
            int knobY = trackY + trackH / 2 - knobH / 2;
            g.fill(knobX, knobY, knobX + knobW, knobY + knobH, active ? 0xFFFFFFFF : 0xFF94A3B8);
            g.outline(knobX, knobY, knobW, knobH, thumbActive ? COL_ACCENT_A : 0xFF1E293B);
        }

        @Override
        public boolean mouseClicked(double mx, double my, int x, int y, int w) {
            if (isInside(mx, my, resetX, resetY, resetW, resetH)) {
                setter.accept(defaultValue);
                ConfigManager.save();
                playClick(0.95f);
                return true;
            }
            if (isInside(mx, my, trackX - 4, trackY - 6, trackW + 8, 18)) {
                draggingSlider = this;
                updateFromMouse(mx);
                playClick(1.05f);
                return true;
            }
            return false;
        }

        void updateFromMouse(double mx) {
            double norm = Math.clamp((mx - trackX) / Math.max(1.0, trackW), 0.0, 1.0);
            double raw = min + norm * (max - min);
            double snapped = Math.round(raw / step) * step;
            snapped = Math.clamp(snapped, min, max);
            // Eliminate tiny floating point drift
            snapped = Math.round(snapped * 1000.0) / 1000.0;
            setter.accept(snapped);
        }
    }

    private class BlacklistCard implements Card {
        private int addBtnX, addBtnY, addBtnW, addBtnH;
        private int heldBtnX, heldBtnY, heldBtnW, heldBtnH;
        private int clearBtnX, clearBtnY, clearBtnW, clearBtnH;
        private int listStartY;

        @Override
        public int getHeight() {
            int count = Config.INSTANCE.fastUseBlacklist.size();
            boolean showStatus = System.currentTimeMillis() < statusExpiresAtMs && !statusMessage.isEmpty();
            int listH = count == 0 ? 22 : count * 22;
            return 64 + (showStatus ? 14 : 0) + listH + 8;
        }

        @Override
        public void render(GuiGraphicsExtractor g, int x, int y, int w, int mx, int my, float dt, float partialTick, int clipTop, int clipBottom) {
            int h = getHeight();
            g.fill(x, y, x + w, y + h, COL_CARD_BG);
            g.outline(x, y, w, h, COL_CARD_BORDER);

            // Header row + item count pill
            g.text(font, "Fast Use Blacklist", x + 12, y + 9, COL_TEXT_PRIMARY);
            int count = Config.INSTANCE.fastUseBlacklist.size();
            String countText = count + (count == 1 ? " item" : " items");
            int pillW = font.width(countText) + 10;
            int pillX = x + w - pillW - 12;
            g.fill(pillX, y + 7, pillX + pillW, y + 20, 0xFF0E1420);
            g.outline(pillX, y + 7, pillW, 13, COL_BORDER);
            g.centeredText(font, countText, pillX + pillW / 2, y + 10, COL_TEXT_SECONDARY);

            g.text(font, "Matching item IDs or display names skip Fast Use", x + 12, y + 22, COL_TEXT_SECONDARY, false);

            // Input bar + action buttons
            int rowY = y + 36;
            int rowH = 20;
            clearBtnW = 40;
            heldBtnW = 46;
            addBtnW = 38;
            int gap = 4;

            clearBtnX = x + w - 12 - clearBtnW;
            heldBtnX = clearBtnX - gap - heldBtnW;
            addBtnX = heldBtnX - gap - addBtnW;
            clearBtnY = heldBtnY = addBtnY = rowY;
            clearBtnH = heldBtnH = addBtnH = rowH;

            inputBoxX = x + 12;
            inputBoxY = rowY;
            inputBoxW = Math.max(60, addBtnX - gap - inputBoxX);
            inputBoxH = rowH;

            boolean focused = blacklistInput != null && blacklistInput.isFocused();
            g.fill(inputBoxX, inputBoxY, inputBoxX + inputBoxW, inputBoxY + inputBoxH, COL_INPUT_BG);
            g.outline(inputBoxX, inputBoxY, inputBoxW, inputBoxH, focused ? COL_ACCENT_A : COL_BORDER);

            if (blacklistInput != null) {
                boolean inView = inputBoxY >= clipTop - 2 && inputBoxY + inputBoxH <= clipBottom + 2;
                blacklistInput.setPosition(inputBoxX + 6, inputBoxY + 6);
                blacklistInput.setWidth(Math.max(20, inputBoxW - 12));
                blacklistInput.visible = inView;
                blacklistInput.active = inView;
                if (inView) {
                    blacklistInput.extractRenderState(g, mx, my, partialTick);
                    if (blacklistInput.getValue().isEmpty()) {
                        g.text(font, "Item ID or name...", inputBoxX + 6, inputBoxY + 6, COL_TEXT_MUTED, false);
                    }
                }
            }

            drawMiniButton(g, addBtnX, addBtnY, addBtnW, addBtnH, "+ Add", mx, my, clipTop, clipBottom, COL_ACCENT_A);
            drawMiniButton(g, heldBtnX, heldBtnY, heldBtnW, heldBtnH, "+ Held", mx, my, clipTop, clipBottom, COL_STATUS_ON);
            drawMiniButton(g, clearBtnX, clearBtnY, clearBtnW, clearBtnH, "Clear", mx, my, clipTop, clipBottom, COL_DANGER);

            int curY = rowY + rowH + 6;
            if (System.currentTimeMillis() < statusExpiresAtMs && !statusMessage.isEmpty()) {
                g.text(font, statusMessage, x + 12, curY, statusColor, false);
                curY += 14;
            }

            listStartY = curY;
            List<String> list = Config.INSTANCE.fastUseBlacklist;
            if (list.isEmpty()) {
                g.fill(x + 12, curY, x + w - 12, curY + 20, 0x660C1018);
                g.centeredText(font, "No blacklisted items yet", x + w / 2, curY + 6, COL_TEXT_MUTED);
            } else {
                for (int i = 0; i < list.size(); i++) {
                    String entry = list.get(i);
                    int ey = curY + i * 22;
                    int ex = x + 12;
                    int ew = w - 24;
                    int eh = 18;

                    g.fill(ex, ey, ex + ew, ey + eh, 0xAA0C1018);
                    g.outline(ex, ey, ew, eh, COL_DIVIDER);

                    int delW = 18;
                    int delX = ex + ew - delW;
                    boolean delHover = isInside(mx, my, delX, ey, delW, eh) && my >= clipTop && my <= clipBottom;

                    String trimmed = font.plainSubstrByWidth(entry, ew - delW - 14);
                    if (trimmed.length() < entry.length()) trimmed = trimmed + "...";
                    g.text(font, trimmed, ex + 6, ey + 5, COL_TEXT_PRIMARY, false);

                    if (delHover) {
                        g.fill(delX, ey + 1, ex + ew - 1, ey + eh - 1, 0x44EF4444);
                    }
                    g.centeredText(font, "×", delX + delW / 2, ey + 5, delHover ? COL_DANGER : COL_TEXT_SECONDARY);
                }
            }
        }

        private void drawMiniButton(GuiGraphicsExtractor g, int bx, int by, int bw, int bh,
                                    String label, int mx, int my, int clipTop, int clipBottom, int hoverAccent) {
            boolean hover = isInside(mx, my, bx, by, bw, bh) && my >= clipTop && my <= clipBottom;
            g.fill(bx, by, bx + bw, by + bh, hover ? COL_BTN_HOVER : COL_BTN_BG);
            g.outline(bx, by, bw, bh, hover ? hoverAccent : COL_BORDER);
            g.centeredText(font, label, bx + bw / 2, by + 6, hover ? hoverAccent : COL_TEXT_PRIMARY);
        }

        @Override
        public boolean mouseClicked(double mx, double my, int x, int y, int w) {
            if (isInside(mx, my, addBtnX, addBtnY, addBtnW, addBtnH)) {
                addBlacklistFromInput();
                return true;
            }
            if (isInside(mx, my, heldBtnX, heldBtnY, heldBtnW, heldBtnH)) {
                addHeldItemToBlacklist();
                return true;
            }
            if (isInside(mx, my, clearBtnX, clearBtnY, clearBtnW, clearBtnH)) {
                if (!Config.INSTANCE.fastUseBlacklist.isEmpty()) {
                    Config.INSTANCE.fastUseBlacklist.clear();
                    ConfigManager.save();
                    setStatus("Cleared blacklist", COL_TEXT_SECONDARY);
                    playClick(0.85f);
                }
                return true;
            }

            List<String> list = Config.INSTANCE.fastUseBlacklist;
            int ex = x + 12;
            int ew = w - 24;
            int delW = 18;
            int delX = ex + ew - delW;
            for (int i = 0; i < list.size(); i++) {
                int ey = listStartY + i * 22;
                if (isInside(mx, my, delX, ey, delW, 18)) {
                    String removed = list.remove(i);
                    ConfigManager.save();
                    setStatus("Removed: " + removed, COL_TEXT_SECONDARY);
                    playClick(0.9f);
                    return true;
                }
            }
            return false;
        }
    }
}