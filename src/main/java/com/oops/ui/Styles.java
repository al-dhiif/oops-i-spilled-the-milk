package com.oops.ui;

/** Gaya CSS inline bersama untuk UI cozy. */
final class Styles {

    private Styles() {
    }

    static final String PANEL = "-fx-background-color: #2e2418, #7a4e2a, #ecdfb8; -fx-background-insets: 0, 4, 14;"
            + "-fx-background-radius: 24, 21, 12; -fx-padding: 28;";
    static final String TITLE = "-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #3b2a1a;";
    static final String TEXT = "-fx-font-size: 15px; -fx-text-fill: #3b2a1a;";
    static final String SMALL = "-fx-font-size: 13px; -fx-text-fill: #6b5440;";
    static final String BUTTON = "-fx-background-color: #2f5e1f, #5aa83a; -fx-background-insets: 0, 0 0 3 0;"
            + "-fx-text-fill: white; -fx-font-weight: bold;"
            + "-fx-font-size: 14px; -fx-background-radius: 14; -fx-padding: 6 16 8 16; -fx-cursor: hand;";
    static final String BUTTON_BIG = "-fx-background-color: #2e2418, #2f5e1f, #6bb642;"
            + "-fx-background-insets: 0, 3, 3 3 6 3; -fx-background-radius: 22, 19, 19;"
            + "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 20px; -fx-padding: 8 26 11 26;"
            + "-fx-cursor: hand;";
    static final String BUTTON_SOFT = "-fx-background-color: #e8d8b8; -fx-text-fill: #5a3a1c; -fx-font-weight: bold;"
            + "-fx-font-size: 14px; -fx-background-radius: 12; -fx-padding: 6 14; -fx-cursor: hand;";
    static final String HUD = "-fx-background-color: rgba(255,248,231,0.94); -fx-background-radius: 18;"
            + "-fx-border-color: #5a3a1c; -fx-border-width: 4; -fx-border-radius: 18; -fx-padding: 6 14;";
    static final String BUBBLE = "-fx-background-color: #fffdf5; -fx-background-radius: 30;"
            + "-fx-border-color: #2e2418; -fx-border-width: 3; -fx-border-radius: 30; -fx-padding: 22 24 18 24;"
            + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 12, 0, 0, 4);";
    static final String NAME_TAG = "-fx-background-color: #c9372c; -fx-background-radius: 16;"
            + "-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold; -fx-padding: 2 16;";
}
