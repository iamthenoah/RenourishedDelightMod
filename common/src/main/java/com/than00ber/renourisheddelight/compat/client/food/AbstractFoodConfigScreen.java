package com.than00ber.renourisheddelight.compat.client.food;

import com.than00ber.renourisheddelight.config.CommonConfiguration;
import com.than00ber.renourisheddelight.config.data.FoodConfig;
import com.than00ber.renourisheddelight.config.data.FoodConfigHolder;
import com.than00ber.renourisheddelight.config.data.FoodItemEntry;
import dev.architectury.platform.Platform;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.permissions.Permissions;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

public abstract class AbstractFoodConfigScreen extends Screen {

    protected static final int ROW_HEIGHT = 24;
    protected static final int BUTTON_HEIGHT = 20;
    protected static final int GAP = 5;
    protected static final int TOOLBAR_Y = 30;
    protected static final int HEADER_LABEL_Y = 76;
    protected static final int LIST_TOP = 92;
    protected static final int NORMAL_TEXT_COLOR = 0xFFE0E0E0;
    protected static final int INVALID_TEXT_COLOR = 0xFFFF5555;
    protected static final int SCROLLBAR_WIDTH = 6;
    protected static final int SUGGESTION_ROW_HEIGHT = 14;
    protected static final int MAX_SUGGESTIONS = 40;
    protected static final int VISIBLE_SUGGESTIONS = 10;
    protected static final int TITLE_Y = 11;
    protected static final String ALL_MODS = "*";

    private final @Nullable Screen parent;

    protected final List<SuggestField> suggestFields = new ArrayList<>();
    protected @Nullable ModFilterField modFilterField;

    protected final FoodConfigHolder holder;
    protected final FoodConfig config;
    protected final List<FoodItemEntry> presets;
    protected final boolean inWorld;
    protected final boolean editable;

    protected String searchQuery = "";
    protected int scrollOffset = 0;
    protected int scrollTrackX;
    protected int scrollTrackTop;
    protected int scrollTrackBottom;
    protected int scrollMaxOffset;
    protected int scrollVisibleRows;
    protected int scrollTotalRows;
    protected boolean draggingScrollbar;

    protected AbstractFoodConfigScreen(Component title, @Nullable Screen parent) {
        this(title, parent, new FoodConfig(resolveHolder().getFoodConfig()));
    }

    protected AbstractFoodConfigScreen(Component title, @Nullable Screen parent, FoodConfig config) {
        super(title);
        Minecraft minecraft = Minecraft.getInstance();
        this.parent = parent;
        this.holder = resolveHolder();
        this.config = config;
        this.presets = holder.getPresets();
        this.inWorld = minecraft.getConnection() instanceof FoodConfigHolder;
        this.editable = !inWorld || (minecraft.player != null && minecraft.player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER));
    }

    private static FoodConfigHolder resolveHolder() {
        return Minecraft.getInstance().getConnection() instanceof FoodConfigHolder holder ? holder : CommonConfiguration.getInstance();
    }

    protected abstract void rebuildContent();

    protected abstract void save();

    public void refresh() {
        config.copyFrom(holder.getFoodConfig());
        rebuildContent();
    }

    @Override
    protected <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T widget) {
        if (!editable) {
            if (widget instanceof EditBox box) {
                box.setEditable(false);
            } else if (widget instanceof AbstractWidget button) {
                button.active = false;
            }
        }
        return super.addRenderableWidget(widget);
    }

    protected <T extends GuiEventListener & Renderable & NarratableEntry> T addViewWidget(T widget) {
        return super.addRenderableWidget(widget);
    }

    protected void addSearchField(int x, String keyPrefix) {
        EditBox searchField = new EditBox(font, x, TOOLBAR_Y, 170, BUTTON_HEIGHT, Component.translatable(keyPrefix + ".search"));
        searchField.setMaxLength(256);
        searchField.setHint(Component.translatable(keyPrefix + ".search_hint").withStyle(ChatFormatting.DARK_GRAY));
        searchField.setResponder(value -> {
            searchQuery = value.toLowerCase(Locale.ROOT).trim();
            scrollOffset = 0;
            rebuildContent();
        });
        addViewWidget(searchField);
    }

    protected void rebuildModFilter() {
        modFilterField.rebuild(width / 2 + 35, TOOLBAR_Y, 110, BUTTON_HEIGHT, Component.translatable("config.renourisheddelight.filter"));
    }

    protected boolean matchesSearch(String text) {
        return searchQuery.isEmpty() || text.toLowerCase(Locale.ROOT).contains(searchQuery);
    }

    protected EditBox addField(int x, int y, int width, String key, int maxLength) {
        EditBox field = new EditBox(font, x, y, width, BUTTON_HEIGHT, Component.translatable(key));
        field.setMaxLength(maxLength);
        field.setHint(Component.translatable(key).withStyle(ChatFormatting.DARK_GRAY));
        addRenderableWidget(field);
        return field;
    }

    protected Button addSmallButton(String label, int x, int y, Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(label), button -> action.run())
                .bounds(x, y, BUTTON_HEIGHT, BUTTON_HEIGHT)
                .build());
    }

    protected void addFooterButtons(Runnable resetAction) {
        int buttonsY = height - 28;
        int buttonsWidth = 200;
        int buttonsLeft = width / 2 - buttonsWidth / 2;
        int halfWidth = (buttonsWidth - GAP) / 2;

        addViewWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(buttonsLeft, buttonsY, halfWidth, BUTTON_HEIGHT)
                .build());
        addRenderableWidget(createResetAllButton(buttonsLeft + halfWidth + GAP, buttonsY, buttonsWidth - halfWidth - GAP, resetAction));
    }

    private Button createResetAllButton(int x, int y, int width, Runnable action) {
        boolean[] armed = { false };
        return Button.builder(Component.translatable("config.renourisheddelight.reset_all"), button -> {
            if (armed[0]) {
                armed[0] = false;
                button.setMessage(Component.translatable("config.renourisheddelight.reset_all"));
                action.run();
            } else {
                armed[0] = true;
                button.setMessage(Component.translatable("config.renourisheddelight.reset_confirm").withStyle(ChatFormatting.YELLOW));
            }
        }).bounds(x, y, width, BUTTON_HEIGHT).build();
    }

    protected int inputRowY() {
        return height - 56;
    }

    protected int layoutList(int listTop, int rowContentHeight, int totalRows, int trackX) {
        int listBottom = height - 68;
        int visibleRows = Math.max(1, (listBottom - listTop + ROW_HEIGHT - rowContentHeight) / ROW_HEIGHT);
        scrollMaxOffset = Math.max(0, totalRows - visibleRows);
        scrollOffset = Math.min(scrollOffset, scrollMaxOffset);
        scrollVisibleRows = visibleRows;
        scrollTotalRows = Math.max(1, totalRows);
        scrollTrackX = trackX;
        scrollTrackTop = listTop;
        scrollTrackBottom = listBottom;
        return visibleRows;
    }

    protected void drawHeaderLabel(GuiGraphicsExtractor graphics, String key, int x) {
        graphics.text(font, Component.translatable(key), x, HEADER_LABEL_Y, 0xFFFFFFFF);
    }

    protected void drawCenteredMessage(GuiGraphicsExtractor graphics, String key) {
        graphics.centeredText(font, Component.translatable(key), width / 2, height / 2, 0xFFAAAAAA);
    }

    protected int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception exception) {
            return fallback;
        }
    }

    protected double parseDouble(String value, double fallback) {
        try {
            return Double.parseDouble(value.trim());
        } catch (Exception exception) {
            return fallback;
        }
    }

    protected boolean isHovering(AbstractWidget widget, int mouseX, int mouseY) {
        return mouseX >= widget.getX() && mouseX < widget.getX() + widget.getWidth() && mouseY >= widget.getY() && mouseY < widget.getY() + widget.getHeight();
    }

    protected void renderHeaderActions(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    }

    protected void renderScrollableContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    }

    protected boolean isInsideScrollbar(double mouseX, double mouseY) {
        return scrollMaxOffset > 0 && mouseX >= scrollTrackX && mouseX <= scrollTrackX + SCROLLBAR_WIDTH && mouseY >= scrollTrackTop && mouseY <= scrollTrackBottom;
    }

    protected void scrollToMouse(double mouseY) {
        double ratio = (mouseY - scrollTrackTop) / Math.max(1, scrollTrackBottom - scrollTrackTop);
        scrollOffset = Math.clamp((int) Math.round(ratio * scrollMaxOffset), 0, scrollMaxOffset);
        rebuildContent();
    }

    protected @Nullable SuggestField openSuggestFieldAt(double mouseX, double mouseY) {
        for (SuggestField field : suggestFields) {
            if (field.box.isFocused() && !field.matches.isEmpty() && field.isMouseOver(mouseX, mouseY)) {
                return field;
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();

        for (SuggestField field : suggestFields) {
            if (field.box.isFocused() && !field.matches.isEmpty()) {
                int index = field.indexAt(mouseX, mouseY);
                
                if (index >= 0) {
                    field.box.setValue(field.matches.get(index).value());
                    field.matches = List.of();
                    return true;
                }
            }
        }
        if (button == 1 && modFilterField != null && modFilterField.isMouseOver(mouseX, mouseY)) {
            modFilterField.playDownSound();
            modFilterField.cycleBackward();
            return true;
        }
        if (button == 0 && isInsideScrollbar(mouseX, mouseY)) {
            draggingScrollbar = true;
            scrollToMouse(mouseY);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        double mouseX = event.x();
        double mouseY = event.y();

        if (draggingScrollbar) {
            scrollToMouse(mouseY);
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        draggingScrollbar = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        SuggestField hovered = openSuggestFieldAt(mouseX, mouseY);
        
        if (hovered != null) {
            hovered.scroll(-(int) Math.signum(scrollY));
            return true;
        }
        if (scrollMaxOffset > 0) {
            scrollOffset = Math.clamp(scrollOffset - (int) Math.signum(scrollY), 0, scrollMaxOffset);
            rebuildContent();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics) {
        super.extractBackground(guiGraphics);
        guiGraphics.fill(0, 54 + 1, width, height - 60, 0x40000000);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        float partialTick = graphics.partialTicks();
        super.extractRenderState(graphics);
        renderPanelChrome(graphics);
        graphics.centeredText(font, title, width / 2, TITLE_Y, 0xFFFFFFFF);

        MutableComponent scope = !editable
                ? Component.translatable("config.renourisheddelight.food_items.read_only").withStyle(ChatFormatting.RED)
                : inWorld
                ? Component.translatable("config.renourisheddelight.food_items.scope_world").withStyle(ChatFormatting.YELLOW)
                : Component.translatable("config.renourisheddelight.food_items.scope_global").withStyle(ChatFormatting.YELLOW);
        graphics.centeredText(font, scope, width / 2, 62, 0xFFFFFFFF);

        renderHeaderActions(graphics, mouseX, mouseY, partialTick);
        renderScrollableContent(graphics, mouseX, mouseY, partialTick);

        if (scrollMaxOffset > 0) {
            int trackHeight = scrollTrackBottom - scrollTrackTop;
            double visibleFraction = Math.min(1.0, scrollVisibleRows / (double) scrollTotalRows);
            int thumbHeight = Math.max(12, (int) Math.round(trackHeight * visibleFraction));
            int thumbTravel = trackHeight - thumbHeight;
            double scrollFraction = scrollOffset / (double) scrollMaxOffset;
            int thumbY = scrollTrackTop + (int) Math.round(thumbTravel * scrollFraction);
            graphics.fill(scrollTrackX, scrollTrackTop, scrollTrackX + SCROLLBAR_WIDTH, scrollTrackBottom, 0x40000000);
            graphics.fill(scrollTrackX, thumbY, scrollTrackX + SCROLLBAR_WIDTH, thumbY + thumbHeight, 0xFFAAAAAA);
        }
        for (SuggestField field : suggestFields) {
            if (field.box.isFocused() && !field.matches.isEmpty()) {
                field.render(graphics, mouseX, mouseY);
            }
        }
    }

    @Override
    public void onClose() {
        if (editable) save();
        minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    protected void renderPanelChrome(GuiGraphicsExtractor graphics) {
        int headerBottom = 54;
        int footerTop = height - 62;
        graphics.fill(0, headerBottom, width, headerBottom + 1, 0x20FFFFFF);
        graphics.fill(0, headerBottom + 1, width, headerBottom + 2, 0x80000000);
        graphics.fill(0, footerTop, width, footerTop + 1, 0x80000000);
        graphics.fill(0, footerTop + 1, width, footerTop + 2, 0x20FFFFFF);
    }

    protected static <T> List<SuggestOption> buildOptions(Stream<T> entries, Function<T, String> idOf, Function<T, String> nameOf) {
        return entries
                .map(entry -> SuggestOption.of(idOf.apply(entry), nameOf.apply(entry)))
                .sorted(Comparator.comparing(SuggestOption::value, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    protected static String namespaceOf(String id) {
        int colon = id.indexOf(':');
        return colon >= 0 ? id.substring(0, colon) : "minecraft";
    }

    protected static boolean isModInstalled(String namespace) {
        return namespace.equals("minecraft") || Platform.isModLoaded(namespace);
    }

    protected final class ModFilterField {
        
        private final Supplier<List<String>> idsSupplier;
        private final Consumer<String> onChange;
        private String value = ALL_MODS;
        private @Nullable CycleButton<String> button;

        protected ModFilterField(Supplier<List<String>> idsSupplier, Consumer<String> onChange) {
            this.idsSupplier = idsSupplier;
            this.onChange = onChange;
        }

        protected String value() {
            return value;
        }

        protected boolean matches(String id) {
            return value.equals(ALL_MODS) || namespaceOf(id).equals(value);
        }

        protected void rebuild(int x, int y, int width, int height, Component title) {
            if (button != null) {
                removeWidget(button);
            }
            List<String> namespaces = computeNamespaces();
            if (!namespaces.contains(value)) {
                value = ALL_MODS;
            }
            button = CycleButton.builder((String namespace) -> namespace.equals(ALL_MODS) ? Component.translatable("config.renourisheddelight.all_mods") : Component.literal(namespace).withStyle(isModInstalled(namespace) ? ChatFormatting.RESET : ChatFormatting.DARK_GRAY), value)
                    .withValues(namespaces)
                    .withTooltip(namespace -> namespace.equals(ALL_MODS) || isModInstalled(namespace) ? null : Tooltip.create(Component.translatable("config.renourisheddelight.mod_not_installed").withStyle(ChatFormatting.RED)))
                    .create(x, y, width, height, title, (widget, namespace) -> {
                        value = namespace;
                        scrollOffset = 0;
                        onChange.accept(namespace);
                    });
            addViewWidget(button);
        }

        private List<String> computeNamespaces() {
            List<String> namespaces = new ArrayList<>();
            namespaces.add(ALL_MODS);
            namespaces.addAll(new TreeSet<>(idsSupplier.get().stream().map(AbstractFoodConfigScreen::namespaceOf).toList()));
            return namespaces;
        }

        protected boolean isMouseOver(double mouseX, double mouseY) {
            return button != null && button.isMouseOver(mouseX, mouseY);
        }

        private void playDownSound() {
            if (button != null) {
                button.playDownSound(Minecraft.getInstance().getSoundManager());
            }
        }

        protected void cycleBackward() {
            List<String> namespaces = computeNamespaces();
            int index = namespaces.indexOf(value);
            int previous = index <= 0 ? namespaces.size() - 1 : index - 1;
            value = namespaces.get(previous);
            scrollOffset = 0;
            onChange.accept(value);
        }
    }

    protected record SuggestOption(String value, String name, String searchText) {

        protected static SuggestOption of(String value, String name) {
            return new SuggestOption(value, name, (value + " " + name).toLowerCase(Locale.ROOT));
        }

        protected boolean hasDistinctName() {
            return !name.equals(value);
        }

        protected String plainText() {
            return hasDistinctName() ? name + " (" + value + ")" : name;
        }
    }

    protected final class SuggestField {
        
        protected final EditBox box;
        private final List<SuggestOption> pool;
        private final boolean dropUp;
        protected List<SuggestOption> matches = List.of();
        private int scrollOffset = 0;

        protected SuggestField(EditBox box, List<SuggestOption> pool) {
            this(box, pool, false);
        }

        protected SuggestField(EditBox box, List<SuggestOption> pool, boolean dropUp) {
            this.box = box;
            this.pool = pool;
            this.dropUp = dropUp;
            box.setResponder(value -> updateMatches());
            updateMatches();
        }

        private void updateMatches() {
            String query = box.getValue().trim().toLowerCase(Locale.ROOT);
            matches = pool.stream()
                    .filter(option -> query.isEmpty() || option.searchText().contains(query))
                    .sorted(Comparator
                            .<SuggestOption>comparingInt(option -> option.value().toLowerCase(Locale.ROOT).startsWith(query) ? 0 : 1)
                            .thenComparing(SuggestOption::value, String.CASE_INSENSITIVE_ORDER))
                    .limit(MAX_SUGGESTIONS)
                    .toList();
            scrollOffset = 0;
        }

        protected int visibleCount() {
            return Math.min(VISIBLE_SUGGESTIONS, matches.size());
        }

        protected void scroll(int direction) {
            int maxOffset = Math.max(0, matches.size() - visibleCount());
            scrollOffset = Math.clamp(scrollOffset + direction, 0, maxOffset);
        }

        private int contentWidth() {
            int widest = box.getWidth();
            int end = Math.min(matches.size(), scrollOffset + visibleCount());
            for (int i = scrollOffset; i < end; i++) {
                widest = Math.max(widest, font.width(matches.get(i).plainText()) + 4);
            }
            if (matches.size() > visibleCount()) widest += 6;
            return widest;
        }

        private int listTop() {
            return dropUp ? box.getY() - visibleCount() * SUGGESTION_ROW_HEIGHT : box.getY() + box.getHeight();
        }

        protected boolean isMouseOver(double mouseX, double mouseY) {
            int x = box.getX();
            int y = listTop();
            int listWidth = contentWidth();
            return mouseX >= x && mouseX <= x + listWidth && mouseY >= y && mouseY <= y + visibleCount() * SUGGESTION_ROW_HEIGHT;
        }

        protected int indexAt(double mouseX, double mouseY) {
            if (!isMouseOver(mouseX, mouseY)) return -1;
            int y = listTop();
            int localIndex = (int) ((mouseY - y) / SUGGESTION_ROW_HEIGHT);
            int globalIndex = scrollOffset + localIndex;
            return globalIndex < matches.size() ? globalIndex : -1;
        }

        protected void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
            int x = box.getX();
            int y = listTop();
            int listWidth = contentWidth();
            int visible = visibleCount();
            int totalHeight = visible * SUGGESTION_ROW_HEIGHT;
            boolean scrollable = matches.size() > visible;
            int barWidth = 2;
            int textX = scrollable ? x + barWidth + 4 : x + 2;

            graphics.nextStratum();
            graphics.fill(x, y, x + listWidth, y + totalHeight, 0xE0000000);
            
            for (int i = 0; i < visible; i++) {
                SuggestOption option = matches.get(scrollOffset + i);
                int rowY = y + i * SUGGESTION_ROW_HEIGHT;
                boolean hovered = mouseX >= x && mouseX <= x + listWidth && mouseY >= rowY && mouseY <= rowY + SUGGESTION_ROW_HEIGHT;

                if (hovered) {
                    graphics.text(font, option.plainText(), textX, rowY + 3, 0xFFFFFF00, false);
                } else if (option.hasDistinctName()) {
                    Component styled = Component.literal(option.name())
                            .withStyle(ChatFormatting.WHITE)
                            .append(Component.literal(" (" + option.value() + ")").withStyle(ChatFormatting.GRAY));
                    graphics.text(font, styled, textX, rowY + 3, 0xFFFFFFFF, false);
                } else {
                    graphics.text(font, option.name(), textX, rowY + 3, 0xFFFFFFFF, false);
                }
            }

            if (scrollable) {
                double fraction = visible / (double) matches.size();
                int thumbHeight = Math.max(6, (int) Math.round(totalHeight * fraction));
                int thumbTravel = totalHeight - thumbHeight;
                double scrollFraction = scrollOffset / (double) Math.max(1, matches.size() - visible);
                int thumbY = y + (int) Math.round(thumbTravel * scrollFraction);
                graphics.fill(x, y, x + barWidth, y + totalHeight, 0x40FFFFFF);
                graphics.fill(x, thumbY, x + barWidth, thumbY + thumbHeight, 0xFFFFFFFF);
            }
        }
    }
}
