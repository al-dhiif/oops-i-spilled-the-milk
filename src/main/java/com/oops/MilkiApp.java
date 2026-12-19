package com.oops;

import com.oops.core.AssetManager;
import com.oops.core.AudioManager;
import com.oops.core.GameContext;
import com.oops.core.GameLoop;
import com.oops.core.GameState;
import com.oops.core.Input;
import com.oops.core.SceneManager;
import com.oops.scene.FarmScene;
import com.oops.scene.TravelScene;
import com.oops.ui.CursorOverlay;
import com.oops.ui.UiRoot;
import com.oops.world.RouteGraph;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;
import javafx.stage.Stage;

/** Aplikasi JavaFX: menyiapkan Stage, manager, scene, dan game loop. */
public class MilkiApp extends Application {

    public static final double WIDTH = 1280;
    public static final double HEIGHT = 720;

    private GameLoop loop;
    private AudioManager audio;

    @Override
    public void start(Stage stage) {
        AssetManager assets = AssetManager.get();
        // Font petunjuk & pesan (IM FELL DW Pica) didaftarkan sebelum UI dibuat.
        com.oops.core.Fonts.load();
        audio = new AudioManager(assets);
        GameState state = new GameState();
        SceneManager sceneManager = new SceneManager(WIDTH, HEIGHT);

        GameContext ctx = new GameContext(assets, audio, state, sceneManager, new RouteGraph());
        UiRoot ui = new UiRoot(ctx, WIDTH, HEIGHT);
        ctx.setUi(ui);
        sceneManager.setUiLayer(ui.getRoot());

        FarmScene farm = new FarmScene(ctx);
        TravelScene travel = new TravelScene(ctx);
        ctx.setScenes(farm, travel);

        // Game digambar di area tetap 1280x720 lalu diskalakan proporsional ke ukuran
        // jendela
        // (resolusi/fullscreen dari panel Settings). Lapisan kursor besar ada di
        // atasnya tanpa skala.
        Pane game = sceneManager.getRoot();
        game.setPrefSize(WIDTH, HEIGHT);
        CursorOverlay cursor = new CursorOverlay();
        Pane top = new Pane(game, cursor.getNode());
        Scene scene = new Scene(top, WIDTH, HEIGHT, Color.BLACK);
        Runnable rescale = () -> {
            double s = Math.min(scene.getWidth() / WIDTH, scene.getHeight() / HEIGHT);
            game.getTransforms().setAll(
                    new Translate((scene.getWidth() - WIDTH * s) / 2, (scene.getHeight() - HEIGHT * s) / 2),
                    new Scale(s, s, 0, 0));
        };
        scene.widthProperty().addListener((o, a, b) -> rescale.run());
        scene.heightProperty().addListener((o, a, b) -> rescale.run());
        cursor.install(scene);

        stage.setTitle("OOPs, I Spilled the Milk!");
        stage.setScene(scene);
        Input.attach(scene, stage);
        stage.setResizable(false);
        stage.show();
        rescale.run();

        sceneManager.switchTo(farm, null);

        loop = new GameLoop(dt -> {
            sceneManager.update(dt);
            ui.update(dt);
            cursor.update();
        });
        loop.start();
    }

    @Override
    public void stop() {
        if (loop != null) {
            loop.stop();
        }
        if (audio != null) {
            audio.shutdown();
        }
    }
}
