package com.turboboat994849.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.turboboat994849.app.Constants;
import com.turboboat994849.app.MainGame;
import com.turboboat994849.app.UiFactory;

public class SettingsScreen implements Screen {

    private final MainGame game;
    private OrthographicCamera camera;
    private Viewport            viewport;

    private static final String BG = "backgrounds/menu/1_1.png";

    // Toggle state
    private boolean musicOn;
    private boolean sfxOn;

    // Button rectangles
    private final Rectangle rectMusicToggle = new Rectangle();
    private final Rectangle rectSfxToggle   = new Rectangle();
    private final Rectangle rectMenu        = new Rectangle();

    public SettingsScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        // Load persisted settings
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        musicOn = prefs.getBoolean(Constants.PREF_MUSIC, true);
        sfxOn   = prefs.getBoolean(Constants.PREF_SFX,   true);
        game.musicEnabled = musicOn;
        game.sfxEnabled   = sfxOn;

        // Layout
        float cx  = Constants.WORLD_WIDTH / 2f;
        float bw  = Constants.BTN_MAIN_W;
        float bh  = Constants.BTN_MAIN_H;
        float bx  = cx - bw / 2f;
        float topY = 560f;

        rectMusicToggle.set(bx, topY,           bw, bh);
        rectSfxToggle  .set(bx, topY - bh - 28, bw, bh);
        rectMenu       .set(bx, topY - (bh + 28) * 2 - 20, bw, bh);

        setupInput();
        game.playMusic("sounds/music/music_menu.ogg");
    }

    private void setupInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    game.setScreen(new MainMenuScreen(game));
                    return true;
                }
                return false;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                float[] world = screenToWorld(screenX, screenY);
                float wx = world[0], wy = world[1];

                if (rectMusicToggle.contains(wx, wy)) {
                    musicOn = !musicOn;
                    game.musicEnabled = musicOn;
                    Preferences p = Gdx.app.getPreferences(Constants.PREFS_NAME);
                    p.putBoolean(Constants.PREF_MUSIC, musicOn);
                    p.flush();
                    if (game.currentMusic != null) {
                        if (musicOn) game.currentMusic.play();
                        else         game.currentMusic.pause();
                    }
                    playToggle();
                    return true;
                }
                if (rectSfxToggle.contains(wx, wy)) {
                    sfxOn = !sfxOn;
                    game.sfxEnabled = sfxOn;
                    Preferences p = Gdx.app.getPreferences(Constants.PREFS_NAME);
                    p.putBoolean(Constants.PREF_SFX, sfxOn);
                    p.flush();
                    playToggle();
                    return true;
                }
                if (rectMenu.contains(wx, wy)) {
                    playClick();
                    game.setScreen(new MainMenuScreen(game));
                    return true;
                }
                return false;
            }
        }));
    }

    @Override
    public void show() {
        setupInput();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        game.batch.setProjectionMatrix(camera.combined);
        game.shapeRenderer.setProjectionMatrix(camera.combined);

        // Background
        game.batch.begin();
        game.batch.draw(game.manager.get(BG, Texture.class),
                0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);

        // Header
        game.fontTitle.setColor(UiFactory.COLOR_ACCENT);
        game.fontTitle.draw(game.batch, "SETTINGS", 0, Constants.WORLD_HEIGHT - 60f,
                Constants.WORLD_WIDTH, 1, false);

        // Section label
        game.fontBody.setColor(Color.WHITE);
        game.fontBody.draw(game.batch, "AUDIO",
                rectMusicToggle.x, rectMusicToggle.y + rectMusicToggle.height + 32f);
        game.batch.end();

        // Music toggle
        String musicLabel = musicOn ? "MUSIC  ON" : "MUSIC  OFF";
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                musicLabel,
                rectMusicToggle.x, rectMusicToggle.y,
                rectMusicToggle.width, rectMusicToggle.height);

        // SFX toggle
        String sfxLabel = sfxOn ? "SFX  ON" : "SFX  OFF";
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                sfxLabel,
                rectSfxToggle.x, rectSfxToggle.y,
                rectSfxToggle.width, rectSfxToggle.height);

        // Main Menu
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "MAIN MENU",
                rectMenu.x, rectMenu.y, rectMenu.width, rectMenu.height);
    }

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {}

    // -------------------------------------------------------------------------

    private float[] screenToWorld(int sx, int sy) {
        float wx = sx * (Constants.WORLD_WIDTH  / Gdx.graphics.getWidth());
        float wy = (Gdx.graphics.getHeight() - sy) * (Constants.WORLD_HEIGHT / Gdx.graphics.getHeight());
        return new float[]{wx, wy};
    }

    private void playClick() {
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_button_click.ogg", Sound.class).play(1f);
    }

    private void playToggle() {
        // always play toggle sfx regardless of sfxEnabled so the user hears confirmation
        game.manager.get("sounds/sfx/sfx_toggle.ogg", Sound.class).play(0.8f);
    }
}
