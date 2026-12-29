package io.github.boidd.oldBabies.config;

import io.github.boidd.oldBabies.OldBabies;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.components.tabs.MenuTabBar;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.EntityType;
import org.jspecify.annotations.NonNull;

import java.util.*;

public class ConfigScreen extends Screen {

    private static final int FOOTER_BUTTON_WIDTH = 119;

    private final Screen parentScreen;
    private final Config config;
    private final TabManager tabManager = new TabManager(this::addRenderableWidget, this::removeWidget);

    private MenuTabBar menuTabBar;
    private HeaderAndFooterLayout layout;

    public ConfigScreen(Screen parent) {
        super(Component.literal("Old Babies configuration"));
        this.parentScreen = parent;
        this.config = new Config(OldBabies.getResolvedConfigPath());
        this.layout = new HeaderAndFooterLayout(this);
    }

    @Override
    protected void init() {
        this.layout = new HeaderAndFooterLayout(this);

        this.menuTabBar = MenuTabBar.builder(this.tabManager, this.width)
                .addTab(Component.literal("Old babies"), new BabyMobListTab(Config.Category.OLD, true))
                .addTab(Component.literal("New babies"), new BabyMobListTab(Config.Category.NEW, false))
                .addTab(Component.literal("Rabbits"), new OptionListTab(List.of(Options.USE_OLD_ADULT_RABBITS, Options.USE_OLD_BABY_RABBITS, Options.SHRINK_RABBITS, Options.RABBIT_RESOURCE_PACK_COMPATIBILITY)))
                .addTab(Component.literal("Other"), new OptionListTab(List.of(Options.SHRINK_HELD_ITEMS, Options.FIX_ELYTRAS, Options.HIDE_BUTTON)))
                .build();
        this.addRenderableWidget(this.menuTabBar);

        Button saveButton = Button.builder(Component.translatable("selectWorld.edit.save"), _ -> {
            if (!OldBabies.getConfig().matches(this.config)) {
                OldBabies.getConfig().setFrom(this.config);
                OldBabies.getConfig().saveToPath(OldBabies.getResolvedConfigPath());
                this.minecraft.reloadResourcePacks().thenAccept(_ -> {});
            }
            this.onClose();
        }).width(FOOTER_BUTTON_WIDTH).build();

        Button resetButton = Button.builder(Component.translatable("controls.reset"), _ -> {
            this.config.resetConfig();
            int currentTabIndex = this.menuTabBar.getTabs().indexOf(this.tabManager.getCurrentTab());
            this.clearWidgets();
            this.init();
            this.menuTabBar.selectTab(currentTabIndex, false);
        }).width(FOOTER_BUTTON_WIDTH).build();
        Button discardButton = Button.builder(CommonComponents.GUI_CANCEL, _ -> this.onClose()).width(FOOTER_BUTTON_WIDTH).build();

        GridLayout footerLayout = new GridLayout();
        footerLayout.spacing(8);

        GridLayout.RowHelper rowHelper = footerLayout.createRowHelper(3);

        rowHelper.addChild(saveButton);
        rowHelper.addChild(resetButton);
        rowHelper.addChild(discardButton);

        footerLayout.arrangeElements();
        layout.addToFooter(footerLayout);

        layout.arrangeElements();
        layout.visitWidgets(button -> {
            button.setTabOrderGroup(1);
            this.addRenderableWidget(button);
        });

        this.menuTabBar.selectTab(0, false);
        this.repositionElements();
    }

    public void repositionElements() {
        if (this.menuTabBar != null) {
            this.menuTabBar.arrangeElements(this.width);
            int tabAreaTop = this.menuTabBar.getRectangle().bottom();
            ScreenRectangle tabArea = new ScreenRectangle(0, tabAreaTop, this.width, this.height - this.layout.getFooterHeight() - tabAreaTop);
            this.tabManager.setTabArea(tabArea);
            this.layout.setHeaderHeight(tabAreaTop);
            this.layout.arrangeElements();
            Tab currentTab = this.tabManager.getCurrentTab();
            if (currentTab != null) currentTab.doLayout(tabArea);
        }
    }

    private OptionsList createBabyCheckboxes(Config.Category category, boolean includeSearchBox) {
        Set<EntityType<?>> unsortedEntities = Config.getConfigurableEntities(category);
        List<EntityType<?>> entities = new ArrayList<>(unsortedEntities);
        entities.sort(Comparator.comparing(o -> o.getDescription().getString()));
        OptionsList optionsList = new OptionsList(this.minecraft, this, this.layout.getContentHeight(), this.layout.getHeaderHeight(), includeSearchBox);
        List<CheckboxEntry> checkboxes = new ArrayList<>();
        for (EntityType<?> entity : entities) checkboxes.add(new BabyCheckboxEntry(optionsList, entity, category));
        optionsList.addCheckboxes(checkboxes);
        return optionsList;
    }

    private OptionsList createOptionsCheckboxes(List<String> options) {
        OptionsList optionsList = new OptionsList(this.minecraft, this, this.layout.getContentHeight(), this.layout.getHeaderHeight(), false);
        List<CheckboxEntry> checkboxes = new ArrayList<>();
        for (String key : options) {
            checkboxes.add(new OptionCheckboxEntry(optionsList, key));
        }
        optionsList.addCheckboxes(checkboxes);
        return optionsList;
    }

    private static class OptionsList extends ObjectSelectionList<EntityListEntry> {

        private final List<EntityListEntry> allEntries = new ArrayList<>();

        private final SearchBoxEntry searchBoxEntry;

        public OptionsList(Minecraft minecraft, ConfigScreen screen, int height, int y, boolean includeSearchBox) {
            super(minecraft, screen.width, height, y, 24);
            if (includeSearchBox) {
                EditBox editBox = new EditBox(minecraft.font, Component.literal("Search box"));
                editBox.setHint(Component.literal("Search mobs..."));
                editBox.setWidth(305);
                SearchBoxEntry entry = new SearchBoxEntry(this, editBox);
                this.searchBoxEntry = entry;
                this.addEntry(entry);
            } else this.searchBoxEntry = null;
        }

        protected void addCheckboxes(List<CheckboxEntry> checkboxes) {
            checkboxes.forEach(this::addEntry);
            allEntries.clear();
            allEntries.addAll(this.children());
        }

        @Override
        protected void extractItem(final @NonNull GuiGraphicsExtractor graphics, final EntityListEntry entry) {
            entry.setFocused(this.isFocused() && this.entriesCanBeSelected() && this.getSelected() == entry);
            entry.extractContent(graphics, Objects.equals(this.getHovered(), entry));
        }

        @Override
        public int getRowWidth() {
            return 305;
        }

        protected void updateEntries(String filter) {
            filter = filter.strip().toLowerCase();
            this.clearEntriesExcept(this.searchBoxEntry);
            if (filter.isBlank()) {
                this.allEntries.forEach(entry -> {
                    if (entry instanceof BabyCheckboxEntry babyCheckboxEntry) this.addEntry(babyCheckboxEntry);
                });
                return;
            }
            for (EntityListEntry entry : this.allEntries) {
                boolean add = true;
                if (entry instanceof BabyCheckboxEntry babyCheckboxEntry) {
                    String label = babyCheckboxEntry.checkbox.getMessage().getString().toLowerCase();
                    if (!label.startsWith(filter)) add = false;
                } else add = false;
                if (add) this.addEntry(entry);
            }
        }

    }

    private abstract static class EntityListEntry extends ObjectSelectionList.Entry<EntityListEntry> {

        protected final OptionsList parent;

        public EntityListEntry(OptionsList parent) {
            this.parent = parent;
        }

        protected abstract void updatePosition();

        @Override
        public void extractContent(@NonNull GuiGraphicsExtractor graphics, boolean hovered) {
            updatePosition();
        }

        @Override
        public boolean mouseClicked(final @NonNull MouseButtonEvent event, boolean doubleClick) {
            updatePosition();
            return false;
        }

        @Override
        public boolean mouseReleased(final @NonNull MouseButtonEvent event) {
            updatePosition();
            return false;
        }

        @Override
        public boolean keyPressed(final @NonNull KeyEvent event) {
            updatePosition();
            return false;
        }

        @Override
        public boolean isMouseOver(final double mx, final double my) {
            this.updatePosition();
            return super.isMouseOver(mx, my);
        }

    }

    private static class CheckboxEntry extends EntityListEntry {

        protected final Checkbox checkbox;

        public CheckboxEntry(OptionsList parent, Checkbox checkbox) {
            super(parent);
            this.checkbox = checkbox;
            this.updatePosition();
        }

        @Override @NonNull
        public Component getNarration() {
            return this.checkbox.getMessage();
        }

        @Override
        protected void updatePosition() {
            this.checkbox.setPosition(this.getContentX(), this.getContentY());
        }

        @Override
        public void extractContent(@NonNull GuiGraphicsExtractor graphics, boolean hovered) {
            super.extractContent(graphics, hovered);
            this.checkbox.extractRenderState(graphics);
        }

        @Override
        public @NonNull ScreenRectangle getRectangle() {
            return this.checkbox.getRectangle();
        }

        @Override
        public void setFocused(boolean focused) {
            super.setFocused(focused);
            this.checkbox.setFocused(focused);
        }

        @Override
        public boolean mouseClicked(final @NonNull MouseButtonEvent event, boolean doubleClick) {
            super.mouseClicked(event, doubleClick);
            return onPress(event, this.checkbox.mouseClicked(event, doubleClick));
        }

        @Override
        public boolean mouseReleased(final @NonNull MouseButtonEvent event) {
            super.mouseReleased(event);
            return this.checkbox.mouseReleased(event);
        }

        @Override
        public boolean keyPressed(final @NonNull KeyEvent event) {
            super.keyPressed(event);
            return onPress(event, this.checkbox.keyPressed(event));
        }

        protected boolean onPress(InputWithModifiers input, boolean result) {
            return result;
        }

    }

    private class OptionCheckboxEntry extends CheckboxEntry {

        public OptionCheckboxEntry(OptionsList parent, String optionKey) {
            super(parent, createCheckbox(optionKey, config, getFont()));
        }

        private static Checkbox createCheckbox(String optionKey, Config config, Font font) {
            String optionName = Options.getOptionDisplayName(optionKey);
            String description = Options.getOptionDescription(optionKey);
            Checkbox checkbox =  Checkbox.builder(Component.literal(optionName), font)
                    .selected(config.isOptionEnabled(optionKey))
                    .onValueChange(new UpdateOptionCheckbox(optionKey, config))
                    .build();
            checkbox.setTooltip(Tooltip.create(Component.literal(description)));
            return checkbox;
        }

    }

    private class BabyCheckboxEntry extends CheckboxEntry {

        public BabyCheckboxEntry(OptionsList parent, EntityType<?> entity, Config.Category category) {
            super(parent, createCheckbox(entity, config, getFont(), category));
        }

        private static Checkbox createCheckbox(EntityType<?> entity, Config config, Font font, Config.Category category) {
            Checkbox checkbox = Checkbox.builder(entity.getDescription(), font)
                    .selected(config.isEntityEnabled(entity))
                    .onValueChange(new UpdateBabyCheckbox(entity, config))
                    .build();
            checkbox.setTooltip(createTooltip(entity, category));
            return checkbox;
        }

        private static Tooltip createTooltip(EntityType<?> type, Config.Category category) {
            Set<EntityType<?>> additionalTypes = OldBabies.getAdditionalTypes(type);
            String oldMessage = "Restore the original baby model for ";
            String newMessage = "Use an old-style model for ";
            String message = category == Config.Category.NEW ? newMessage : oldMessage;
            MutableComponent component = Component.literal(message);
            component.append(type.getDescription());
            if (!additionalTypes.isEmpty()) {
                int typesRemaining = additionalTypes.size();
                for (EntityType<?> additionalType : additionalTypes) {
                    if (typesRemaining == 1) {
                        component.append(" and ");
                    } else {
                        component.append(", ");
                    }
                    component.append(additionalType.getDescription());
                    typesRemaining -= 1;
                }
            }
            return Tooltip.create(component);
        }

        @Override
        protected boolean onPress(InputWithModifiers input, boolean result) {
            if (result && input.hasShiftDown()) {
                boolean value = this.checkbox.selected();
                for (EntityListEntry entry : this.parent.children()) {
                    if (entry instanceof BabyCheckboxEntry babyCheckboxEntry) {
                        if (babyCheckboxEntry.checkbox.selected() != value) babyCheckboxEntry.checkbox.onPress(input);
                    }
                }
            }
            return result;
        }

    }

    private static class SearchBoxEntry extends EntityListEntry {

        private final EditBox editBox;

        public SearchBoxEntry(OptionsList parent, EditBox editBox) {
            super(parent);
            this.editBox = editBox;
            this.updatePosition();
        }

        @Override
        protected void updatePosition() {
            this.editBox.setPosition(this.getContentX(), this.getContentY());
        }

        @Override
        public @NonNull Component getNarration() {
            return Component.literal("Search entities");
        }

        @Override
        public void extractContent(@NonNull GuiGraphicsExtractor graphics, boolean hovered) {
            super.extractContent(graphics, hovered);
            this.editBox.extractRenderState(graphics);
        }

        @Override
        public @NonNull ScreenRectangle getRectangle() {
            return this.editBox.getRectangle();
        }

        @Override
        public void setFocused(boolean focused) {
            if (this.isFocused() == focused) return;
            super.setFocused(focused);
            this.editBox.setFocused(focused);
            this.editBox.setEditable(true);
            this.editBox.setCanChangeValue(true);
        }

        @Override
        public boolean mouseClicked(final @NonNull MouseButtonEvent event, boolean doubleClick) {
            super.mouseClicked(event, doubleClick);
            boolean setFocused = this.editBox.mouseClicked(event, doubleClick);
            this.setFocused(setFocused);
            return true;
        }

        @Override
        public boolean mouseReleased(final @NonNull MouseButtonEvent event) {
            super.mouseReleased(event);
            return this.editBox.mouseReleased(event);
        }

        @Override
        public boolean keyPressed(final @NonNull KeyEvent event) {
            super.keyPressed(event);
            boolean pressed = editBox.keyPressed(event);
            if (pressed) this.parent.updateEntries(this.editBox.getValue());
            return pressed;
        }

        @Override
        public boolean capturesInput() {
            return this.editBox.capturesInput();
        }

        @Override
        public boolean keyReleased(final @NonNull KeyEvent event) {
            super.keyReleased(event);
            return this.editBox.keyReleased(event);
        }

        @Override
        public boolean charTyped(final @NonNull CharacterEvent event) {
            super.charTyped(event);
            boolean pressed = this.editBox.charTyped(event);
            if (pressed) this.parent.updateEntries(this.editBox.getValue());
            return pressed;
        }

    }

    private record UpdateBabyCheckbox(EntityType<?> entityType, Config config) implements Checkbox.OnValueChange {

        @Override
        public void onValueChange(@NonNull Checkbox checkbox, boolean value) {
            if (value) config.enableEntity(this.entityType);
            else config.disableEntity(this.entityType);
        }
    }

    private record UpdateOptionCheckbox(String optionKey, Config config) implements Checkbox.OnValueChange {

        @Override
        public void onValueChange(@NonNull Checkbox checkbox, boolean value) {
            config.setOptionValue(optionKey, value);
        }
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parentScreen);
    }

    private class BabyMobListTab extends GridLayoutTab {

        private final OptionsList entityList;

        private BabyMobListTab(Config.Category category, boolean includeSearchBox) {
            this.entityList = createBabyCheckboxes(category, includeSearchBox);
            this.layout.addChild(this.entityList, 0, 0);
        }

        @Override
        public void doLayout(final @NonNull ScreenRectangle screenRectangle) {
            super.doLayout(screenRectangle);
            this.entityList.mouseScrolled(0, 0, 0, 0);
            this.entityList.children().forEach(EntityListEntry::updatePosition);
        }

    }

    private class OptionListTab extends GridLayoutTab {

        private final OptionsList list;

        private OptionListTab(List<String> options) {
            this.list = createOptionsCheckboxes(options);
            this.layout.addChild(this.list, 0, 0);
        }

        @Override
        public void doLayout(final @NonNull ScreenRectangle screenRectangle) {
            super.doLayout(screenRectangle);
            this.list.mouseScrolled(0, 0, 0, 0);
            this.list.children().forEach(EntityListEntry::updatePosition);
        }

    }



}
