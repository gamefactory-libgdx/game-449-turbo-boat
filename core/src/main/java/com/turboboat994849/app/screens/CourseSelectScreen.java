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
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.turboboat994849.app.Constants;
import com.turboboat994849.app.MainGame;
import com.turboboat994849.app.UiFactory;

public class CourseSelectScreen implements Screen {

    private final MainGame game;
    private OrthographicCamera camera;
    private Viewport            viewport;

    private static final String BG = "backgrounds/menu/1_1.png";

    // Card rectangles (click detection)
    private final Rectangle rectAmazon = new Rectangle();
    private final Rectangle rectArctic = new Rectangle();
    private final Rectangle rectNeon   = new Rectangle();
    private final Rectangle rectBack   = new Rectangle();

    // Card layout constants
    private static final float CARD_W  = 400f;
    private static final float CARD_H  = 140f;
    private static final float CARD_X  = (Constants.WORLD_WIDTH - CARD_W) / 2f;
    private static final float CARD_GAP = 20f;

    private final GlyphLayout layout = new GlyphLayout();

    public CourseSelectScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        // Stack 3 cards: top card highest Y
        float topY = 580f;
        rectAmazon.set(CARD_X, topY,                       CARD_W, CARD_H);
        rectArctic.set(CARD_X, topY - (CARD_H + CARD_GAP), CARD_W, CARD_H);
        rectNeon  .set(CARD_X, topY - 2*(CARD_H + CARD_GAP), CARD_W, CARD_H);

        // Back button: top-left
        rectBack.set(16f, Constants.WORLD_HEIGHT - 64f, 48f, 48f);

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

                if (rectBack.contains(wx, wy)) {
                    playBack();
                    game.setScreen(new MainMenuScreen(game));
                    return true;
                }
                if (rectAmazon.contains(wx, wy)) {
                    playClick();
                    game.setScreen(new GameScreen(game, Constants.COURSE_AMAZON));
                    return true;
                }
                if (rectArctic.contains(wx, wy)) {
                    playClick();
                    game.setScreen(new GameScreen(game, Constants.COURSE_ARCTIC));
                    return true;
                }
                if (rectNeon.contains(wx, wy)) {
                    playClick();
                    game.setScreen(new GameScreen(game, Constants.COURSE_NEON));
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

        // Draw semi-transparent overlay
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        game.shapeRenderer.setColor(0f, 0f, 0f, 0.45f);
        game.shapeRenderer.rect(0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.shapeRenderer.end();

        // Draw course cards
        drawCard(rectAmazon, "AMAZON DELTA",  "EASY",   new Color(0x2D6A1Aff));
        drawCard(rectArctic, "ARCTIC FJORD",  "MEDIUM", new Color(0x1A4A6Aff));
        drawCard(rectNeon,   "NEON CANAL",    "HARD",   new Color(0x4A1A6Aff));

        // Back button
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "< BACK", rectBack.x, rectBack.y, rectBack.width + 40f, rectBack.height);

        // Header title
        game.batch.begin();
        game.fontTitle.setColor(UiFactory.COLOR_ACCENT);
        layout.setText(game.fontTitle, "SELECT COURSE");
        float tx = (Constants.WORLD_WIDTH - layout.width) / 2f;
        game.fontTitle.draw(game.batch, "SELECT COURSE", tx, Constants.WORLD_HEIGHT - 40f);
        game.batch.end();
    }

    private void drawCard(Rectangle card, String title, String difficulty, Color bgColor) {
        float r = 12f;
        // Card background
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        // Shadow
        UiFactory.drawRoundedRect(game.shapeRenderer, new Color(0f, 0f, 0f, 0.4f),
                card.x + 4f, card.y - 4f, card.width, card.height, r);
        // Card fill
        UiFactory.drawRoundedRect(game.shapeRenderer, bgColor,
                card.x, card.y, card.width, card.height, r);
        // Border accent
        UiFactory.drawRoundedRect(game.shapeRenderer, new Color(UiFactory.COLOR_PRIMARY.r,
                UiFactory.COLOR_PRIMARY.g, UiFactory.COLOR_PRIMARY.b, 0.7f),
                card.x + 2f, card.y + 2f, card.width - 4f, card.height - 4f, r - 2f);
        game.shapeRenderer.end();

        // SELECT button inside card
        float btnW = 120f, btnH = 40f;
        float btnX = card.x + card.width - btnW - 16f;
        float btnY = card.y + 16f;
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "SELECT", btnX, btnY, btnW, btnH);

        // Card text
        game.batch.begin();
        game.fontBody.setColor(Color.WHITE);
        game.fontBody.draw(game.batch, title, card.x + 16f, card.y + card.height - 20f);

        game.fontBody.setColor(UiFactory.COLOR_ACCENT);
        game.fontBody.draw(game.batch, "DIFFICULTY: " + difficulty,
                card.x + 16f, card.y + card.height - 50f);
        game.batch.end();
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

    private void playBack() {
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_button_back.ogg", Sound.class).play(1f);
    }
}
