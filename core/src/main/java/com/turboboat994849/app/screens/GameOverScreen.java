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

public class GameOverScreen implements Screen {

    private final MainGame game;
    private final int      score;
    private final int      coinsEarned;
    private final int      bestScore;

    private OrthographicCamera camera;
    private Viewport            viewport;

    private static final String BG = "backgrounds/menu/1_1.png";

    private final Rectangle rectRetry = new Rectangle();
    private final Rectangle rectMenu  = new Rectangle();

    /**
     * @param score      final score for this run
     * @param extra      coins earned during this run
     */
    public GameOverScreen(MainGame game, int score, int extra) {
        this.game        = game;
        this.score       = score;
        this.coinsEarned = extra;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        // Persist high score and leaderboard
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        int prev = prefs.getInteger(Constants.PREF_HIGH_SCORE, 0);
        bestScore = Math.max(prev, score);
        if (score > prev) {
            prefs.putInteger(Constants.PREF_HIGH_SCORE, score);
            prefs.flush();
        }

        // Persist coins
        int totalCoins = prefs.getInteger(Constants.PREF_COINS, 0) + coinsEarned;
        prefs.putInteger(Constants.PREF_COINS, totalCoins);
        prefs.flush();

        // Add to leaderboard
        LeaderboardScreen.addScore(score);

        // Layout — two side-by-side buttons near the bottom
        float cx  = Constants.WORLD_WIDTH / 2f;
        float bw  = (Constants.BTN_MAIN_W - 16f) / 2f;
        float bh  = Constants.BTN_MAIN_H;
        float gap = 12f;
        float by  = 180f;

        rectRetry.set(cx - bw - gap / 2f, by, bw, bh);
        rectMenu .set(cx + gap / 2f,      by, bw, bh);

        setupInput();
        game.playMusicOnce("sounds/music/music_game_over.ogg");
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_game_over.ogg", Sound.class).play(1f);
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

                if (rectRetry.contains(wx, wy)) {
                    playClick();
                    game.setScreen(new CourseSelectScreen(game));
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
        game.batch.end();

        // Dark overlay panel
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        float px = (Constants.WORLD_WIDTH  - 320f) / 2f;
        float py = (Constants.WORLD_HEIGHT - 480f) / 2f;
        game.shapeRenderer.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
        game.shapeRenderer.setColor(0f, 0f, 0f, 0.65f);
        game.shapeRenderer.rect(px, py, 320f, 480f);
        game.shapeRenderer.end();

        // Text
        game.batch.begin();

        game.fontTitle.setColor(UiFactory.COLOR_ACCENT);
        game.fontTitle.draw(game.batch, "GAME OVER",
                0, py + 460f, Constants.WORLD_WIDTH, 1, false);

        game.fontBody.setColor(Color.WHITE);
        game.fontBody.draw(game.batch, "SCORE:  " + score,
                0, py + 370f, Constants.WORLD_WIDTH, 1, false);

        game.fontBody.setColor(UiFactory.COLOR_ACCENT);
        game.fontBody.draw(game.batch, "BEST:   " + bestScore,
                0, py + 320f, Constants.WORLD_WIDTH, 1, false);

        game.fontBody.setColor(new Color(0xFFD700ff));
        game.fontBody.draw(game.batch, "COINS +  " + coinsEarned,
                0, py + 270f, Constants.WORLD_WIDTH, 1, false);

        game.batch.end();

        // Buttons
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "RETRY", rectRetry.x, rectRetry.y, rectRetry.width, rectRetry.height);
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "MENU",  rectMenu.x,  rectMenu.y,  rectMenu.width,  rectMenu.height);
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
