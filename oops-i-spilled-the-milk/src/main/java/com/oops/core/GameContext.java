package com.oops.core;

import com.oops.scene.FarmScene;
import com.oops.scene.TravelScene;
import com.oops.ui.UiRoot;
import com.oops.world.RouteGraph;

/** Wadah dependensi bersama yang dioper ke scene, entity, dan UI. */
public class GameContext {

    private final AssetManager assets;
    private final AudioManager audio;
    private final GameState state;
    private final SceneManager scenes;
    private final RouteGraph routes;
    private UiRoot ui;
    private FarmScene farmScene;
    private TravelScene travelScene;

    public GameContext(AssetManager assets, AudioManager audio, GameState state,
                       SceneManager scenes, RouteGraph routes) {
        this.assets = assets;
        this.audio = audio;
        this.state = state;
        this.scenes = scenes;
        this.routes = routes;
    }

    public AssetManager assets() {
        return assets;
    }

    public AudioManager audio() {
        return audio;
    }

    public GameState state() {
        return state;
    }

    public SceneManager scenes() {
        return scenes;
    }

    public RouteGraph routes() {
        return routes;
    }

    public UiRoot ui() {
        return ui;
    }

    public void setUi(UiRoot ui) {
        this.ui = ui;
    }

    public FarmScene farmScene() {
        return farmScene;
    }

    public TravelScene travelScene() {
        return travelScene;
    }

    public void setScenes(FarmScene farm, TravelScene travel) {
        this.farmScene = farm;
        this.travelScene = travel;
    }

    /** Berangkat dari farm: muat susu ke sepeda lalu masuk ke node awal rute (Plains). */
    public void departFromFarm() {
        if (state.getBarnStock() == 0 && !state.isCargoFull() && state.canMilk()) {
            ui.dialog().show(new com.oops.data.DialogScript()
                    .line(state.getHeroName(), null,
                            "Tunggu sebentar... gudang susu masih kosong, padahal Milki sudah senang dan siap diperah. "
                            + "Sebaiknya kuperah susunya dulu supaya tidak berangkat dengan keranjang kosong!",
                            farmScene.getHero())
                    .choice("Perah Milki dulu", null)
                    .choice("Tetap berangkat", this::leaveFarm));
            return;
        }
        leaveFarm();
    }

    private void leaveFarm() {
        int loaded = state.loadMilkForTrip();
        scenes.switchTo(travelScene, () -> travelScene.load(routes.start()));
        state.setMinuteOfDay(Math.max(state.getMinuteOfDay(), 7 * 60));
        String why = state.getCarriedMilk() > 0 ? ""
                : " (Gudang kosong: elus Milki dan beri rumput, lalu perah sebelum berangkat.)";
        ui.hud().toast(loaded > 0
                ? "Memuat " + loaded + " botol susu ke sepeda. Ayo berangkat!"
                : state.getCarriedMilk() > 0
                ? "Berangkat dengan " + state.getCarriedMilk() + " botol yang masih di sepeda."
                : "Berangkat tanpa susu... tidak apa-apa, jalan-jalan dan panen resource saja!" + why);
    }

    /** Pulang ke farm: hari tidak berganti, langit mengikuti jam saat itu. */
    public void returnToFarm() {
        scenes.switchTo(farmScene, () -> farmScene.setNight(state.isNight()));
    }

}
