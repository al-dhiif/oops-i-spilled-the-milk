package com.oops.ui;

import com.oops.core.GameState;
import com.oops.data.Upgrade;
import com.oops.data.UpgradeType;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Panel upgrade kandang & sepeda (ref. MilkiScreenUpgrades.png). */
public class UpgradePanel extends BasePanel {

    private final GameState state;
    private final Label status = new Label();

    public UpgradePanel(UiRoot ui, GameState state) {
        super(ui, "Upgrade", 680, 430);
        this.state = state;
        status.setStyle(Styles.SMALL);
        status.setWrapText(true);
    }

    @Override
    public void refresh() {
        content.getChildren().clear();
        Label coins = new Label("Koin: " + state.getCoins());
        coins.setStyle(Styles.TEXT);
        content.getChildren().add(coins);
        for (UpgradeType type : UpgradeType.values()) {
            content.getChildren().add(row(type));
        }
        content.getChildren().add(status);
    }

    private HBox row(UpgradeType type) {
        int lv = state.getLevel(type);
        Label name = new Label(type.displayName() + "  Lv" + lv + "/" + Upgrade.MAX_LEVEL);
        name.setStyle(Styles.TITLE.replace("22px", "17px"));
        Label effect = new Label("Sekarang: " + Upgrade.effect(type, lv));
        effect.setStyle(Styles.TEXT);
        Label next = new Label();
        next.setStyle(Styles.SMALL);
        Button btn = new Button();
        btn.setStyle(Styles.BUTTON);
        if (lv >= Upgrade.MAX_LEVEL) {
            next.setText("Level maksimal");
            btn.setText("MAX");
            btn.setDisable(true);
        } else if (type == UpgradeType.BIKE && !state.isBikeUpgradeUnlocked()) {
            next.setText("Terkunci: terbuka setelah tantangan \"Mesin Rakit Komponen\" dari Yoyo (Act 3).");
            btn.setText("Terkunci");
            btn.setDisable(true);
        } else {
            Upgrade.Cost cost = Upgrade.costFor(type, lv + 1);
            next.setText("Lv" + (lv + 1) + ": " + Upgrade.effect(type, lv + 1) + "  •  Biaya: " + cost.describe());
            btn.setText("Upgrade");
            btn.setDisable(!state.canAfford(cost));
            btn.setOnAction(e -> {
                String msg = state.tryUpgrade(type);
                refresh();
                status.setText(msg);
            });
        }
        next.setWrapText(true);
        next.setMaxWidth(440);
        btn.setMinWidth(Region.USE_PREF_SIZE);
        VBox info = new VBox(2, name, effect, next);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox row = new HBox(10, info, spacer, btn);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: #f6e7c8; -fx-background-radius: 12; -fx-padding: 10;");
        return row;
    }

    @Override
    public void open() {
        status.setText("Upgrade tidak wajib. Tidak ada batas waktu, kumpulkan pelan-pelan saja.");
        super.open();
    }
}
