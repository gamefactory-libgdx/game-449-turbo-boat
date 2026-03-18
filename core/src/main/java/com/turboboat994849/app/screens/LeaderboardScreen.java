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

public class LeaderboardScreen implements Screen {

    private final MainGame game;
    private OrthographicCamera camera;
    private Viewport            viewport;

    private static final String BG = "backgrounds/menu/1_1.png";

    private final int[]     scores = new int[Constants.LEADERBOARD_SIZE];
    private final Rectangle rectMenu = new Rectangle();

    public LeaderboardScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        // Load top-10 scores
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            scores[i] = prefs.getInteger(Constants.PREF_LB_PREFIX + i, 0);
        }

        // Main Menu button
        float bw = Constants.BTN_MAIN_W;
        float bh = Constants.BTN_MAIN_H;
        rectMenu.set((Constants.WORLD_WIDTH - bw) / 2f, 60f, bw, bh);

        setupInput();
        game.playMusic("sounds/music/music_menu.ogg");
    }

    /**
     * Inserts a new score into the top-10 leaderboard stored in SharedPreferences.
     * Call this whenever a game ends.
     */
    public static void addScore(int score) {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);

        int[] existing = new int[Constants.LEADERBOARD_SIZE];
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            existing[i] = prefs.getInteger(Constants.PREF_LB_PREFIX + i, 0);
        }

        // Insert in sorted order (descending) — simple insertion
        int[] updated = new int[Constants.LEADERBOARD_SIZE];
        boolean inserted = false;
        int ui = 0;
        for (int i = 0; i < Constants.LEADERBOARD_SIZE && ui < Constants.LEADERBOARD_SIZE; i++) {
            if (!inserted && score > existing[i]) {
                updated[ui++] = score;
                inserted = true;
            }
            if (ui < Constants.LEADERBOARD_SIZE) {
                updated[ui++] = existing[i];
            }
        }
        if (!inserted && ui < Constants.LEADERBOARD_SIZE) {
            updated[ui] = score;
        }

        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            prefs.putInteger(Constants.PREF_LB_PREFIX + i, updated[i]);
        }
        prefs.flush();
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
                if (rectMenu.contains(world[0], world[1])) {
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
        game.fontTitle.draw(game.batch, "LEADERBOARD",
                0, Constants.WORLD_HEIGHT - 60f, Constants.WORLD_WIDTH, 1, false);

        // Subtitle
        game.fontBody.setColor(new Color(1f, 1f, 1f, 0.6f));
        game.fontBody.draw(game.batch, "Local Scores",
                0, Constants.WORLD_HEIGHT - 120f, Constants.WORLD_WIDTH, 1, false);

        game.batch.end();

        // Row backgrounds + text
        float rowW  = 440f;
        float rowH  = 52f;
        float rowX  = (Constants.WORLD_WIDTH - rowW) / 2f;
        float startY = Constants.WORLD_HEIGHT - 160f;
        float rowGap = rowH + 6f;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        game.shapeRenderer.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            float ry = startY - i * rowGap;
            if (i == 0) {
                game.shapeRenderer.setColor(new Color(1f, 0.84f, 0f, 0.18f)); // gold tint for rank 1
            } else {
                game.shapeRenderer.setColor(new Color(0x2A5F8Dff));
            }
            game.shapeRenderer.rect(rowX, ry - rowH, rowW, rowH);
        }
        game.shapeRenderer.end();

        // Row text
        game.batch.begin();
        float padding = 12f;
        for (int i = 0; i < Constants.LEADERBOARD_SIZE; i++) {
            float ry = startY - i * rowGap - rowH / 2f + 8f;

            // Rank
            game.fontBody.setColor(new Color(0xFFD700ff));
            game.fontBody.draw(game.batch, (i + 1) + ".", rowX + padding, ry);

            // Score
            if (scores[i] > 0) {
                game.fontBody.setColor(UiFactory.COLOR_ACCENT);
                game.fontBody.draw(game.batch, String.valueOf(scores[i]),
                        rowX + rowW - padding - 80f, ry);
            } else {
                game.fontBody.setColor(new Color(1f, 1f, 1f, 0.3f));
                game.fontBody.draw(game.batch, "---",
                        rowX + rowW - padding - 60f, ry);
            }
        }
        game.batch.end();

        // Main Menu button
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "MAIN MENU", rectMenu.x, rectMenu.y, rectMenu.width, rectMenu.height);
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
}
