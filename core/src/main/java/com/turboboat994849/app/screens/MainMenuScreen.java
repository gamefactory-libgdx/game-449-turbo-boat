package com.turboboat994849.app.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.turboboat994849.app.Constants;
import com.turboboat994849.app.MainGame;
import com.turboboat994849.app.UiFactory;

public class MainMenuScreen implements Screen {

    private final MainGame game;
    private OrthographicCamera camera;
    private Viewport            viewport;

    private static final String BG = "backgrounds/menu/1_1.png";

    // Button rects (for hit-testing)
    private final Rectangle rectPlay         = new Rectangle();
    private final Rectangle rectGarage       = new Rectangle();
    private final Rectangle rectSettings     = new Rectangle();
    private final Rectangle rectLeaderboard  = new Rectangle();

    private final GlyphLayout titleLayout = new GlyphLayout();

    public MainMenuScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);

        // Load background if needed
        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        // Layout buttons (centred horizontally)
        float cx   = Constants.WORLD_WIDTH / 2f;
        float bw   = Constants.BTN_MAIN_W;
        float bh   = Constants.BTN_MAIN_H;
        float bx   = cx - bw / 2f;
        float startY = 420f;
        float gap    = bh + 20f;

        rectPlay.set(bx, startY, bw, bh);
        rectGarage.set(bx, startY - gap, bw, bh);
        rectLeaderboard.set(bx, startY - 2 * gap, bw, bh);
        rectSettings.set(bx, startY - 3 * gap, bw, bh);

        titleLayout.setText(game.fontTitle, "TURBO BOAT");

        setupInput();
        game.playMusic("sounds/music/music_menu.ogg");
    }

    private void setupInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                // Main menu — back key exits cleanly (no action)
                return false;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                float[] world = screenToWorld(screenX, screenY);
                float wx = world[0], wy = world[1];

                if (rectPlay.contains(wx, wy)) {
                    playClick();
                    game.setScreen(new CourseSelectScreen(game));
                    return true;
                }
                if (rectGarage.contains(wx, wy)) {
                    playClick();
                    game.setScreen(new GarageScreen(game));
                    return true;
                }
                if (rectLeaderboard.contains(wx, wy)) {
                    playClick();
                    game.setScreen(new LeaderboardScreen(game));
                    return true;
                }
                if (rectSettings.contains(wx, wy)) {
                    playClick();
                    game.setScreen(new SettingsScreen(game));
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

        // Title
        float tx = (Constants.WORLD_WIDTH - titleLayout.width) / 2f;
        float ty = Constants.WORLD_HEIGHT - 80f;
        game.fontTitle.setColor(UiFactory.COLOR_ACCENT);
        game.fontTitle.draw(game.batch, "TURBO BOAT", tx, ty);
        game.batch.end();

        // Buttons
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "PLAY", rectPlay.x, rectPlay.y, rectPlay.width, rectPlay.height);
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "GARAGE", rectGarage.x, rectGarage.y, rectGarage.width, rectGarage.height);
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "LEADERBOARD", rectLeaderboard.x, rectLeaderboard.y, rectLeaderboard.width, rectLeaderboard.height);
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "SETTINGS", rectSettings.x, rectSettings.y, rectSettings.width, rectSettings.height);
    }

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        // Background owned by manager — not disposed here
    }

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
}
