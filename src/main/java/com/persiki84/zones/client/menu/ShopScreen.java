package com.persiki84.zones.client.menu;

import com.persiki84.battlecraft.client.bases.ClientBases;
import com.persiki84.battlecraft.client.bases.TravelScreen;
import com.persiki84.capturepoints.client.ClientTreasury;
import com.persiki84.capturepoints.network.TreasuryTakePacket;
import com.persiki84.sellmod.client.ClientSellData;
import com.persiki84.sellmod.client.CurrencyIcon;
import com.persiki84.sellmod.client.MoneyText;
import com.persiki84.sellmod.client.TransferScreen;
import com.persiki84.shared.client.menu.GlassScreen;
import com.persiki84.shared.client.menu.MenuFeedback;
import com.persiki84.shared.client.ui.UiFrame;
import com.persiki84.shared.client.ui.Smooth;
import com.persiki84.shared.client.menu.GlidingRow;
import com.persiki84.shared.client.menu.ScrollHint;
import com.persiki84.shared.client.menu.ScrollLanes;
import com.persiki84.shared.client.menu.TickerLine;
import com.persiki84.shared.client.ui.UiAccent;
import com.persiki84.shared.client.ui.UiButton;
import com.persiki84.shared.client.ui.UiGlass;
import com.persiki84.shared.client.ui.UiMetrics;
import com.persiki84.shared.client.ui.UiRender;
import com.persiki84.shared.client.ui.UiSlider;
import com.persiki84.shared.client.ui.UiTitle;
import com.persiki84.zones.client.ClientShopData;
import com.persiki84.zones.network.PacketHandler;
import com.persiki84.zones.network.ShopPurchasePacket;
import com.persiki84.zones.network.ShopRefreshPacket;
import com.persiki84.zones.network.ShopSellPacket;
import com.persiki84.zones.shop.ShopEntry;
import com.persiki84.zones.shop.ShopSchedule;
import com.persiki84.zones.shop.ShopSection;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;


import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ShopScreen extends GlassScreen {
    private static final float ENTER_SECONDS = 0.85f;
    private static final int SIDEBAR_WIDTH = 128;
    private static final int GRID_WIDTH = 322;
    private static final int PREVIEW_WIDTH = 214;
    private static final int PANEL_GAP = 8;
    private static final int HEADER_HEIGHT = 76;
    private static final int PANEL_HEIGHT_LIMIT = 320;
    private static final float PANEL_RADIUS = 9.0f;

    private static final int SEARCH_WIDTH = 152;
    private static final int BALANCE_WIDTH = 116;
    private static final int TRANSFER_WIDTH = 92;
    private static final float BALANCE_ICON = 11.0f;
    private static final int SELL_WIDTH = 146;
    private static final int HEADER_ROW_HEIGHT = 20;
    private static final int HEADER_ROW_GAP = 8;
    private static final int SEARCH_LIMIT = 32;

    private static final int ROW_HEIGHT = 20;
    private static final int TAB_HEIGHT = 17;
    private static final int TAB_WIDTH = 68;
    private static final int BUY_HEIGHT = 22;
    private static final int QUANTITY_HEIGHT = 16;
    private static final int MAX_ITEMS_PER_PURCHASE = 64;
    private static final long DOUBLE_CLICK_MS = 400L;

    private static final int TITLE_TOP = 12;
    private static final float TITLE_SCALE = 1.0f;
    private static final float LINE_SCALE = 0.75f;
    private static final float BALANCE_SCALE = 1.0f;
    private static final float FIT_MARGIN = 10.0f;
    private static final float GLIDE_SPEED = 19.0f;

    private final Smooth sectionGlide = new Smooth(0.0f, GLIDE_SPEED);
    private final ScrollLanes lanes = new ScrollLanes();
    private final ScrollHint sectionsAbove = new ScrollHint();
    private final ScrollHint sectionsBelow = new ScrollHint();
    private final ScrollHint factsAbove = new ScrollHint();
    private final ScrollHint factsBelow = new ScrollHint();
    private final List<UiButton> sectionButtons = new ArrayList<>();
    private final ShopView view = new ShopView();
    private final ShopGrid grid = new ShopGrid();
    private final ShopPreview preview = new ShopPreview();
    private final TreasuryPane treasury = new TreasuryPane();
    private boolean treasuryOpen;
    private int shownTreasury = -1;
    private int shownBases = -1;
    private boolean travelHere;
    private long lastTreasuryClick;

    private EditBox search;
    private UiButton buyButton;
    private String sectionId;
    private String childId;
    private String entryId;
    private int sectionScroll;
    private int quantity = 1;
    private int shownPending = -1;
    private int shownBalance = -1;
    private int shownAvailable = Integer.MIN_VALUE;
    private ShopSchedule.State shownWindow;
    private int shownVersion = -1;
    private Component balanceText = Component.empty();
    private final TickerLine balanceLine = new TickerLine(0.5f);
    private boolean refreshed;
    private boolean previewing;
    private Screen parent;

    public ShopScreen() {
        super(Component.translatable("zones.shop.title"));
    }

    @Override
    protected void init() {
        if (!refreshed) {
            refreshed = true;
            PacketHandler.INSTANCE.sendToServer(new ShopRefreshPacket());
            if (!previewing) sendTreasury(TreasuryTakePacket.refresh());
        }

        List<ShopSection> sections = ClientShopData.offered();
        if (sectionId == null && !sections.isEmpty()) sectionId = sections.get(0).id();

        if (search == null) search = createSearch();
        view.browse(sectionId, childId);
        rebuild();
        setInitialFocus(search);
    }

    private EditBox createSearch() {
        EditBox box = new EditBox(this.font, 0, 0, SEARCH_WIDTH, HEADER_ROW_HEIGHT,
                Component.translatable("zones.shop.search"));
        box.setBordered(false);
        box.setMaxLength(SEARCH_LIMIT);
        box.setHint(Component.translatable("zones.shop.search"));
        box.setTextColor(UiAccent.text());
        box.setResponder(this::applySearch);
        return box;
    }

    private void applySearch(String text) {
        if (!text.isEmpty()) treasuryOpen = false;
        view.search(text);
        grid.reset();
        if (view.find(entryId) == null) entryId = null;
        rebuild();
    }

    private int contentWidth() {
        return SIDEBAR_WIDTH + GRID_WIDTH + PREVIEW_WIDTH + PANEL_GAP * 2;
    }

    private int contentLeft() {
        return (this.width - contentWidth()) / 2;
    }

    private int contentTop() {
        return Math.max(HEADER_HEIGHT, (this.height - panelHeight()) / 2);
    }

    private int panelHeight() {
        return Math.min(this.height - HEADER_HEIGHT - PANEL_GAP * 2, PANEL_HEIGHT_LIMIT);
    }

    private void rebuild() {
        boolean typing = search != null && search.isFocused();
        clearWidgets();
        shownBases = ClientBases.version();
        travelHere = !previewing && ClientBases.travel() && ClientBases.currentBaseId() != null;

        int left = contentLeft();
        int top = contentTop();

        placeSearch();
        addSellButton();
        addSectionButtons(left, top);
        addTreasuryButton(left, top);
        addTravelButton(left, top);
        addTabButtons(left + SIDEBAR_WIDTH + PANEL_GAP, top);
        addBuyButton(left + SIDEBAR_WIDTH + GRID_WIDTH + PANEL_GAP * 2, top);

        if (typing) setFocused(search);
    }

    private void placeSearch() {
        search.setX(headerRowLeft() + (int) UiMetrics.PAD);
        search.setY(headerRowTop());
        search.setWidth(SEARCH_WIDTH - (int) UiMetrics.PAD * 2);
        addRenderableWidget(search);
    }

    // WHY: снимок значений записывается и в редакторе, хотя кнопки продажи там нет: тик сверяет
    // WHY: его с живыми числами, и без записи экран пересобирался каждый тик - кнопка моргала
    private void addSellButton() {
        shownPending = pendingValue();
        shownBalance = balanceValue();
        shownAvailable = availableValue();
        shownVersion = ClientSellData.version();
        balanceText = balanceLabel();
        if (previewing) {
            addViewerButton();
            return;
        }
        addTransferButton();

        UiButton sell = new UiButton(sellLeft(), headerRowTop(), SELL_WIDTH, HEADER_ROW_HEIGHT,
                sellLabel(), pressed -> sellAll());
        boolean here = ClientBases.sellHere();
        sell.hint(here ? "zones.shop.sell.hint" : "zones.shop.sell.at_base.hint");
        sell.active = shownPending > 0 && here;
        addRenderableWidget(sell);
    }

    // WHY: перевод живёт рядом с балансом, к которому он относится: окно открывается поверх магазина
    // WHY: и возвращает в него же, поэтому выбранный товар и раздел не теряются
    private void addTransferButton() {
        UiButton transfer = new UiButton(transferLeft(), headerRowTop(), TRANSFER_WIDTH, HEADER_ROW_HEIGHT,
                Component.translatable("sellmod.transfer.button"), pressed -> TransferScreen.open(this));
        transfer.hint("sellmod.transfer.button.hint");
        transfer.active = ClientSellData.known();
        addRenderableWidget(transfer);
    }

    // WHY: кнопка стоит на месте продажи: в просмотре продавать нечего, а смотреть витрину
    // WHY: глазами команды нужно там же, где она показана
    private void addViewerButton() {
        UiButton viewer = new UiButton(sellLeft(), headerRowTop(), SELL_WIDTH, HEADER_ROW_HEIGHT,
                viewerLabel(), pressed -> nextViewer());
        viewer.hint("zones.shop.edit.viewer.hint");
        addRenderableWidget(viewer);
    }

    private Component viewerLabel() {
        String team = view.viewedTeam();
        return team == null
                ? Component.translatable("zones.shop.edit.viewer.all")
                : Component.translatable("zones.shop.edit.viewer", team);
    }

    private void nextViewer() {
        List<String> teams = teamNames();
        String team = view.viewedTeam();
        int index = team == null ? 0 : teams.indexOf(team) + 1;

        view.asTeam(index >= teams.size() ? null : teams.get(index));
        sectionId = null;
        childId = null;
        entryId = null;
        grid.reset();
        rebuild();
    }

    private static List<String> teamNames() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return List.of();
        return new ArrayList<>(minecraft.level.getScoreboard().getTeamNames());
    }

    private int headerRowWidth() {
        return SEARCH_WIDTH + BALANCE_WIDTH + TRANSFER_WIDTH + SELL_WIDTH + HEADER_ROW_GAP * 3;
    }

    private int headerRowLeft() {
        return (this.width - headerRowWidth()) / 2;
    }

    private int headerRowTop() {
        return contentTop() - HEADER_ROW_HEIGHT - PANEL_GAP;
    }

    private int balanceLeft() {
        return headerRowLeft() + SEARCH_WIDTH + HEADER_ROW_GAP;
    }

    private int transferLeft() {
        return balanceLeft() + BALANCE_WIDTH + HEADER_ROW_GAP;
    }

    private int sellLeft() {
        return transferLeft() + TRANSFER_WIDTH + HEADER_ROW_GAP;
    }

    @Override
    public void tick() {
        if (pendingValue() != shownPending || balanceValue() != shownBalance
                || availableValue() != shownAvailable || windowValue() != shownWindow
                || ClientSellData.version() != shownVersion) {
            rebuild();
            return;
        }
        if (ClientTreasury.version() != shownTreasury || ClientBases.version() != shownBases) {
            rebuild();
            return;
        }
        if (shownWindow != null && shownWindow != ShopSchedule.State.OPEN) refreshBuyLabel();
    }

    private ShopSchedule.State windowValue() {
        ShopEntry entry = currentEntry();
        return entry == null ? null : ShopClock.state(entry);
    }

    private int availableValue() {
        ShopEntry entry = currentEntry();
        return entry == null ? Integer.MIN_VALUE : entry.available();
    }

    private Component sellLabel() {
        int pending = pendingValue();
        if (pending <= 0) return Component.translatable("zones.shop.sell.empty");
        return Component.translatable("zones.shop.sell", MoneyText.digits(pending));
    }

    private int pendingValue() {
        if (minecraft == null || minecraft.player == null) return 0;
        return ClientSellData.pending(minecraft.player);
    }

    private void sellAll() {
        PacketHandler.INSTANCE.sendToServer(new ShopSellPacket());
    }

    private int sectionCapacity() {
        int height = panelHeight() - (int) UiMetrics.PAD_WIDE * 2 - (treasuryShown() ? ROW_HEIGHT : 0)
                - (travelShown() ? ROW_HEIGHT : 0);
        int plain = Math.max(1, height / ROW_HEIGHT);
        if (ClientShopData.offered().size() <= plain) return plain;

        return Math.max(1, (height - ScrollHint.BAND_TOP - ScrollHint.BAND_BOTTOM) / ROW_HEIGHT);
    }

    private boolean sectionsScrollable() {
        return ClientShopData.offered().size() > sectionCapacity();
    }

    private void addSectionButtons(int left, int top) {
        List<ShopSection> sections = ClientShopData.offered();
        int capacity = sectionCapacity();
        sectionScroll = clamp(sectionScroll, sections.size(), capacity);
        sectionButtons.clear();

        int y = sectionsTop(top) - lead(sectionScroll) * ROW_HEIGHT;
        for (ShopSection section : around(sections, sectionScroll, capacity)) {
            addSectionButton(section, left, y);
            y += ROW_HEIGHT;
        }
    }

    private void addSectionButton(ShopSection section, int left, int y) {
        String id = section.id();
        UiButton button = new UiButton(left + (int) UiMetrics.GAP, y,
                SIDEBAR_WIDTH - (int) UiMetrics.GAP * 2, ROW_HEIGHT - 2,
                sectionLabel(section), pressed -> openSection(id)).lit();
        button.active = view.searching() || treasuryOpen || !id.equals(sectionId);
        button.anchor(y, GlidingRow.Lane.LIST);
        sectionButtons.add(button);
        addRenderableWidget(button);
    }

    private static Component sectionLabel(ShopSection section) {
        return Component.literal(section.title() + "  " + offeredCount(section));
    }

    private static boolean hasOfferedChildren(ShopSection section) {
        return !section.visibleChildren(ClientShopData.team(), false).isEmpty();
    }

    private static int offeredCount(ShopSection section) {
        String team = ClientShopData.team();
        int total = section.visibleEntries(team, false).size();
        for (ShopSection child : section.visibleChildren(team, false)) {
            total += child.visibleEntries(team, false).size();
        }
        return total;
    }

    private void openSection(String id) {
        treasuryOpen = false;
        int direction = stepTo(ClientShopData.offered().stream().map(ShopSection::id).toList(), sectionId, id);
        sectionId = id;
        childId = null;
        entryId = null;
        clearSearch();
        grid.reset(direction);
        view.browse(sectionId, null);
        preview.rest();
        rebuild();
    }

    private static int stepTo(List<String> order, String from, String to) {
        int was = order.indexOf(from);
        int now = order.indexOf(to);
        if (was < 0 || now < 0 || was == now) return 1;
        return now > was ? 1 : -1;
    }

    private List<String> childOrder(ShopSection section) {
        List<String> order = new ArrayList<>();
        order.add(null);
        for (ShopSection child : section.visibleChildren(ClientShopData.team(), false)) {
            order.add(child.id());
        }
        return order;
    }

    private void clearSearch() {
        if (search.getValue().isEmpty()) return;
        search.setValue("");
    }

    private void addTabButtons(int gridLeft, int top) {
        ShopSection section = currentSection();
        if (treasuryOpen || view.searching() || section == null || !hasOfferedChildren(section)) return;

        int x = gridLeft + (int) UiMetrics.GAP;
        addTab(x, top, Component.translatable("zones.shop.tab.all"), null);
        x += TAB_WIDTH + (int) UiMetrics.GAP_TIGHT;

        for (ShopSection child : section.visibleChildren(ClientShopData.team(), false)) {
            addTab(x, top, Component.literal(child.title()), child.id());
            x += TAB_WIDTH + (int) UiMetrics.GAP_TIGHT;
        }
    }

    private void addTab(int x, int top, Component label, String id) {
        UiButton tab = new UiButton(x, top + (int) UiMetrics.GAP, TAB_WIDTH, TAB_HEIGHT, label, pressed -> {
            ShopSection section = currentSection();
            int direction = section == null ? 1 : stepTo(childOrder(section), childId, id);
            childId = id;
            entryId = null;
            grid.reset(direction);
            view.browse(sectionId, id);
            preview.rest();
            rebuild();
        }).lit();
        tab.active = !Objects.equals(id, childId);
        addRenderableWidget(tab);
    }

    private void addBuyButton(int previewLeft, int top) {
        ShopEntry entry = currentEntry();
        shownWindow = entry == null ? null : ShopClock.state(entry);
        shownTreasury = ClientTreasury.version();
        if (treasuryOpen) {
            addTakeButton(previewLeft, top);
            return;
        }
        if (entry == null || previewing) return;

        int affordable = maxAffordable(entry);
        quantity = Math.max(1, Math.min(quantity, Math.max(1, affordable)));

        int width = PREVIEW_WIDTH - (int) UiMetrics.PAD_WIDE * 2;
        int x = previewLeft + (int) UiMetrics.PAD_WIDE;
        int buttonY = top + panelHeight() - BUY_HEIGHT - (int) UiMetrics.PAD_WIDE;

        if (sliderShown(entry)) {
            addRenderableWidget(quantitySlider(x, buttonY - QUANTITY_HEIGHT - (int) UiMetrics.GAP,
                    width, affordable));
        }

        buyButton = new UiButton(x, buttonY, width, BUY_HEIGHT, buyLabel(entry), button -> purchase(entry));
        buyButton.active = ShopClock.open(entry) && !entry.soldOut() && affordable > 0;
        addRenderableWidget(buyButton);
    }

    private boolean sliderShown(ShopEntry entry) {
        return ShopClock.open(entry) && !entry.soldOut() && maxAffordable(entry) > 1;
    }

    private UiSlider quantitySlider(int x, int y, int width, int affordable) {
        double start = (quantity - 1) / (double) (affordable - 1);
        return new UiSlider(x, y, width, QUANTITY_HEIGHT, quantityLabel(), start) {
            @Override
            protected void updateMessage() {
                setMessage(quantityLabel());
            }

            @Override
            protected void applyValue() {
                quantity = 1 + (int) Math.round(this.value * (affordable - 1));
                refreshBuyLabel();
            }
        };
    }

    private Component quantityLabel() {
        int bundle = bundleSize();
        if (bundle <= 1) return Component.translatable("zones.shop.quantity", quantity);
        return Component.translatable("zones.shop.quantity.bundled", quantity, quantity * bundle);
    }

    private int bundleSize() {
        ShopEntry entry = currentEntry();
        return entry == null ? 1 : entry.bundle();
    }

    private Component buyLabel(ShopEntry entry) {
        if (!ShopClock.open(entry)) return ShopClock.label(entry);
        if (entry.soldOut()) return Component.translatable("zones.shop.sold_out");
        if (maxAffordable(entry) <= 0) {
            return Component.translatable("zones.shop.too_expensive",
                    ClientSellData.amountText((long) entry.price() - balanceValue()));
        }

        int items = quantity * entry.bundle();
        if (items <= 1) return Component.translatable("zones.shop.buy", ClientSellData.amountText(entry.price()));
        return Component.translatable("zones.shop.buy.many", items,
                ClientSellData.amountText((long) entry.price() * quantity));
    }

    private void refreshBuyLabel() {
        ShopEntry entry = currentEntry();
        if (buyButton != null && entry != null) {
            buyButton.setMessage(buyLabel(entry));
        }
    }

    private int maxAffordable(ShopEntry entry) {
        int ceiling = Math.max(1, MAX_ITEMS_PER_PURCHASE / entry.bundle());
        int limit = entry.limited() ? Math.min(ceiling, Math.max(0, entry.available())) : ceiling;
        if (entry.price() <= 0) return limit;
        return Math.min(limit, balanceValue() / entry.price());
    }

    private int balanceValue() {
        if (minecraft == null || minecraft.player == null) return 0;
        return ClientSellData.balance(minecraft.player);
    }

    private void purchase(ShopEntry entry) {
        ShopView.Found found = view.find(entry.id());
        if (found == null) return;

        PacketHandler.INSTANCE.sendToServer(
                new ShopPurchasePacket(found.sectionId(), found.childId(), entry.id(), quantity));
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
    protected float enterSeconds() {
        return ENTER_SECONDS;
    }

    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int left = contentLeft();
        int top = contentTop();
        int gridLeft = left + SIDEBAR_WIDTH + PANEL_GAP;
        int previewLeft = gridLeft + GRID_WIDTH + PANEL_GAP;
        int height = panelHeight();

        UiTitle.render(graphics, this.font, previewing
                        ? Component.translatable("zones.shop.edit.title")
                        : getTitle(),
                this.width / 2.0f, TITLE_TOP, TITLE_SCALE, 0.0f, UiAccent.text());
        renderHeaderPlates(graphics);

        UiGlass.window(graphics, left, top, SIDEBAR_WIDTH, height, PANEL_RADIUS, 1.0f);
        UiGlass.window(graphics, gridLeft, top, GRID_WIDTH, height, PANEL_RADIUS, 1.0f);
        UiGlass.window(graphics, previewLeft, top, PREVIEW_WIDTH, height, PANEL_RADIUS, 1.0f);
        UiGlass.layer(graphics);

        glideSections();
        renderGrid(graphics, gridLeft, top, height, mouseX, mouseY);
        renderPreview(graphics, previewLeft, top, height);

        renderWidgets(graphics, mouseX, mouseY, partialTick);
        renderSectionHints(graphics, left, top, height);
        renderFactHints(graphics, previewLeft);
        MenuFeedback.render(graphics, this.width / 2.0f, top + height + PANEL_GAP);
    }

    private void renderFactHints(GuiGraphics graphics, int previewLeft) {
        float centerX = previewLeft + PREVIEW_WIDTH / 2.0f;
        factsAbove.render(graphics, centerX, preview.textTop() - ScrollHint.BAND_TOP / 2.0f,
                false, preview.hiddenAbove());
        factsBelow.render(graphics, centerX, preview.textBottom() + ScrollHint.BAND_BOTTOM / 2.0f,
                true, preview.hiddenBelow());
    }

    private void renderSectionHints(GuiGraphics graphics, int left, int top, int height) {
        boolean scrollable = sectionsScrollable();
        int last = ClientShopData.offered().size() - sectionCapacity();
        float centerX = left + SIDEBAR_WIDTH / 2.0f;

        sectionsAbove.render(graphics, centerX, top + (UiMetrics.PAD_WIDE + ScrollHint.BAND_TOP) / 2.0f,
                false, scrollable && sectionScroll > 0);
        sectionsBelow.render(graphics, centerX,
                top + height - (UiMetrics.PAD_WIDE + ScrollHint.BAND_BOTTOM) / 2.0f,
                true, scrollable && sectionScroll < last);
    }

    // WHY: полоса отсечения шла от кромки панели, а ряды начинались ниже на высоту подсказки
    // WHY: прокрутки: запасной ряд над списком попадал в полосу и висел срезанной плашкой
    private void glideSections() {
        int top = contentTop();
        lanes.list(sectionGlide.to(0.0f, UiFrame.delta()), sectionsTop(top),
                sectionsTop(top) + sectionCapacity() * ROW_HEIGHT);
        for (UiButton button : sectionButtons) {
            button.glide(lanes);
        }
    }

    private int sectionsTop(int panelTop) {
        return panelTop + (int) UiMetrics.PAD_WIDE + (sectionsScrollable() ? ScrollHint.BAND_TOP : 0);
    }

    @Override
    protected float contentScale() {
        float needed = contentWidth() + FIT_MARGIN * 2.0f;
        return needed <= this.width ? 1.0f : this.width / needed;
    }

    private void renderHeaderPlates(GuiGraphics graphics) {
        float rowY = headerRowTop();
        UiGlass.sunken(graphics, headerRowLeft(), rowY, SEARCH_WIDTH, HEADER_ROW_HEIGHT,
                UiMetrics.radius(HEADER_ROW_HEIGHT), 1.0f);

        UiGlass.panel(graphics, balanceLeft(), rowY, BALANCE_WIDTH, HEADER_ROW_HEIGHT,
                UiMetrics.radius(HEADER_ROW_HEIGHT), 1.0f);
        float iconLeft = balanceLeft() + UiMetrics.PAD;
        CurrencyIcon.draw(graphics, iconLeft, rowY + (HEADER_ROW_HEIGHT - BALANCE_ICON) / 2.0f, BALANCE_ICON,
                UiAccent.color(), 1.0f);
        float textLeft = iconLeft + BALANCE_ICON + UiMetrics.GAP;
        float room = balanceLeft() + BALANCE_WIDTH - UiMetrics.PAD - textLeft;
        balanceLine.box(graphics, this.font, balanceText, textLeft, rowY, HEADER_ROW_HEIGHT, room, BALANCE_SCALE,
                UiAccent.text());
    }

    // WHY: значок уже называет валюту предметом, поэтому в «Предмете» рядом стоит одно число; у
    // WHY: счёта значок общий, и рядом с суммой идёт имя валюты, которое задал оператор
    private Component balanceLabel() {
        if (minecraft == null || minecraft.player == null) return Component.empty();
        int balance = ClientSellData.balance(minecraft.player);
        return ClientSellData.accounts() ? ClientSellData.amountText(balance)
                : Component.literal(MoneyText.digits(balance));
    }

    private void renderGrid(GuiGraphics graphics, int gridLeft, int top, int height, int mouseX, int mouseY) {
        if (treasuryOpen) {
            treasury.place(gridLeft, top + UiMetrics.PAD_WIDE, GRID_WIDTH, height - UiMetrics.PAD_WIDE - UiMetrics.PAD);
            treasury.render(graphics, mouseX, mouseY);
            return;
        }
        int gridTop = top + tabsOffset();
        grid.place(gridLeft, gridTop, GRID_WIDTH, height - tabsOffset() - (int) UiMetrics.PAD);

        List<ShopView.Found> entries = view.shown();
        if (entries.isEmpty()) {
            UiRender.textCentered(graphics, this.font, emptyLabel(), gridLeft + GRID_WIDTH / 2.0f,
                    top + height / 2.0f, LINE_SCALE, UiAccent.text(), false);
            return;
        }
        grid.render(graphics, entries, entryId, view.searching(), mouseX, mouseY);
    }

    private Component emptyLabel() {
        return view.searching()
                ? Component.translatable("zones.shop.info.nothing_found")
                : Component.translatable("zones.shop.info.empty");
    }

    private int tabsOffset() {
        ShopSection section = currentSection();
        boolean tabs = !view.searching() && section != null && hasOfferedChildren(section);
        return (int) UiMetrics.PAD_WIDE + (tabs ? TAB_HEIGHT + (int) UiMetrics.GAP_WIDE : 0);
    }

    private void renderPreview(GuiGraphics graphics, int previewLeft, int top, int height) {
        if (treasuryOpen) {
            treasury.renderPreview(graphics, previewLeft, top, PREVIEW_WIDTH, height - BUY_HEIGHT - UiMetrics.PAD_WIDE * 2.0f);
            return;
        }
        ShopEntry entry = currentEntry();
        if (entry == null) {
            UiRender.textCentered(graphics, this.font, Component.translatable("zones.shop.pick_item"),
                    previewLeft + PREVIEW_WIDTH / 2.0f, top + height / 2.0f, LINE_SCALE,
                    UiAccent.text(), false);
            return;
        }
        preview.render(graphics, entry, previewLeft, top, PREVIEW_WIDTH, controlsTop(entry, top, height));
    }

    private float controlsTop(ShopEntry entry, int top, int height) {
        float reserved = BUY_HEIGHT + UiMetrics.PAD_WIDE * 2.0f;
        if (sliderShown(entry)) reserved += QUANTITY_HEIGHT + UiMetrics.GAP;
        return top + height - reserved;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (leaving()) return true;

        double localX = localX(mouseX);
        double localY = localY(mouseY);
        if (button == 0 && currentEntry() != null && preview.overModel(localX, localY)) {
            preview.beginDrag();
            return true;
        }
        if (button == 0 && !treasuryOpen && grid.grabScrollbar(localX, localY, view.shown().size())) return true;
        if (pickTile(localX, localY)) return true;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (leaving()) return true;
        if (grid.dragging()) {
            grid.dragScrollbar(localY(mouseY), view.shown().size());
            return true;
        }
        if (!preview.dragging()) return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);

        preview.drag(dragX, dragY);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        grid.endDrag();
        preview.endDrag();
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private boolean pickTile(double mouseX, double mouseY) {
        if (treasuryOpen) return pickTreasury(mouseX, mouseY);
        ShopView.Found found = grid.pick(mouseX, mouseY, view.shown());
        if (found == null) return false;

        entryId = found.entry().id();
        preview.rest();
        rebuild();
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (leaving()) return true;

        double localX = localX(mouseX);
        double localY = localY(mouseY);
        int left = contentLeft();
        int step = amount > 0 ? -1 : 1;

        if (localX < left + SIDEBAR_WIDTH) {
            scrollSections(step);
            return true;
        }
        if (localX < left + SIDEBAR_WIDTH + PANEL_GAP + GRID_WIDTH) {
            if (treasuryOpen) treasury.scrollBy(step);
            else grid.scrollBy(step, view.shown().size());
            return true;
        }
        if (preview.overModel(localX, localY)) {
            preview.magnify(amount);
            return true;
        }
        if (preview.overText(localX, localY) && preview.scrollText(amount)) return true;
        return super.mouseScrolled(mouseX, mouseY, amount);
    }

    private void scrollSections(int step) {
        int next = clamp(sectionScroll + step, ClientShopData.offered().size(), sectionCapacity());
        if (next == sectionScroll) return;

        sectionGlide.snap(sectionGlide.get() + (next - sectionScroll) * ROW_HEIGHT);
        sectionScroll = next;
        rebuild();
    }

    private boolean treasuryShown() {
        return !previewing && ClientTreasury.shown();
    }

    // WHY: казна стоит внизу списка разделов отдельной строкой: это не товар и не раздел, и в
    // WHY: прокрутку разделов она не уезжает
    private void addTreasuryButton(int left, int top) {
        if (!treasuryShown()) {
            treasuryOpen = false;
            return;
        }
        int y = top + panelHeight() - (int) UiMetrics.PAD_WIDE - ROW_HEIGHT;
        UiButton button = new UiButton(left + (int) UiMetrics.GAP, y, SIDEBAR_WIDTH - (int) UiMetrics.GAP * 2,
                ROW_HEIGHT - 2, Component.translatable("zones.shop.treasury.button", ClientTreasury.total()),
                pressed -> openTreasury()).lit();
        button.active = !treasuryOpen;
        button.hint("zones.shop.treasury.hint");
        addRenderableWidget(button);
    }

    // WHY: где стоит игрок, решается на пересборке: колонка разделов спрашивает это при каждом расчёте
    private boolean travelShown() {
        return travelHere;
    }

    // WHY: перелёт живёт в магазине базы внизу колонки, над казной: шапка магазина на 720p уже полная,
    // WHY: а перелёт, как и казна, не товар и не раздел
    private void addTravelButton(int left, int top) {
        if (!travelShown()) return;
        int y = top + panelHeight() - (int) UiMetrics.PAD_WIDE - ROW_HEIGHT * (treasuryShown() ? 2 : 1);
        UiButton button = new UiButton(left + (int) UiMetrics.GAP, y, SIDEBAR_WIDTH - (int) UiMetrics.GAP * 2,
                ROW_HEIGHT - 2, Component.translatable("battlecraft.bases.travel.button"),
                pressed -> TravelScreen.open(this)).lit();
        button.hint("battlecraft.bases.travel.button.hint");
        addRenderableWidget(button);
    }

    private void openTreasury() {
        treasuryOpen = true;
        entryId = null;
        clearSearch();
        treasury.reset();
        sendTreasury(TreasuryTakePacket.refresh());
        rebuild();
    }

    private void addTakeButton(int previewLeft, int top) {
        int width = PREVIEW_WIDTH - (int) UiMetrics.PAD_WIDE * 2;
        int x = previewLeft + (int) UiMetrics.PAD_WIDE;
        int y = top + panelHeight() - BUY_HEIGHT - (int) UiMetrics.PAD_WIDE;
        ItemStack stack = treasury.chosenStack();
        UiButton take = new UiButton(x, y, width, BUY_HEIGHT, takeLabel(stack), pressed -> takeChosen());
        take.active = !stack.isEmpty();
        if (TreasuryPane.creditsAccount(stack)) take.hint("zones.shop.treasury.take.account.hint");
        addRenderableWidget(take);
    }

    // WHY: в режиме «Счёт» валюта из казны зачисляется на счёт, а не кладётся в инвентарь, и кнопка
    // WHY: говорит об этом сама: «Забрать 64» читалось бы как стопка предметов в руки
    private static Component takeLabel(ItemStack stack) {
        if (stack.isEmpty()) return Component.translatable("zones.shop.treasury.pick");
        if (TreasuryPane.creditsAccount(stack)) {
            return Component.translatable("zones.shop.treasury.take.account", ClientSellData.amountText(stack.getCount()));
        }
        return Component.translatable("zones.shop.treasury.take", stack.getCount());
    }

    // WHY: в заявке едет место и предмет: сервер сверяет, что там всё ещё эта стопка, и отдаёт её
    // WHY: только тому, кто в своём магазине и на ногах
    private void takeChosen() {
        int index = treasury.chosen();
        ItemStack stack = treasury.chosenStack();
        if (index < 0 || stack.isEmpty()) return;

        sendTreasury(new TreasuryTakePacket(index, stack, stack.getCount()));
        treasury.leave(index);
        rebuild();
    }

    private static void sendTreasury(TreasuryTakePacket packet) {
        com.persiki84.capturepoints.network.PacketHandler.INSTANCE.sendToServer(packet);
    }

    private boolean pickTreasury(double mouseX, double mouseY) {
        int index = treasury.pick(mouseX, mouseY);
        if (index < 0) return false;

        long now = System.currentTimeMillis();
        boolean twice = index == treasury.chosen() && now - lastTreasuryClick < DOUBLE_CLICK_MS;
        lastTreasuryClick = now;
        treasury.choose(index);
        if (twice) {
            takeChosen();
            return true;
        }
        rebuild();
        return true;
    }

    private ShopSection currentSection() {
        return sectionId == null ? null : ClientShopData.offeredSection(sectionId);
    }

    private ShopEntry currentEntry() {
        if (entryId == null) return null;
        ShopView.Found found = view.find(entryId);
        return found == null ? null : found.entry();
    }

    private static int clamp(int scroll, int total, int capacity) {
        return Math.max(0, Math.min(scroll, Math.max(0, total - capacity)));
    }

    public boolean previewing() {
        return previewing;
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new ShopScreen());
    }

    // WHY: студия правит витрину, а здесь её видно ровно так, как увидит игрок выбранной команды:
    // WHY: с отделами, вкладками и превью, но без покупки; выход возвращает в студию
    public static void openPreview(Screen parent, String team) {
        ShopScreen screen = new ShopScreen();
        screen.previewing = true;
        screen.parent = parent;
        screen.view.edit(true);
        screen.view.asTeam(team);
        Minecraft.getInstance().setScreen(screen);
    }

    @Override
    protected void closing() {
        if (parent == null) {
            super.closing();
            return;
        }
        if (parent instanceof GlassScreen glass) glass.reenter();
        Minecraft.getInstance().setScreen(parent);
    }
}
