package com.oops.ui;

import com.oops.core.GameContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * Lapisan UI global di atas scene. Area kosong tembus klik (pickOnBounds=false) sehingga klik
 * jatuh ke scene. Saat dialog/panel terbuka, blocker menangkap klik (modal). Untuk dialog,
 * blocker transparan (dunia tetap terlihat seperti di referensi); untuk panel, sedikit gelap.
 */
public class UiRoot {

    private static final Color DIM = Color.rgb(30, 20, 10, 0.35);

    private final Pane root = new Pane();
    private final Rectangle blocker;
    private final Hud hud;
    private final DialogBox dialog;
    private final UpgradePanel upgradePanel;
    private final InventoryPanel inventory;
    private final QuestLog questLog;
    private final MapPanel mapPanel;
    private final DaySummaryPanel daySummary;
    private final CodeTerminalPanel terminal;
    private final CharacterSelectPanel characterSelect;
    private final LoadingPanel loadingScreen;
    private final EndingPanel endingScreen;
    private final SettingsPanel settings;
    private final ActionMenu actionMenu = new ActionMenu();

    public UiRoot(GameContext ctx, double width, double height) {
        root.setPickOnBounds(false);
        root.setPrefSize(width, height);

        blocker = new Rectangle(width, height, DIM);
        blocker.setVisible(false);
        blocker.setOnMouseClicked(e -> {
            e.consume();
            onBlockerClicked();
        });

        hud = new Hud(ctx, this, width);
        dialog = new DialogBox(this, ctx);
        upgradePanel = new UpgradePanel(this, ctx.state());
        inventory = new InventoryPanel(this, ctx.state());
        questLog = new QuestLog(this, ctx.state());
        mapPanel = new MapPanel(this, ctx);
        daySummary = new DaySummaryPanel(this, ctx, width, height);
        terminal = new CodeTerminalPanel(this, ctx);
        characterSelect = new CharacterSelectPanel(this, ctx, width, height);
        loadingScreen = new LoadingPanel(this, ctx, width, height);
        endingScreen = new EndingPanel(this, ctx, width, height);
        terminal.setLayoutX((width - 1200) / 2);
        terminal.setLayoutY((height - 650) / 2);

        center(upgradePanel, 680, 430, width, height);
        // panel "buku" (inventori & quest) memakai ukuran dan posisi yang sama
        center(inventory, BookLayout.W, BookLayout.H, width, height);
        inventory.setLayoutY(BookLayout.layoutY(height));
        center(questLog, BookLayout.W, BookLayout.H, width, height);
        questLog.setLayoutY(BookLayout.layoutY(height));
        center(mapPanel, 1140, 600, width, height);
        mapPanel.setLayoutY((height - 600) / 2 + 6);
        settings = new SettingsPanel(this);
        center(settings, SettingsPanel.W, SettingsPanel.H, width, height);

        root.getChildren().addAll(hud.getLayer(), actionMenu, blocker, dialog,
                upgradePanel, inventory, questLog, mapPanel, settings, daySummary, terminal, characterSelect,
                loadingScreen, endingScreen);
        ctx.state().addListener(() -> {
            if (upgradePanel.isOpen()) {
                upgradePanel.refresh();
            }
            if (inventory.isOpen()) {
                inventory.refresh();
            }
            actionMenu.refreshHeader();
        });
    }

    private void onBlockerClicked() {
        if (dialog.isOpen()) {
            dialog.advance();
        } else if (!daySummary.isOpen() && !terminal.isOpen() && !characterSelect.isOpen()
                && !loadingScreen.isOpen() && !endingScreen.isOpen()) {
            closePanels();
        }
    }

    private static void center(Pane p, double w, double h, double width, double height) {
        p.setLayoutX((width - w) / 2);
        p.setLayoutY((height - h) / 2 + 20);
    }

    public Pane getRoot() {
        return root;
    }

    public Hud hud() {
        return hud;
    }

    public DialogBox dialog() {
        return dialog;
    }

    public UpgradePanel upgradePanel() {
        return upgradePanel;
    }

    public InventoryPanel inventory() {
        return inventory;
    }

    public QuestLog questLog() {
        return questLog;
    }

    public MapPanel mapPanel() {
        return mapPanel;
    }

    public DaySummaryPanel daySummary() {
        return daySummary;
    }

    public CodeTerminalPanel terminal() {
        return terminal;
    }

    public CharacterSelectPanel characterSelect() {
        return characterSelect;
    }

    public LoadingPanel loadingScreen() {
        return loadingScreen;
    }

    public EndingPanel endingScreen() {
        return endingScreen;
    }

    public SettingsPanel settings() {
        return settings;
    }

    public ActionMenu actionMenu() {
        return actionMenu;
    }

    public boolean isModalOpen() {
        return dialog.isOpen() || upgradePanel.isOpen() || inventory.isOpen() || questLog.isOpen()
                || mapPanel.isOpen() || settings.isOpen() || daySummary.isOpen() || terminal.isOpen()
                || characterSelect.isOpen() || loadingScreen.isOpen() || endingScreen.isOpen();
    }

    /** Tampilkan/sembunyikan blocker sesuai status modal. */
    public void refreshModal() {
        boolean modal = isModalOpen();
        boolean panel = modal && !dialog.isOpen();
        blocker.setFill(panel ? DIM : Color.TRANSPARENT);
        blocker.setVisible(modal);
        if (modal) {
            actionMenu.hide();
        }
    }

    public void closePanels() {
        upgradePanel.setVisible(false);
        inventory.setVisible(false);
        questLog.setVisible(false);
        mapPanel.setVisible(false);
        settings.setVisible(false);
        refreshModal();
    }

    public void closeAll() {
        closePanels();
        actionMenu.hide();
    }

    public void update(double dt) {
        if (loadingScreen.isOpen()) {
            loadingScreen.update(dt);
        }
        dialog.update(dialog.isOpen() ? dt : 0);
        hud.update(dt);
    }
}
