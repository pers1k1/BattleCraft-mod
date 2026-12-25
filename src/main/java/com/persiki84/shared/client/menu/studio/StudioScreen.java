package com.persiki84.shared.client.menu.studio;

import com.persiki84.shared.client.menu.GlassScreen;
import com.persiki84.shared.client.menu.MenuCommands;
import com.persiki84.shared.client.menu.MenuData;
import com.persiki84.shared.client.menu.MenuFeedback;
import com.persiki84.shared.client.menu.MenuLayer;
import com.persiki84.shared.client.menu.MenuRow;
import com.persiki84.shared.client.menu.PaletteStack;
import com.persiki84.shared.client.menu.PaletteWindow;
import com.persiki84.shared.client.menu.SearchField;
import com.persiki84.shared.client.menu.TickerLine;
import com.persiki84.shared.client.menu.pick.ItemShelf;
import com.persiki84.shared.client.ui.Smooth;
import com.persiki84.shared.client.ui.UiAccent;
import com.persiki84.shared.client.ui.UiAnim;
import com.persiki84.shared.client.ui.UiButton;
import com.persiki84.shared.client.ui.UiCover;
import com.persiki84.shared.client.ui.UiFrame;
import com.persiki84.shared.client.ui.UiGlass;
import com.persiki84.shared.client.ui.UiMetrics;
import com.persiki84.shared.client.ui.UiRender;
import com.persiki84.shared.client.ui.UiRestFrame;
import com.persiki84.shared.client.ui.UiTheme;
import com.persiki84.shared.client.ui.UiTitle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.IntConsumer;

// WHY: одна раскладка на все редакторы разделов: слева что правим, в центре как это выглядит, справа
// WHY: все свойства выбранного разом. Виджеты создаются один раз и переставляются: состояние анимаций
// WHY: живёт в самом виджете, и пересоздание на каждый снимок обрывало бы любой переход
public abstract class StudioScreen extends GlassScreen {
    protected static final int NAV_WIDTH = 132;
    protected static final int CANVAS_WIDTH = 322;
    protected static final int INSPECTOR_WIDTH = 240;
    protected static final int GAP = 8;
    protected static final int ROW = 22;
    protected static final int ROW_GAP = 4;
    protected static final int CONTROL = 16;
    protected static final int HEADER_ROW = 20;
    protected static final int HEADER_BUTTON = 108;

    private static final int HEADER = 76;
    private static final int PANEL_LIMIT = 340;
    private static final int TITLE_TOP = 12;
    private static final int STATS_WIDTH = 236;
    private static final int SEARCH_WIDTH = 156;
    private static final float RADIUS = 9.0f;
    private static final float FIT_MARGIN = 10.0f;
    private static final float LINE_SCALE = 0.72f;
    private static final int COMMIT_TICKS = 6;
    private static final int SETTLE_TICKS = 40;
    // WHY: сервер отвечает на запрос снимка не чаще раза в 3 тика, и запрос сразу после планового
    // WHY: опроса глотался: правка доезжала до экрана через секунду. Повторный запрос через 4 тика
    // WHY: проходит мимо сторожа всегда
    private static final int FOLLOW_UP_TICKS = 4;
    private static final long ARM_MILLIS = 3000L;
    private static final int DRAG_START = 4;
    private static final float ART_SPEED = 11.0f;
    private static final float ART_SLIDE = 12.0f;
    private static final float CARRIED_SCALE = 1.5f;
    private static final float PICK_CARD = 26.0f;
    private static final float PICK_GROW = 0.12f;
    private static final float PICK_RADIUS = 6.0f;
    private static final float PICK_LIFT_SPEED = 14.0f;
    private static final int SHELF_HINT = 14;
    private static final int BULK_ART = 32;
    private static final long DOUBLE_CLICK_MS = 400L;

    protected final StudioNav nav = new StudioNav();
    protected final StudioGrid grid = new StudioGrid();
    private final TickerLine statsLine = new TickerLine(0.5f);
    protected final StudioStack inspector = new StudioStack();
    protected final StudioStack canvas = new StudioStack();
    protected final StudioShelf shelf = new StudioShelf(this::layout);
    protected final StudioMenu contextMenu = new StudioMenu();
    protected final StudioMarks marks = new StudioMarks();
    private final PaletteStack palettes = new PaletteStack();
    private final Map<String, UiButton> bulkButtons = new HashMap<>();
    private final Map<UiButton, StudioMenu.Action> bulkActionsByButton = new IdentityHashMap<>();
    private final Map<String, String> due = new LinkedHashMap<>();
    private final Smooth artShown = new Smooth(0.0f, ART_SPEED);
    private final Smooth pickLift = new Smooth(0.0f, PICK_LIFT_SPEED);
    private Screen parent;
    protected int ticks;
    private int commitAt = -1;
    private int pendingSince = -1;
    private int followUpAt = -1;
    private String armedKey;
    private long armedAt;
    private Object shownStamp;
    private Object artSubject;
    private StudioNav.Node pressNode;
    private int pressTile = -1;
    private ItemShelf.Pick pressPick;
    private boolean carryingNode;
    private boolean carryingTile;
    private boolean carryingPick;
    private double pressX;
    private double pressY;
    private double pointerX;
    private double pointerY;
    private boolean banding;
    private boolean bandMoved;
    private boolean pressedMarked;
    private boolean pressedPainted;
    private int lastTilePress = -1;
    private long lastTilePressAt;

    protected StudioScreen(Component title, Screen parent) {
        super(title);
        this.parent = parent;
        grid.mark(marks.bits());
        grid.keys(this::tickerKey);
    }

    public void returnTo(Screen screen) {
        parent = screen;
    }

    protected abstract String menuId();

    protected abstract List<StudioNav.Node> nodes();

    protected abstract String selectedNode();

    protected abstract void selectNode(StudioNav.Node node);

    protected abstract Component stats();

    protected abstract List<UiButton> headerButtons();

    protected abstract Object inspectorSubject();

    protected abstract void buildInspector(StudioStack stack, int x, int width);

    protected abstract Object stamp();

    protected int artHeight() {
        return 0;
    }

    protected void renderArt(GuiGraphics graphics, float left, float top, float width, float appear,
                             int mouseX, int mouseY) {
    }

    protected boolean pressArt(double mouseX, double mouseY) {
        return false;
    }

    protected boolean dragArt(double dragX, double dragY) {
        return false;
    }

    protected void releaseArt() {
    }

    protected boolean scrollArt(double mouseX, double mouseY, double amount) {
        return false;
    }

    protected boolean gridCanvas() {
        return true;
    }

    protected List<? extends StudioTile> tiles() {
        return List.of();
    }

    protected int selectedTile() {
        return -1;
    }

    protected void selectTile(int index) {
    }

    protected boolean tilesMovable() {
        return false;
    }

    protected void moveTile(int from, int to) {
    }

    protected boolean acceptsTile(StudioNav.Node node, int tile) {
        return false;
    }

    protected void dropTile(StudioNav.Node node, int tile) {
    }

    protected StudioNav.Drop navRule(StudioNav.Node carried, StudioNav.Node over) {
        return StudioNav.Drop.NONE;
    }

    protected void navMoved(StudioNav.Node carried, StudioNav.Node target, StudioNav.Drop drop) {
    }

    protected void buildCanvas(StudioStack stack, int x, int width) {
    }

    protected boolean shelfOpen() {
        return false;
    }

    protected void addPick(ItemShelf.Pick pick, int slot) {
    }

    protected Component emptyCanvas() {
        return Component.translatable("studio.empty");
    }

    protected Component shelfHint() {
        return Component.translatable("studio.shelf.hint");
    }

    protected void deleteSelected() {
    }

    protected boolean submit() {
        return dropFocus();
    }

    protected boolean modalOpen() {
        return false;
    }

    protected boolean modalClick(double mouseX, double mouseY, int button) {
        return false;
    }

    protected void closeModal() {
    }

    protected void renderModal(GuiGraphics graphics, float centerX, float centerY, int mouseX, int mouseY) {
    }

    protected ItemStack modalHovered(double mouseX, double mouseY) {
        return ItemStack.EMPTY;
    }

    protected void renderCanvasOverlay(GuiGraphics graphics, int mouseX, int mouseY) {
    }

    protected boolean paintsCanvas() {
        return false;
    }

    protected void renderPainted(GuiGraphics graphics, float left, float top, float width, float height,
                                 int mouseX, int mouseY) {
    }

    protected boolean pressPainted(double mouseX, double mouseY) {
        return false;
    }

    protected void dragPainted(double mouseX, double mouseY, double dragX, double dragY) {
    }

    protected void releasePainted(double mouseX, double mouseY) {
    }

    protected void scrollPainted(double mouseX, double mouseY, double amount) {
    }

    protected List<StudioMenu.Action> paintedActions(double mouseX, double mouseY) {
        return List.of();
    }

    protected boolean overCanvas(double mouseX, double mouseY) {
        return mouseX >= canvasLeft() && mouseX < canvasLeft() + canvasWidth()
                && mouseY >= contentTop() && mouseY < panelBottom();
    }

    protected void palette(String owner, PaletteWindow.Kind kind, Component title, int color,
                           IntConsumer apply, Runnable clear) {
        palettes.toggle(this.width, this.height, owner, kind, title, color, apply, clear);
    }

    protected void activateTile(int index) {
    }

    protected List<StudioMenu.Action> tileActions(int index) {
        return List.of();
    }

    protected List<StudioMenu.Action> nodeActions(StudioNav.Node node) {
        return List.of();
    }

    protected List<StudioMenu.Action> canvasActions() {
        return List.of();
    }

    protected String tileKey(int index) {
        return null;
    }

    // WHY: число на плитке держится за вещь. Обычно это ключ отметки, но где ключ отметки это номер
    // WHY: (записи лута), экран отдаёт null, и сетка узнаёт вещь по имени и порядку среди одноимённых
    protected String tickerKey(int index) {
        return tileKey(index);
    }

    protected List<StudioMenu.Action> bulkActions(List<Integer> indices) {
        return List.of();
    }

    protected void buildBulk(StudioStack stack, int x, int width, List<Integer> indices) {
    }

    protected void dropTiles(StudioNav.Node node, List<Integer> indices) {
    }

    protected void deleteMarked(List<Integer> indices) {
    }

    private boolean multiSelect() {
        return gridCanvas() && !tiles().isEmpty() && tileKey(0) != null;
    }

    protected boolean bulk() {
        return marks.group() && !shelfOpen();
    }

    protected void clearMarks() {
        if (marks.size() == 0) return;
        marks.clear();
        layout();
    }

    // WHY: действия над группой в колонке справа те же, что в меню по правой кнопке: один список,
    // WHY: два входа. Кнопки живут по подписи и переживают пересборку, иначе обрывался бы их переход
    private void placeBulkButtons(int x, int width) {
        List<StudioMenu.Action> actions = bulkActions(marks.indices());
        int half = (width - ROW_GAP) / 2;
        for (int index = 0; index < actions.size(); index++) {
            StudioMenu.Action action = actions.get(index);
            UiButton button = bulkButton(action);
            button.active = action.enabled();
            button.setWidth(index % 2 == 0 && index == actions.size() - 1 ? width : half);
            if (index % 2 == 0) {
                inspector.add(button, x, index == 0 ? ROW_GAP * 2 : 0);
            } else {
                inspector.beside(button, x + half + ROW_GAP);
            }
        }
    }

    private UiButton bulkButton(StudioMenu.Action action) {
        String key = action.label().getString();
        UiButton button = bulkButtons.computeIfAbsent(key, unused ->
                new UiButton(0, 0, 10, CONTROL, action.label(), pressed -> pressBulk(pressed)));
        bulkActionsByButton.put(button, action);
        button.setMessage(armed("bulk:" + key) ? Component.translatable("studio.menu.sure") : action.label());
        return button;
    }

    private void pressBulk(UiButton button) {
        StudioMenu.Action action = bulkActionsByButton.get(button);
        if (action == null || !action.enabled()) return;
        String key = "bulk:" + action.label().getString();
        if (action.confirm() && !confirm(key)) {
            button.setMessage(Component.translatable("studio.menu.sure"));
            return;
        }
        action.run().run();
    }

    private void refreshMarks() {
        marks.refresh(tiles().size(), this::tileKey);
    }

    // WHY: ширины колонок можно перераспределить: у редактора настроек главное справа строки, а не
    // WHY: витрина, и строкам нужна ширина под подпись и значение. Общая ширина студии при этом та же
    protected int canvasWidth() {
        return CANVAS_WIDTH;
    }

    protected int inspectorWidth() {
        return INSPECTOR_WIDTH;
    }

    // WHY: поиск живёт в шапке студии, слева от сводки: строка поиска не уезжает с прокруткой
    // WHY: колонок и видна, пока игрок смотрит на найденное. Отбор строк решает наследник
    protected SearchField search() {
        return null;
    }

    protected int contentWidth() {
        return NAV_WIDTH + canvasWidth() + inspectorWidth() + GAP * 2;
    }

    protected int contentLeft() {
        return (this.width - contentWidth()) / 2;
    }

    protected int contentTop() {
        return Math.max(HEADER, (this.height - panelHeight()) / 2);
    }

    protected int panelHeight() {
        return Math.min(this.height - HEADER - GAP * 2, PANEL_LIMIT);
    }

    protected int canvasLeft() {
        return contentLeft() + NAV_WIDTH + GAP;
    }

    protected int inspectorLeft() {
        return canvasLeft() + canvasWidth() + GAP;
    }

    protected int inspectorRowsLeft() {
        return inspectorLeft() + (int) UiMetrics.PAD;
    }

    protected int inspectorRowsWidth() {
        return inspectorWidth() - (int) UiMetrics.PAD * 2;
    }

    protected int canvasRowsLeft() {
        return canvasLeft() + (int) UiMetrics.PAD_WIDE;
    }

    protected int canvasRowsWidth() {
        return canvasWidth() - (int) UiMetrics.PAD_WIDE * 2;
    }

    protected int headerTop() {
        return contentTop() - HEADER_ROW - GAP;
    }

    private int headerLeft() {
        int buttons = headerButtons().size();
        return (this.width - (searchRoom() + STATS_WIDTH + buttons * (HEADER_BUTTON + GAP))) / 2;
    }

    private int searchRoom() {
        return search() == null ? 0 : SEARCH_WIDTH + GAP;
    }

    private int statsLeft() {
        return headerLeft() + searchRoom();
    }

    protected int panelBottom() {
        return contentTop() + panelHeight();
    }

    @Override
    protected float revealTop() {
        return contentTop();
    }

    @Override
    protected float revealSpan() {
        return panelHeight();
    }

    @Override
    protected float contentScale() {
        float needed = contentWidth() + FIT_MARGIN * 2.0f;
        return needed <= this.width ? 1.0f : this.width / needed;
    }

    @Override
    protected void init() {
        layout();
    }

    @Override
    protected void closing() {
        flushCommits();
        if (parent == null) {
            super.closing();
            return;
        }
        if (parent instanceof GlassScreen glass) glass.reenter();
        Minecraft.getInstance().setScreen(parent);
    }

    protected void send(String command) {
        MenuCommands.run(command, menuId());
        pendingSince = ticks;
        followUpAt = ticks + FOLLOW_UP_TICKS;
    }

    // WHY: пачка правок уходит подряд с одним запросом снимка в конце: команды и запрос сервер
    // WHY: разбирает по порядку, а запрос после каждой команды получал ответ только на первую
    protected void sendBatch(List<String> commands) {
        List<String> fitting = new ArrayList<>(commands.size());
        for (String command : commands) {
            if (MenuCommands.fits(command)) fitting.add(command);
        }
        if (fitting.isEmpty()) return;
        for (int index = 0; index < fitting.size() - 1; index++) {
            MenuCommands.run(fitting.get(index));
        }
        send(fitting.get(fitting.size() - 1));
    }

    // WHY: число уходит на сервер после паузы в наборе: удержание стрелки шагает десятки раз
    // WHY: в секунду, и каждая команда писала бы файл на диск и рассылала снимок всем
    protected void commitLater(String key, String command) {
        due.put(key, command);
        commitAt = ticks + COMMIT_TICKS;
    }

    protected boolean committing(String key) {
        return due.containsKey(key);
    }

    protected void flushCommits() {
        sendBatch(new ArrayList<>(due.values()));
        due.clear();
        commitAt = -1;
    }

    // WHY: необратимое удаление идёт вторым нажатием в течение трёх секунд, подпись кнопки
    // WHY: успевает смениться на «Точно?», и случайный щелчок ничего не теряет
    protected boolean confirm(String key) {
        long now = System.currentTimeMillis();
        if (key.equals(armedKey) && now - armedAt < ARM_MILLIS) {
            armedKey = null;
            return true;
        }
        armedKey = key;
        armedAt = now;
        return false;
    }

    protected boolean armed(String key) {
        return key.equals(armedKey) && System.currentTimeMillis() - armedAt < ARM_MILLIS;
    }

    protected final void layout() {
        GuiEventListener focus = getFocused();
        boolean typing = focus instanceof MenuRow row && row.capturing() || focus instanceof EditBox;
        clearWidgets();
        placeHeader();
        placeInspector();
        if (!gridCanvas() && !paintsCanvas()) placeCanvas();
        if (typing && children().contains(focus)) setFocused(focus);
    }

    private void placeHeader() {
        placeSearch();
        int x = statsLeft() + STATS_WIDTH + GAP;
        for (UiButton button : headerButtons()) {
            button.setWidth(HEADER_BUTTON);
            button.setPosition(x, headerTop());
            addRenderableWidget(button);
            x += HEADER_BUTTON + GAP;
        }
    }

    private void placeSearch() {
        SearchField field = search();
        if (field == null) return;
        field.place(headerLeft(), headerTop() + (HEADER_ROW - SearchField.HEIGHT) / 2, SEARCH_WIDTH);
        addWidget(field.box());
    }

    private void placeInspector() {
        int top = contentTop() + (int) UiMetrics.PAD + (bulk() ? BULK_ART : artHeight());
        int bottom = panelBottom() - (int) UiMetrics.PAD;
        if (shelfOpen()) {
            placeShelf(top);
            return;
        }
        inspector.begin(top, bottom, ROW_GAP, bulk() ? "bulk" : inspectorSubject());
        if (bulk()) {
            buildBulk(inspector, inspectorRowsLeft(), inspectorRowsWidth(), marks.indices());
            placeBulkButtons(inspectorRowsLeft(), inspectorRowsWidth());
        } else {
            buildInspector(inspector, inspectorRowsLeft(), inspectorRowsWidth());
        }
        inspector.end();
        for (AbstractWidget widget : inspector.placed()) {
            addRenderableWidget(widget);
        }
    }

    private void placeShelf(int top) {
        inspector.begin(top, top, ROW_GAP, shelf);
        buildInspector(inspector, inspectorRowsLeft(), inspectorRowsWidth());
        inspector.end();
        for (AbstractWidget widget : inspector.placed()) {
            addRenderableWidget(widget);
        }
        for (AbstractWidget widget : shelf.place(inspectorRowsLeft(), inspector.cursor(), inspectorRowsWidth())) {
            addRenderableWidget(widget);
        }
        if (shelf.searching()) addWidget(shelf.searchBox());
    }

    private void placeCanvas() {
        int top = contentTop() + (int) UiMetrics.PAD_WIDE;
        canvas.begin(top, panelBottom() - (int) UiMetrics.PAD_WIDE, ROW_GAP, selectedNode());
        buildCanvas(canvas, canvasRowsLeft(), canvasRowsWidth());
        canvas.end();
        for (AbstractWidget widget : canvas.placed()) {
            addRenderableWidget(widget);
        }
    }

    @Override
    public void tick() {
        ticks++;
        if (commitAt >= 0 && ticks >= commitAt && !typingRow()) flushCommits();
        if (followUpAt >= 0 && ticks >= followUpAt) {
            followUpAt = -1;
            MenuData.invalidate(menuId());
            MenuData.request(menuId());
        }
        if (pendingSince >= 0 && ticks - pendingSince > SETTLE_TICKS) {
            pendingSince = -1;
            grid.settle();
        }
        Object stamp = stamp();
        if (Objects.equals(stamp, shownStamp) || busy()) return;

        shownStamp = stamp;
        pendingSince = -1;
        grid.commit();
        refreshed();
        refreshMarks();
        layout();
    }

    protected void refreshed() {
    }

    private boolean busy() {
        return isDragging() || pressedPainted || carryingNode || carryingTile || carryingPick || typingRow() || shelf.typing();
    }

    protected boolean typingRow() {
        GuiEventListener focus = getFocused();
        return focus instanceof MenuRow row && row.capturing();
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        pointerX = mouseX;
        pointerY = mouseY;
        UiTitle.render(graphics, this.font, getTitle(), this.width / 2.0f, TITLE_TOP, 1.0f, 0.0f, UiAccent.text());
        renderStats(graphics);
        renderSearch(graphics, mouseX, mouseY, partialTick);
        renderWindows(graphics);
        nav.place(contentLeft(), contentTop(), NAV_WIDTH, panelHeight());
        nav.render(graphics, nodes(), selectedNode(), mouseX, mouseY);
        renderCanvasArea(graphics, mouseX, mouseY);
        renderInspectorArea(graphics, mouseX, mouseY);
        inspector.glide();
        canvas.glide();
        boolean dragging = carryingNode || carryingPick || carryingTile;
        renderWidgets(graphics, dragging ? -1 : mouseX, dragging ? -1 : mouseY, partialTick);
        inspector.renderHints(graphics, inspectorLeft() + inspectorWidth() / 2.0f);
        renderCanvasOverlay(graphics, mouseX, mouseY);
        coverContent(graphics);
        MenuLayer.flatten(graphics);
        renderLifted(graphics);
        if (modalOpen()) renderModal(graphics, this.width / 2.0f, contentTop() + panelHeight() / 2.0f, mouseX, mouseY);
        contextMenu.render(graphics, mouseX, mouseY);
        MenuFeedback.render(graphics, this.width / 2.0f, panelBottom() + GAP);
        renderTooltip(graphics, mouseX, mouseY);
    }

    private void renderSearch(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        SearchField field = search();
        if (field != null) field.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderStats(GuiGraphics graphics) {
        float left = statsLeft();
        UiGlass.panel(graphics, left, headerTop(), STATS_WIDTH, HEADER_ROW, UiMetrics.radius(HEADER_ROW), 1.0f);
        statsLine.box(graphics, this.font, stats(), left + UiMetrics.PAD_WIDE, headerTop(), HEADER_ROW,
                STATS_WIDTH - UiMetrics.PAD_WIDE * 2.0f, 0.8f, UiAccent.text());
    }

    private void renderWindows(GuiGraphics graphics) {
        int top = contentTop();
        int height = panelHeight();
        UiGlass.window(graphics, contentLeft(), top, NAV_WIDTH, height, RADIUS, 1.0f);
        UiGlass.window(graphics, canvasLeft(), top, canvasWidth(), height, RADIUS, 1.0f);
        UiGlass.window(graphics, inspectorLeft(), top, inspectorWidth(), height, RADIUS, 1.0f);
        UiGlass.layer(graphics);
    }

    private void renderCanvasArea(GuiGraphics graphics, int mouseX, int mouseY) {
        if (paintsCanvas()) {
            renderPainted(graphics, canvasLeft(), contentTop(), canvasWidth(), panelHeight(), mouseX, mouseY);
            return;
        }
        if (!gridCanvas()) {
            canvas.renderHints(graphics, canvasLeft() + canvasWidth() / 2.0f);
            return;
        }
        grid.place(canvasLeft(), contentTop() + UiMetrics.PAD, canvasWidth(), panelHeight() - UiMetrics.PAD * 2.0f);
        List<? extends StudioTile> tiles = tiles();
        if (tiles.isEmpty() && !carryingPick) {
            renderWrapped(graphics, emptyCanvas(), canvasLeft() + canvasWidth() / 2.0f,
                    contentTop() + panelHeight() / 2.0f, canvasWidth());
            return;
        }
        grid.render(graphics, tiles, selectedTile(), mouseX, mouseY);
    }

    private void renderInspectorArea(GuiGraphics graphics, int mouseX, int mouseY) {
        float left = inspectorLeft() + UiMetrics.PAD_WIDE;
        float width = inspectorWidth() - UiMetrics.PAD_WIDE * 2.0f;
        if (shelfOpen()) {
            renderShelf(graphics, mouseX, mouseY);
            return;
        }
        Object subject = bulk() ? "bulk" : inspectorSubject();
        if (subject == null ? artSubject != null : !subject.equals(artSubject)) {
            artSubject = subject;
            artShown.snap(0.0f);
        }
        float appear = UiAnim.easeOut(artShown.to(1.0f, UiFrame.delta()));
        UiRestFrame.shift(graphics, (1.0f - appear) * ART_SLIDE, 0.0f);
        try {
            if (bulk()) {
                renderBulkArt(graphics, left, contentTop() + UiMetrics.PAD_WIDE, width, appear);
            } else {
                renderArt(graphics, left, contentTop() + UiMetrics.PAD_WIDE, width, appear, mouseX, mouseY);
            }
        } finally {
            UiRestFrame.pop(graphics);
        }
    }

    private void renderBulkArt(GuiGraphics graphics, float left, float top, float width, float appear) {
        UiRender.textTrackedFit(graphics, this.font, Component.translatable("studio.bulk.count", marks.size()),
                left + width / 2.0f, top, 14.0f, width, 0.95f, 0.0f, UiTheme.alpha(UiAccent.text(), appear), false);
        UiRender.textTrackedFit(graphics, this.font, Component.translatable("studio.bulk.hint"), left + width / 2.0f,
                top + 16.0f, 10.0f, width, LINE_SCALE, 0.0f, UiTheme.alpha(UiAccent.textDim(), appear), false);
    }

    private void renderShelf(GuiGraphics graphics, int mouseX, int mouseY) {
        float left = inspectorLeft() + UiMetrics.PAD;
        float width = inspectorWidth() - UiMetrics.PAD * 2.0f;
        float bottom = panelBottom() - UiMetrics.PAD - SHELF_HINT;
        shelf.render(graphics, left, width, bottom, mouseX, mouseY);
        line(graphics, shelfHint(), left, width, bottom + 2.0f);
    }

    protected void line(GuiGraphics graphics, Component text, float left, float width, float y) {
        UiRender.textTrackedFit(graphics, this.font, text, left + width / 2.0f, y, 10.0f, width, LINE_SCALE, 0.0f,
                UiAccent.textDim(), false);
    }

    protected void renderWrapped(GuiGraphics graphics, Component text, float centerX, float centerY, float width) {
        List<FormattedCharSequence> lines = UiRender.split(graphics, this.font, text, LINE_SCALE,
                (int) ((width - UiMetrics.PAD_WIDE * 2.0f) / LINE_SCALE));
        float step = this.font.lineHeight * LINE_SCALE + UiMetrics.GAP;
        float y = centerY - lines.size() * step / 2.0f;
        for (FormattedCharSequence sequence : lines) {
            UiRender.textCentered(graphics, this.font, Component.literal(UiRender.flatten(sequence)), centerX, y,
                    LINE_SCALE, UiAccent.textDim(), false);
            y += step;
        }
    }

    // WHY: значки предметов, модели и строки окон легли после снимка подложки, а учёт покрытия знает
    // WHY: только стекло. Окна помечаются занятыми целиком: всплывающее стекло над ними (меню по ПКМ,
    // WHY: тост) переснимает подложку и преломляет предметы, а над пустым миром пересъёмки нет
    private void coverContent(GuiGraphics graphics) {
        UiCover.add(graphics.pose().last().pose(), contentLeft(), contentTop(), contentWidth(), panelHeight());
    }

    // WHY: всё поднятое (плитка, строка раздела, предмет с полки) рисуется последним слоем, поверх окон
    // WHY: и вне их ножниц, а перед ним интерфейс переснимается: иначе стекло поднятого преломляло бы
    // WHY: один мир под окнами
    private void renderLifted(GuiGraphics graphics) {
        boolean picking = carryingPick && pressPick != null;
        boolean tiles = gridCanvas() && grid.lifting();
        if (!picking && !tiles && !nav.lifting()) return;

        UiGlass.liftedLayer(graphics);
        nav.renderLifted(graphics);
        if (tiles) grid.renderLifted(graphics, tiles());
        if (picking) renderCarriedPick(graphics);
    }

    private void renderCarriedPick(GuiGraphics graphics) {
        float lift = pickLift.to(1.0f, UiFrame.delta());
        float size = PICK_CARD * (1.0f + PICK_GROW * lift);
        float x = (float) pointerX - size / 2.0f;
        float y = (float) pointerY - size / 2.0f;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0f, 0.0f, 200.0f);
        try {
            UiGlass.hush(graphics, x, y + 2.0f * lift, size, size, PICK_RADIUS, 0.5f * lift);
            UiGlass.raised(graphics, x, y, size, size, PICK_RADIUS, 0.92f + 0.08f * lift, 0.6f * lift, lift);
            graphics.pose().translate((float) pointerX - 8.0f * CARRIED_SCALE, (float) pointerY - 8.0f * CARRIED_SCALE, 0.0f);
            graphics.pose().scale(CARRIED_SCALE, CARRIED_SCALE, 1.0f);
            graphics.renderItem(pressPick.stack(), 0, 0);
        } finally {
            graphics.pose().popPose();
        }
    }

    private void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (carryingTile || carryingPick || carryingNode || contextMenu.showing()) return;

        ItemStack stack = hoveredStack(mouseX, mouseY);
        if (stack.isEmpty()) return;

        graphics.pose().pushPose();
        graphics.pose().translate(0.0f, 0.0f, 400.0f);
        try {
            graphics.renderTooltip(this.font, stack, mouseX, mouseY);
        } finally {
            graphics.pose().popPose();
        }
    }

    // WHY: у плитки витрины подсказки по наведению нет: имя уже стоит на карточке, а ванильная
    // WHY: подсказка добавляла вторую подпись поверх неё, причём у плиток хаба, команд и игроков это
    // WHY: было имя значка (знамя, голова), а не самой вещи. Подсказка осталась у ячеек полки: там имени нет
    private ItemStack hoveredStack(int mouseX, int mouseY) {
        if (modalOpen()) return modalHovered(mouseX, mouseY);
        if (shelfOpen() && shelf.over(mouseX, mouseY)) return shelf.hovered(mouseX, mouseY);
        return ItemStack.EMPTY;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (leaving()) return true;
        if (palettes.mouseClicked(mouseX, mouseY)) return true;
        if (palettes.any()) setFocused(null);

        double x = localX(mouseX);
        double y = localY(mouseY);
        if (modalOpen()) {
            if (!modalClick(x, y, button)) closeModal();
            return true;
        }
        if (contextMenu.showing()) {
            if (contextMenu.click(x, y)) return true;
            contextMenu.close();
            if (button != 1) return true;
        }
        if (button == 1 && openContext(x, y)) return true;
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        if (!bulk() && pressArt(x, y)) return dropFocus();
        if (nav.over(x, y)) return dropFocus() && pressNav(x, y);
        if (gridCanvas() && grid.over(x, y)) return dropFocus() && pressGrid(x, y);
        if (shelfOpen() && shelf.over(x, y)) return dropFocus() && pressShelf(x, y);
        if (paintsCanvas() && overCanvas(x, y)) {
            dropFocus();
            pressedPainted = pressPainted(x, y);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    // WHY: правая кнопка сначала выбирает вещь, как левая, и только потом открывает меню: свойства
    // WHY: справа и строки меню говорят об одном и том же, и действие меню берёт выбранное
    private boolean openContext(double x, double y) {
        List<StudioMenu.Action> actions = contextActions(x, y);
        if (actions == null) return false;
        dropFocus();
        contextMenu.show(actions, x, y, this.width, this.height);
        return true;
    }

    private List<StudioMenu.Action> contextActions(double x, double y) {
        if (nav.over(x, y)) {
            StudioNav.Node node = nav.at(x, y);
            if (node == null) return List.of();
            if (!node.key().equals(selectedNode())) {
                flushCommits();
                marks.clear();
                selectNode(node);
                layout();
            }
            return nodeActions(node);
        }
        if (paintsCanvas() && overCanvas(x, y)) return paintedActions(x, y);
        if (!gridCanvas() || !grid.over(x, y)) return null;
        int index = grid.pick(x, y, tiles().size());
        if (index < 0) return canvasActions();
        if (bulk() && marks.has(index)) return bulkActions(marks.indices());
        marks.clear();
        if (index != selectedTile()) chooseTile(index);
        return tileActions(index);
    }

    // WHY: сетка и список рисуются мимо виджетов экрана, и щелчок по ним не снимал фокус с поля:
    // WHY: набор висел открытым, правка не уходила, а экран не обновлялся, считая, что идёт ввод
    private boolean dropFocus() {
        if (getFocused() != null) setFocused(null);
        return true;
    }

    private boolean pressNav(double x, double y) {
        StudioNav.Node node = nav.at(x, y);
        if (node == null) return true;

        pressNode = node;
        pressX = x;
        pressY = y;
        if (!node.key().equals(selectedNode())) {
            flushCommits();
            marks.clear();
            selectNode(node);
            layout();
        }
        return true;
    }

    // WHY: щелчок по пустому месту сетки снимает выбор: так справа открываются настройки раздела
    private boolean pressGrid(double x, double y) {
        int index = grid.pick(x, y, tiles().size());
        boolean multi = multiSelect();
        if (index < 0) return multi ? beginBand(x, y) : chooseNothing();
        if (multi && hasControlDown()) return toggleMark(index);
        if (multi && hasShiftDown() && selectedTile() >= 0) return markRange(selectedTile(), index);
        pressTile = index;
        pressX = x;
        pressY = y;
        pressedMarked = bulk() && marks.has(index);
        if (pressedMarked) return true;
        if (marks.size() > 0) clearMarks();
        if (index != selectedTile()) chooseTile(index);
        if (doubled(index)) activateTile(index);
        return true;
    }

    private boolean doubled(int index) {
        long now = System.currentTimeMillis();
        boolean doubled = index == lastTilePress && now - lastTilePressAt < DOUBLE_CLICK_MS;
        lastTilePress = doubled ? -1 : index;
        lastTilePressAt = now;
        return doubled;
    }

    private boolean chooseNothing() {
        if (selectedTile() >= 0) chooseTile(-1);
        return true;
    }

    // WHY: первая отметка с Ctrl забирает в выделение и ту плитку, что уже была выбрана: иначе
    // WHY: выбранное одиночным щелчком выпадало из группы, хотя подсвечено как выбранное
    private boolean toggleMark(int index) {
        if (marks.size() == 0 && selectedTile() >= 0 && selectedTile() != index) marks.add(tileKey(selectedTile()));
        marks.toggle(tileKey(index));
        refreshMarks();
        if (marks.has(index)) selectTile(index);
        layout();
        return true;
    }

    private boolean markRange(int from, int to) {
        for (int index = Math.min(from, to); index <= Math.max(from, to); index++) {
            marks.add(tileKey(index));
        }
        refreshMarks();
        layout();
        return true;
    }

    private boolean beginBand(double x, double y) {
        banding = true;
        bandMoved = false;
        pressX = x;
        pressY = y;
        marks.beginBand(hasControlDown());
        return true;
    }

    private boolean dragBand(double x, double y) {
        bandMoved = bandMoved || moved(x, y);
        if (!bandMoved) return true;
        grid.band(pressX, pressY, x, y);
        grid.collect(tiles().size(), marks.collected());
        marks.applyBand(this::tileKey);
        refreshMarks();
        return true;
    }

    private void releaseBand() {
        banding = false;
        grid.endBand();
        if (!bandMoved) {
            marks.clear();
            chooseNothing();
            layout();
            return;
        }
        if (marks.size() == 1) {
            int only = marks.first();
            marks.clear();
            chooseTile(only);
            return;
        }
        layout();
    }

    protected void chooseTile(int index) {
        flushCommits();
        selectTile(index);
        layout();
    }

    private boolean pressShelf(double x, double y) {
        ItemShelf.Pick pick = shelf.pick(x, y);
        if (pick != null && shelf.doubled(pick)) {
            flushCommits();
            addPick(pick, -1);
            return true;
        }
        pressPick = pick;
        pressX = x;
        pressY = y;
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (leaving()) return true;
        if (palettes.mouseDragged(mouseX, mouseY)) return true;

        double x = localX(mouseX);
        double y = localY(mouseY);
        if (dragArt(dragX, dragY)) return true;
        if (pressedPainted) {
            float scale = contentScale();
            dragPainted(x, y, dragX / scale, dragY / scale);
            return true;
        }
        if (banding) return dragBand(x, y);
        if (pressNode != null) return dragNode(x, y);
        if (pressTile >= 0) return dragTile(x, y);
        if (pressPick != null) return dragPick(x, y);
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    private boolean dragNode(double x, double y) {
        if (!carryingNode && pressNode.movable() && moved(x, y)) {
            carryingNode = true;
            nav.carry(pressNode, y);
        }
        if (carryingNode) nav.carryTo(x, y, this::navRule);
        return true;
    }

    private boolean dragTile(double x, double y) {
        if (!carryingTile && moved(x, y)) {
            carryingTile = true;
            grid.group(pressedMarked ? marks.size() : 0);
            grid.carry(pressTile, x, y);
        }
        if (!carryingTile) return true;

        grid.carryTo(x, y, tiles().size(), tilesMovable() && !pressedMarked);
        int carried = pressTile;
        nav.hoverDrop(x, y, node -> acceptsTile(node, carried));
        return true;
    }

    private boolean dragPick(double x, double y) {
        if (!carryingPick && moved(x, y)) pickLift.snap(0.0f);
        carryingPick = carryingPick || moved(x, y);
        if (carryingPick && gridCanvas()) grid.openGap(x, y, tiles().size());
        return true;
    }

    private boolean moved(double x, double y) {
        return Math.abs(x - pressX) > DRAG_START || Math.abs(y - pressY) > DRAG_START;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (palettes.mouseReleased()) return true;
        releaseArt();
        double x = localX(mouseX);
        double y = localY(mouseY);
        if (pressedPainted) {
            pressedPainted = false;
            releasePainted(x, y);
        }
        if (carryingNode) releaseNode();
        if (carryingTile) releaseTile();
        if (banding) releaseBand();
        if (pressedMarked && !carryingTile && pressTile >= 0) singleOut(pressTile);
        if (pressPick != null) releasePick(x, y);
        pressedMarked = false;
        grid.group(0);
        pressNode = null;
        pressTile = -1;
        pressPick = null;
        carryingNode = false;
        carryingTile = false;
        carryingPick = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void releaseNode() {
        StudioNav.Node carried = nav.carried();
        StudioNav.Node target = nav.target();
        StudioNav.Drop drop = nav.drop();
        nav.release();
        if (target == null || drop == StudioNav.Drop.NONE) return;
        flushCommits();
        navMoved(carried, target, drop);
    }

    // WHY: щелчок без переноса по плитке из группы оставляет выбранной только её: так из выделения
    // WHY: выходят тем же жестом, каким выбирают одну вещь
    private void singleOut(int index) {
        marks.clear();
        chooseTile(index);
    }

    private void releaseTile() {
        String dropKey = nav.dropKey();
        nav.clearDrop();
        int[] move = grid.drop();
        if (dropKey != null && pressedMarked) {
            List<Integer> group = marks.indices();
            depart(dropKey, move[0], group);
            flushCommits();
            marks.clear();
            dropTiles(nodeByKey(dropKey), group);
            layout();
            return;
        }
        if (dropKey != null) {
            depart(dropKey, move[0], List.of(move[0]));
            flushCommits();
            dropTile(nodeByKey(dropKey), move[0]);
            return;
        }
        if (pressedMarked) {
            grid.settle();
            return;
        }
        if (!tilesMovable() || move[0] < 0 || move[0] == move[1]) {
            grid.settle();
            return;
        }
        flushCommits();
        moveTile(move[0], move[1]);
    }

    // WHY: брошенные в раздел плитки улетают в его строку, а числа обоих разделов меняются сразу
    private void depart(String key, int lead, List<Integer> moved) {
        List<? extends StudioTile> shown = tiles();
        grid.settle();
        float[] anchor = nav.anchor(key);
        float toX = anchor == null ? (float) pointerX : anchor[0];
        float toY = anchor == null ? (float) pointerY : anchor[1];
        if (lead >= 0 && lead < shown.size()) grid.depart(shown.get(lead), moved, toX, toY);
        nav.nudge(selectedNode(), -moved.size());
        nav.nudge(key, moved.size());
    }

    private StudioNav.Node nodeByKey(String key) {
        for (StudioNav.Node node : nodes()) {
            if (node.key().equals(key)) return node;
        }
        return null;
    }

    private void releasePick(double x, double y) {
        grid.closeGap();
        if (!carryingPick) return;
        if (!gridCanvas() || !grid.over(x, y)) return;

        flushCommits();
        addPick(pressPick, grid.slotAt(x, y, tiles().size()));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (leaving() || modalOpen() || inputCaptured()) return true;
        contextMenu.close();

        double x = localX(mouseX);
        double y = localY(mouseY);
        int step = amount > 0 ? -1 : 1;
        if (nav.over(x, y)) {
            nav.scrollBy(step);
        } else if (paintsCanvas() && overCanvas(x, y)) {
            scrollPainted(x, y, amount);
        } else if (gridCanvas() && grid.over(x, y)) {
            grid.scrollBy(step, tiles().size());
        } else if (!gridCanvas() && canvas.covers(x, y, canvasLeft(), canvasWidth())) {
            if (canvas.scrollBy(amount)) layout();
        } else if (shelfOpen() && shelf.over(x, y)) {
            shelf.scrollBy(step);
        } else if ((bulk() || !scrollArt(x, y, amount)) && inspector.covers(x, y, inspectorLeft(), inspectorWidth())) {
            if (inspector.scrollBy(amount)) layout();
        }
        return true;
    }

    private boolean markAll() {
        for (int index = 0; index < tiles().size(); index++) {
            marks.add(tileKey(index));
        }
        refreshMarks();
        layout();
        return true;
    }

    private void deleteChosen() {
        if (!bulk()) {
            deleteSelected();
            return;
        }
        flushCommits();
        List<Integer> group = marks.indices();
        marks.clear();
        deleteMarked(group);
        layout();
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (palettes.keyPressed(key)) return true;
        if (key == GLFW.GLFW_KEY_ESCAPE && contextMenu.showing()) {
            contextMenu.close();
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE && modalOpen()) {
            closeModal();
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE && clearSearch()) return true;
        boolean typing = typingRow() || shelf.typing() || getFocused() instanceof EditBox;
        if (key == GLFW.GLFW_KEY_ESCAPE && marks.size() > 0) {
            clearMarks();
            return true;
        }
        if (!typing && isSelectAll(key) && multiSelect()) return markAll();
        if (key == GLFW.GLFW_KEY_DELETE && !typing) {
            deleteChosen();
            return true;
        }
        if ((key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) && typing && submit()) return true;
        return super.keyPressed(key, scan, modifiers);
    }

    // WHY: Escape сначала снимает поиск, а не закрывает студию: строка, в которой печатают число или
    // WHY: клавишу, ловит его сама, поэтому поиск перехватывает только вне таких строк
    private boolean clearSearch() {
        SearchField field = search();
        if (field == null || field.query().isEmpty() || typingRow()) return false;
        field.clear();
        return true;
    }

    @Override
    public boolean charTyped(char symbol, int modifiers) {
        if (palettes.charTyped(symbol)) return true;
        return super.charTyped(symbol, modifiers);
    }

    @Override
    protected void renderOverlay(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        palettes.render(graphics, this.width, this.height, mouseX, mouseY);
    }

    @Override
    protected boolean inputCaptured() {
        return palettes.covering(cursorX(), cursorY());
    }
}
