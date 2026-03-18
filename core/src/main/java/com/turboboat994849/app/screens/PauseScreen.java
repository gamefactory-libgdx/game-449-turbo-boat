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
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.turboboat994849.app.Constants;
import com.turboboat994849.app.MainGame;
import com.turboboat994849.app.UiFactory;

public class PauseScreen implements Screen {

    private final MainGame game;
    private final Screen   previousScreen;
    private final int      courseId;

    private OrthographicCamera camera;
    private Viewport            viewport;

    private static final String BG = "backgrounds/menu/1_1.png";

    private final Rectangle rectResume  = new Rectangle();
    private final Rectangle rectRestart = new Rectangle();
    private final Rectangle rectMenu    = new Rectangle();

    public PauseScreen(MainGame game, Screen previousScreen, int courseId) {
        this.game           = game;
        this.previousScreen = previousScreen;
        this.courseId       = courseId;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        // Three buttons centred vertically
        float cx = Constants.WORLD_WIDTH / 2f;
        float bw = Constants.BTN_MAIN_W;
        float bh = Constants.BTN_MAIN_H;
        float bx = cx - bw / 2f;
        float midY = Constants.WORLD_HEIGHT / 2f;

        rectResume .set(bx, midY + bh + 20f, bw, bh);
        rectRestart.set(bx, midY,             bw, bh);
        rectMenu   .set(bx, midY - bh - 20f, bw, bh);

        setupInput();
    }

    private void setupInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    // Resume on back key
                    game.setScreen(previousScreen);
                    return true;
                }
                return false;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                float[] world = screenToWorld(screenX, screenY);
                float wx = world[0], wy = world[1];

                if (rectResume.contains(wx, wy)) {
                    playClick();
                    game.setScreen(previousScreen);
                    return true;
                }
                if (rectRestart.contains(wx, wy)) {
                    playClick();
                    game.setScreen(new GameScreen(game, courseId));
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

        // Dark overlay
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        game.shapeRenderer.setColor(0f, 0f, 0f, 0.65f);
        game.shapeRenderer.rect(0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.shapeRenderer.end();

        // "PAUSED" title
        game.batch.begin();
        game.fontTitle.setColor(UiFactory.COLOR_ACCENT);
        game.fontTitle.draw(game.batch, "PAUSED",
                0, Constants.WORLD_HEIGHT / 2f + rectResume.height * 2f + 80f,
                Constants.WORLD_WIDTH, 1, false);
        game.batch.end();

        // Buttons
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "RESUME",    rectResume.x,  rectResume.y,  rectResume.width,  rectResume.height);
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "RESTART",   rectRestart.x, rectRestart.y, rectRestart.width, rectRestart.height);
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "MAIN MENU", rectMenu.x,    rectMenu.y,    rectMenu.width,    rectMenu.height);
    }

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}
    @Override public void dispose() {}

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
