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
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.turboboat994849.app.Constants;
import com.turboboat994849.app.MainGame;
import com.turboboat994849.app.UiFactory;

public class GarageScreen implements Screen {

    private final MainGame game;
    private OrthographicCamera camera;
    private Viewport            viewport;

    private static final String BG = "backgrounds/menu/1_1.png";

    // Boat skins: 3 skins
    private static final String[] SKIN_SPRITES = {
        "sprites/vehicle/sports_yellow.png",
        "sprites/vehicle/sports_red.png",
        "sprites/vehicle/sports_green.png"
    };
    private static final String[] SKIN_NAMES = {"YELLOW BOAT", "RED BOAT", "GREEN BOAT"};
    private static final int[]    SKIN_PRICES = {0, Constants.SKIN_2_PRICE, Constants.SKIN_3_PRICE};
    // Prefs keys for ownership
    private static final String[] SKIN_OWNED_KEYS = {"skin0owned", "skin1owned", "skin2owned"};

    // Card layout: 3 cards horizontally
    private static final float CARD_W   = 120f;
    private static final float CARD_H   = 180f;
    private static final float CARD_GAP = 20f;
    private static final float CARDS_TOTAL_W = 3 * CARD_W + 2 * CARD_GAP;
    private static final float CARDS_START_X = (Constants.WORLD_WIDTH - CARDS_TOTAL_W) / 2f;
    private static final float CARDS_Y = 380f;

    private final Rectangle[] rectCards = new Rectangle[3];
    private final Rectangle   rectBack  = new Rectangle();

    private int selectedSkin;
    private int coins;
    private boolean[] owned = new boolean[3];

    private final GlyphLayout layout = new GlyphLayout();

    public GarageScreen(MainGame game) {
        this.game = game;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);

        if (!game.manager.isLoaded(BG)) {
            game.manager.load(BG, Texture.class);
            game.manager.finishLoading();
        }

        // Load skin sprites
        for (String path : SKIN_SPRITES) {
            if (!game.manager.isLoaded(path)) {
                game.manager.load(path, Texture.class);
            }
        }
        game.manager.finishLoading();

        // Build card rects
        for (int i = 0; i < 3; i++) {
            rectCards[i] = new Rectangle(CARDS_START_X + i * (CARD_W + CARD_GAP), CARDS_Y, CARD_W, CARD_H);
        }
        rectBack.set(16f, Constants.WORLD_HEIGHT - 64f, 88f, 48f);

        loadPrefs();
        setupInput();
        game.playMusic("sounds/music/music_menu.ogg");
    }

    private void loadPrefs() {
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        selectedSkin = prefs.getInteger(Constants.PREF_SKIN, 0);
        coins        = prefs.getInteger(Constants.PREF_COINS, 0);
        owned[0]     = true; // default always owned
        owned[1]     = prefs.getBoolean(SKIN_OWNED_KEYS[1], false);
        owned[2]     = prefs.getBoolean(SKIN_OWNED_KEYS[2], false);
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

                for (int i = 0; i < 3; i++) {
                    if (rectCards[i].contains(wx, wy)) {
                        handleCardTap(i);
                        return true;
                    }
                }
                return false;
            }
        }));
    }

    private void handleCardTap(int index) {
        if (owned[index]) {
            // Select this skin
            selectedSkin = index;
            Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
            prefs.putInteger(Constants.PREF_SKIN, selectedSkin);
            prefs.flush();
            playClick();
        } else {
            // Try to buy
            if (coins >= SKIN_PRICES[index]) {
                coins -= SKIN_PRICES[index];
                owned[index] = true;
                selectedSkin = index;
                Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
                prefs.putInteger(Constants.PREF_COINS, coins);
                prefs.putBoolean(SKIN_OWNED_KEYS[index], true);
                prefs.putInteger(Constants.PREF_SKIN, selectedSkin);
                prefs.flush();
                if (game.sfxEnabled)
                    game.manager.get("sounds/sfx/sfx_power_up.ogg", Sound.class).play(1f);
            } else {
                // Not enough coins — play denied sound
                if (game.sfxEnabled)
                    game.manager.get("sounds/sfx/sfx_hit.ogg", Sound.class).play(0.5f);
            }
        }
    }

    @Override
    public void show() {
        loadPrefs();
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
        game.shapeRenderer.setColor(0f, 0f, 0f, 0.5f);
        game.shapeRenderer.rect(0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.shapeRenderer.end();

        // Header
        game.batch.begin();
        game.fontTitle.setColor(UiFactory.COLOR_ACCENT);
        layout.setText(game.fontTitle, "GARAGE");
        game.fontTitle.draw(game.batch, "GARAGE",
                (Constants.WORLD_WIDTH - layout.width) / 2f, Constants.WORLD_HEIGHT - 40f);

        // Coin balance
        game.fontBody.setColor(UiFactory.COLOR_ACCENT);
        game.fontBody.draw(game.batch, "COINS: " + coins,
                Constants.WORLD_WIDTH - 180f, Constants.WORLD_HEIGHT - 20f);
        game.batch.end();

        // Draw skin cards
        for (int i = 0; i < 3; i++) {
            drawSkinCard(i);
        }

        // Back button
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "< BACK", rectBack.x, rectBack.y, rectBack.width, rectBack.height);

        // Instruction text
        game.batch.begin();
        game.fontBody.setColor(Color.WHITE);
        game.fontBody.draw(game.batch, "TAP A BOAT TO SELECT OR BUY",
                0, 320f, Constants.WORLD_WIDTH, 1, false);
        game.batch.end();
    }

    private void drawSkinCard(int index) {
        Rectangle card = rectCards[index];
        boolean isSelected = (index == selectedSkin);
        boolean isOwned    = owned[index];

        float r = 12f;
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        // Shadow
        UiFactory.drawRoundedRect(game.shapeRenderer, new Color(0f, 0f, 0f, 0.4f),
                card.x + 4f, card.y - 4f, card.width, card.height, r);
        // Card background
        Color cardColor = isSelected
                ? new Color(0x0288D1cc)
                : new Color(UiFactory.COLOR_BG.r, UiFactory.COLOR_BG.g, UiFactory.COLOR_BG.b, 0.9f);
        UiFactory.drawRoundedRect(game.shapeRenderer, cardColor, card.x, card.y, card.width, card.height, r);
        // Selected border (accent glow)
        if (isSelected) {
            UiFactory.drawRoundedRect(game.shapeRenderer, UiFactory.COLOR_ACCENT,
                    card.x - 2f, card.y - 2f, card.width + 4f, card.height + 4f, r + 2f);
            UiFactory.drawRoundedRect(game.shapeRenderer, cardColor,
                    card.x, card.y, card.width, card.height, r);
        }
        game.shapeRenderer.end();

        // Boat preview sprite (centred in upper half of card)
        Texture skinTex = game.manager.get(SKIN_SPRITES[index], Texture.class);
        float sprW = 80f, sprH = 80f;
        float sprX = card.x + (card.width  - sprW) / 2f;
        float sprY = card.y + card.height  - sprH - 16f;
        game.batch.begin();
        game.batch.draw(skinTex, sprX, sprY, sprW, sprH);

        // Skin name
        game.fontBody.setColor(Color.WHITE);
        layout.setText(game.fontBody, SKIN_NAMES[index]);
        game.fontBody.draw(game.batch, SKIN_NAMES[index],
                card.x + (card.width - layout.width) / 2f,
                card.y + 80f);
        game.batch.end();

        // Buy / owned / selected label button
        String btnLabel;
        if (isSelected)       btnLabel = "SELECTED";
        else if (isOwned)     btnLabel = "SELECT";
        else                  btnLabel = SKIN_PRICES[index] + " C";

        float btnW = card.width - 16f;
        float btnH = 36f;
        float btnX = card.x + 8f;
        float btnY = card.y + 8f;
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                btnLabel, btnX, btnY, btnW, btnH);
    }

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        // Skin sprites unloaded by manager lifecycle — nothing extra here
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

    private void playBack() {
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_button_back.ogg", Sound.class).play(1f);
    }
}
