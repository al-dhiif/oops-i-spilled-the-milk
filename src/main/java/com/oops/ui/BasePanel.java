package com.oops.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Panel modal dasar: judul + tombol tutup + konten. */
public abstract class BasePanel extends VBox {

    protected final VBox content = new VBox(10);
    private final UiRoot ui;

    protected BasePanel(UiRoot ui, String title, double width, double height) {
        super(12);
        this.ui = ui;
        PanelKit.applyFrame(this); // bingkai kayu dari aset; border menambah inset, padding tambahan kecil saja
        setPadding(new javafx.geometry.Insets(14));
        setPrefSize(width, height);
        setMaxSize(width, height);
        Label t = new Label(title);
        t.setStyle(Styles.TITLE);
        Button close = new Button("Tutup ✕");
        close.setStyle(Styles.BUTTON_SOFT);
        close.setOnAction(e -> close());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(10, t, spacer, close);
        header.setAlignment(Pos.CENTER_LEFT);
        BorderPane.setAlignment(content, Pos.TOP_LEFT);
        VBox.setVgrow(content, Priority.ALWAYS);
        getChildren().addAll(header, content);
        setVisible(false);
        setOnMouseClicked(e -> e.consume());
    }

    public void open() {
        ui.closePanels();
        refresh();
        setVisible(true);
        toFront();
        ui.refreshModal();
    }

    public void close() {
        setVisible(false);
        ui.refreshModal();
    }

    public boolean isOpen() {
        return isVisible();
    }

    /** Bangun ulang isi panel dari GameState. */
    public abstract void refresh();
}
