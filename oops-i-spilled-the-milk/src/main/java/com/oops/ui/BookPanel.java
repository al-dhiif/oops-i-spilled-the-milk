package com.oops.ui;

import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

/**
 * Kerangka panel "buku" bersama (Quest Log, Inventori): gambar bingkai, tiga area isi (perkamen kiri, halaman kiri
 * dan halaman kanan buku), serta baris tab di atasnya. Subkelas cukup mengisi area lewat {@link #setContent}.
 */
abstract class BookPanel extends StackPane {

    protected final UiRoot ui;
    private final Pane pages = new Pane();

    protected BookPanel(UiRoot ui, PanelKit.Tab tab) {
        this.ui = ui;
        setPrefSize(BookLayout.W, BookLayout.H);
        setMinSize(BookLayout.W, BookLayout.H);
        setMaxSize(BookLayout.W, BookLayout.H);
        pages.setPickOnBounds(false);
        getChildren().addAll(PanelKit.bookFrame(BookLayout.W, BookLayout.H), pages,
                PanelKit.tabBar(ui, tab, this::close, () -> true));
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

    /** Isi ketiga area buku: perkamen kiri, halaman kiri buku, dan halaman kanan buku. */
    protected void setContent(Node parchment, Node leftPage, Node rightPage) {
        pages.getChildren().setAll(
                BookLayout.place(parchment, BookLayout.LEFT_X, BookLayout.LEFT_Y, BookLayout.LEFT_W, BookLayout.LEFT_H),
                BookLayout.place(leftPage, BookLayout.PAGE_L_X, BookLayout.PAGE_Y, BookLayout.PAGE_W,
                        BookLayout.PAGE_H),
                BookLayout.place(rightPage, BookLayout.PAGE_R_X, BookLayout.PAGE_Y, BookLayout.PAGE_W,
                        BookLayout.PAGE_H));
    }
}
