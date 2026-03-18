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
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.turboboat994849.app.Constants;
import com.turboboat994849.app.MainGame;
import com.turboboat994849.app.UiFactory;

public class GameScreen implements Screen {

    // -------------------------------------------------------------------------
    // Inner data classes
    // -------------------------------------------------------------------------

    private static class Obstacle {
        float x, y;
        int   texIndex;   // index into OBSTACLE_TEXTURES
        Rectangle rect;

        Obstacle(float x, float y, int texIndex) {
            this.x        = x;
            this.y        = y;
            this.texIndex = texIndex;
            this.rect     = new Rectangle(x, y, Constants.OBSTACLE_WIDTH, Constants.OBSTACLE_HEIGHT);
        }

        void setPosition(float nx, float ny) {
            x = nx; y = ny;
            rect.setPosition(nx, ny);
        }
    }

    private static class FuelCan {
        float x, y;
        boolean active;
        Rectangle rect;

        FuelCan(float x, float y) {
            this.x      = x;
            this.y      = y;
            this.active = true;
            this.rect   = new Rectangle(x, y, Constants.FUEL_WIDTH, Constants.FUEL_HEIGHT);
        }

        void setPosition(float nx, float ny) {
            x = nx; y = ny;
            rect.setPosition(nx, ny);
        }
    }

    // -------------------------------------------------------------------------
    // Fields
    // -------------------------------------------------------------------------

    private final MainGame game;
    private final int      courseId;

    private OrthographicCamera camera;
    private Viewport            viewport;

    // Background for this course
    private static final String[] COURSE_BG = {
        "backgrounds/game/background-1_1.png",
        "backgrounds/game/background-2_1.png",
        "backgrounds/game/background-3_1.png"
    };

    // Player skins — vehicle sprites
    private static final String[] SKIN_SPRITES = {
        "sprites/vehicle/sports_yellow.png",
        "sprites/vehicle/sports_red.png",
        "sprites/vehicle/sports_green.png"
    };

    // Obstacle vehicle textures
    private static final String[] OBSTACLE_TEXTURES = {
        "sprites/vehicle/sedan.png",
        "sprites/vehicle/bus.png",
        "sprites/vehicle/police.png",
        "sprites/vehicle/suv.png",
        "sprites/vehicle/kart.png"
    };

    // Lane center X positions
    private static final float[] LANE_CENTERS = {
        Constants.LANE_LEFT_X + Constants.LANE_WIDTH / 2f,
        Constants.LANE_LEFT_X + Constants.LANE_WIDTH * 1.5f,
        Constants.LANE_LEFT_X + Constants.LANE_WIDTH * 2.5f
    };

    // Player
    private int   playerLane   = 1;           // start in middle lane
    private float playerX;                    // current X (lerped)
    private float playerTargetX;              // target X (snaps to lane center)
    private final float playerY = Constants.PLAYER_START_Y;

    // Obstacle list (collidable only)
    private final Array<Obstacle> obstacles = new Array<>();

    // Fuel cans (collectibles only — never in obstacle list)
    private final Array<FuelCan> fuelCans = new Array<>();

    // Scroll / speed
    private float scrollSpeed;
    private float diffMult;

    // Turbo
    private float   turboMeter  = 0f;
    private boolean turboActive = false;

    // Timers
    private float obstacleTimer = 0f;
    private float fuelTimer     = 0f;
    private float scoreTimer    = 0f;

    // Score and coins
    private int score       = 0;
    private int coinsEarned = 0;

    // State
    private boolean gameOver = false;

    // HUD rectangles
    private final Rectangle rectPause = new Rectangle();
    private final Rectangle rectTurbo = new Rectangle();

    // Skin selection
    private int skinIndex = 0;

    private final GlyphLayout glyphLayout = new GlyphLayout();

    // Course-specific accent colours for HUD
    private static final Color[] COURSE_ACCENT = {
        new Color(0x06D6A0ff),  // Amazon — mint green
        new Color(0xAADDFFff),  // Arctic — ice blue
        new Color(0x00F0FFff)   // Neon — cyan
    };

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    public GameScreen(MainGame game, int courseId) {
        this.game     = game;
        this.courseId = courseId;

        camera   = new OrthographicCamera();
        viewport = new StretchViewport(Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT, camera);

        // Read prefs
        Preferences prefs = Gdx.app.getPreferences(Constants.PREFS_NAME);
        skinIndex = prefs.getInteger(Constants.PREF_SKIN, 0);
        int diff  = prefs.getInteger(Constants.PREF_DIFFICULTY, 1);
        switch (diff) {
            case 0:  diffMult = Constants.DIFF_EASY_MULT;   break;
            case 2:  diffMult = Constants.DIFF_HARD_MULT;   break;
            default: diffMult = Constants.DIFF_NORMAL_MULT; break;
        }
        game.musicEnabled = prefs.getBoolean(Constants.PREF_MUSIC, true);
        game.sfxEnabled   = prefs.getBoolean(Constants.PREF_SFX,   true);

        scrollSpeed = Constants.OBSTACLE_SCROLL_SPEED_BASE * diffMult;

        // Initial player position (middle lane)
        playerX       = LANE_CENTERS[playerLane] - Constants.PLAYER_WIDTH / 2f;
        playerTargetX = playerX;

        // Load assets
        String bgPath = COURSE_BG[courseId];
        if (!game.manager.isLoaded(bgPath)) {
            game.manager.load(bgPath, Texture.class);
        }
        for (String path : SKIN_SPRITES) {
            if (!game.manager.isLoaded(path)) game.manager.load(path, Texture.class);
        }
        for (String path : OBSTACLE_TEXTURES) {
            if (!game.manager.isLoaded(path)) game.manager.load(path, Texture.class);
        }
        game.manager.finishLoading();

        // HUD buttons
        rectPause.set(Constants.HUD_MARGIN, Constants.WORLD_HEIGHT - Constants.BTN_BACK_SIZE - Constants.HUD_MARGIN,
                Constants.BTN_BACK_SIZE + 20f, Constants.BTN_BACK_SIZE);
        // Turbo button: bottom-right area
        rectTurbo.set(Constants.WORLD_WIDTH - 120f - Constants.HUD_MARGIN, Constants.HUD_MARGIN,
                120f, 50f);

        setupInput();
        game.playMusic("sounds/music/music_gameplay.ogg");
    }

    // -------------------------------------------------------------------------
    // Input
    // -------------------------------------------------------------------------

    private void setupInput() {
        Gdx.input.setInputProcessor(new InputMultiplexer(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.BACK) {
                    if (!gameOver) {
                        game.setScreen(new PauseScreen(game, GameScreen.this, courseId));
                    }
                    return true;
                }
                return false;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (gameOver) return false;

                float[] world = screenToWorld(screenX, screenY);
                float wx = world[0], wy = world[1];

                // Pause button
                if (rectPause.contains(wx, wy)) {
                    if (game.sfxEnabled)
                        game.manager.get("sounds/sfx/sfx_button_click.ogg", Sound.class).play(1f);
                    game.setScreen(new PauseScreen(game, GameScreen.this, courseId));
                    return true;
                }

                // Turbo button
                if (rectTurbo.contains(wx, wy)) {
                    if (turboMeter > 0f) {
                        turboActive = !turboActive;
                        if (game.sfxEnabled)
                            game.manager.get("sounds/sfx/sfx_power_up.ogg", Sound.class).play(0.8f);
                    }
                    return true;
                }

                // Lane switching: tap left half → left; tap right half → right
                if (wy < Constants.WORLD_HEIGHT - 80f) {
                    if (wx < Constants.WORLD_WIDTH / 2f) {
                        changeLane(-1);
                    } else {
                        changeLane(1);
                    }
                    return true;
                }
                return false;
            }
        }));
    }

    private void changeLane(int direction) {
        int newLane = playerLane + direction;
        if (newLane < 0 || newLane >= Constants.LANE_COUNT) return;
        playerLane   = newLane;
        playerTargetX = LANE_CENTERS[playerLane] - Constants.PLAYER_WIDTH / 2f;
    }

    // -------------------------------------------------------------------------
    // Screen interface
    // -------------------------------------------------------------------------

    @Override
    public void show() {
        // Re-register input when returning from PauseScreen
        setupInput();
    }

    @Override
    public void render(float delta) {
        if (!gameOver) {
            update(delta);
        }

        draw();
    }

    // -------------------------------------------------------------------------
    // Update
    // -------------------------------------------------------------------------

    private void update(float delta) {
        // Turbo state
        if (turboActive) {
            turboMeter -= Constants.TURBO_DRAIN_RATE * delta;
            if (turboMeter <= 0f) {
                turboMeter  = 0f;
                turboActive = false;
            }
        }

        float currentSpeed = scrollSpeed * (turboActive ? Constants.TURBO_SPEED_MULT : 1f);

        // Smooth player X lerp
        playerX += (playerTargetX - playerX) * Math.min(1f, 12f * delta);

        // Passive score
        scoreTimer += delta;
        if (scoreTimer >= 1f) {
            scoreTimer -= 1f;
            score      += Constants.SCORE_PER_SECOND;
            // Gradually increase scroll speed (difficulty ramp)
            scrollSpeed = Math.min(
                    scrollSpeed + Constants.OBSTACLE_SPEED_INCREMENT * diffMult * delta,
                    Constants.OBSTACLE_SCROLL_SPEED_MAX * diffMult);
        }

        // Spawn obstacles
        obstacleTimer += delta;
        if (obstacleTimer >= Constants.OBSTACLE_SPAWN_INTERVAL) {
            obstacleTimer = 0f;
            spawnObstacle();
        }

        // Spawn fuel cans
        fuelTimer += delta;
        if (fuelTimer >= Constants.FUEL_SPAWN_INTERVAL) {
            fuelTimer = 0f;
            spawnFuelCan();
        }

        // Move obstacles
        Rectangle playerRect = new Rectangle(playerX, playerY,
                Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT);

        for (int i = obstacles.size - 1; i >= 0; i--) {
            Obstacle obs = obstacles.get(i);
            obs.setPosition(obs.x, obs.y - currentSpeed * delta);

            // Collision with player
            if (obs.rect.overlaps(playerRect)) {
                triggerGameOver();
                return;
            }

            // Remove off-screen
            if (obs.y + Constants.OBSTACLE_HEIGHT < 0f) {
                obstacles.removeIndex(i);
            }
        }

        // Move fuel cans
        for (int i = fuelCans.size - 1; i >= 0; i--) {
            FuelCan fuel = fuelCans.get(i);
            fuel.setPosition(fuel.x, fuel.y - currentSpeed * delta);

            // Collect
            if (fuel.active && fuel.rect.overlaps(playerRect)) {
                fuel.active = false;
                turboMeter  = Math.min(turboMeter + Constants.TURBO_FILL_AMOUNT, Constants.TURBO_MAX);
                score      += Constants.COIN_SCORE_VALUE;
                coinsEarned += Constants.COIN_COLLECT_COINS;
                if (game.sfxEnabled)
                    game.manager.get("sounds/sfx/sfx_coin.ogg", Sound.class).play(1f);
                fuelCans.removeIndex(i);
                continue;
            }

            // Remove off-screen
            if (fuel.y + Constants.FUEL_HEIGHT < 0f) {
                fuelCans.removeIndex(i);
            }
        }
    }

    private void spawnObstacle() {
        int lane      = MathUtils.random(0, Constants.LANE_COUNT - 1);
        int texIndex  = MathUtils.random(0, OBSTACLE_TEXTURES.length - 1);
        float obsX    = LANE_CENTERS[lane] - Constants.OBSTACLE_WIDTH / 2f;
        float obsY    = Constants.WORLD_HEIGHT + Constants.OBSTACLE_HEIGHT;
        obstacles.add(new Obstacle(obsX, obsY, texIndex));
    }

    private void spawnFuelCan() {
        int lane   = MathUtils.random(0, Constants.LANE_COUNT - 1);
        float canX = LANE_CENTERS[lane] - Constants.FUEL_WIDTH / 2f;
        float canY = Constants.WORLD_HEIGHT + Constants.FUEL_HEIGHT;
        fuelCans.add(new FuelCan(canX, canY));
    }

    private void triggerGameOver() {
        gameOver = true;
        if (game.sfxEnabled)
            game.manager.get("sounds/sfx/sfx_hit.ogg", Sound.class).play(1f);
        // Navigate after a brief moment — handled in render via gameOver flag + manual screen transition
        // We immediately go to GameOverScreen
        game.setScreen(new GameOverScreen(game, score, coinsEarned));
    }

    // -------------------------------------------------------------------------
    // Draw
    // -------------------------------------------------------------------------

    private void draw() {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        game.batch.setProjectionMatrix(camera.combined);
        game.shapeRenderer.setProjectionMatrix(camera.combined);

        // Background
        game.batch.begin();
        game.batch.draw(game.manager.get(COURSE_BG[courseId], Texture.class),
                0, 0, Constants.WORLD_WIDTH, Constants.WORLD_HEIGHT);
        game.batch.end();

        // Draw lane water strips
        drawLanes();

        // Draw fuel cans
        drawFuelCans();

        // Draw obstacles
        drawObstacles();

        // Draw player
        drawPlayer();

        // Draw HUD
        drawHud();
    }

    private void drawLanes() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Semi-transparent lane overlay
        Color laneColor = new Color(UiFactory.COLOR_BG.r, UiFactory.COLOR_BG.g, UiFactory.COLOR_BG.b, 0.35f);
        for (int i = 0; i < Constants.LANE_COUNT; i++) {
            float lx = Constants.LANE_LEFT_X + i * Constants.LANE_WIDTH;
            game.shapeRenderer.setColor(laneColor);
            game.shapeRenderer.rect(lx, 0, Constants.LANE_WIDTH, Constants.WORLD_HEIGHT);
        }

        // Lane dividers
        Color divColor = new Color(1f, 1f, 1f, 0.25f);
        game.shapeRenderer.setColor(divColor);
        for (int i = 1; i < Constants.LANE_COUNT; i++) {
            float lx = Constants.LANE_LEFT_X + i * Constants.LANE_WIDTH;
            game.shapeRenderer.rect(lx - 2f, 0, 4f, Constants.WORLD_HEIGHT);
        }

        game.shapeRenderer.end();
    }

    private void drawFuelCans() {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        for (FuelCan fuel : fuelCans) {
            if (!fuel.active) continue;
            float cx = fuel.x + Constants.FUEL_WIDTH / 2f;
            float cy = fuel.y + Constants.FUEL_HEIGHT / 2f;
            float r  = Constants.FUEL_WIDTH / 2f;

            game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            // Glow halo
            game.shapeRenderer.setColor(new Color(0.1f, 1f, 0.5f, 0.3f));
            game.shapeRenderer.circle(cx, cy, r + 6f, 20);
            // Can body
            game.shapeRenderer.setColor(new Color(0.1f, 0.85f, 0.4f, 1f));
            game.shapeRenderer.circle(cx, cy, r, 20);
            game.shapeRenderer.end();

            // Label
            game.batch.begin();
            game.fontBody.setColor(Color.WHITE);
            glyphLayout.setText(game.fontBody, "F");
            game.fontBody.draw(game.batch, "F",
                    cx - glyphLayout.width / 2f,
                    cy + glyphLayout.height / 2f);
            game.batch.end();
        }
    }

    private void drawObstacles() {
        game.batch.begin();
        for (Obstacle obs : obstacles) {
            Texture tex = game.manager.get(OBSTACLE_TEXTURES[obs.texIndex], Texture.class);
            game.batch.draw(tex, obs.x, obs.y, Constants.OBSTACLE_WIDTH, Constants.OBSTACLE_HEIGHT);
        }
        game.batch.end();
    }

    private void drawPlayer() {
        Texture skinTex = game.manager.get(SKIN_SPRITES[skinIndex], Texture.class);
        game.batch.begin();
        game.batch.draw(skinTex, playerX, playerY, Constants.PLAYER_WIDTH, Constants.PLAYER_HEIGHT);
        game.batch.end();
    }

    private void drawHud() {
        Color accent = COURSE_ACCENT[courseId];

        // Score label
        game.batch.begin();
        game.fontBody.setColor(UiFactory.COLOR_ACCENT);
        game.fontBody.draw(game.batch, "SCORE: " + score,
                Constants.HUD_MARGIN, Constants.WORLD_HEIGHT - Constants.HUD_MARGIN - 10f);
        game.batch.end();

        // Turbo bar background (top-right)
        float barX = Constants.WORLD_WIDTH - Constants.HUD_TURBO_BAR_W - Constants.HUD_MARGIN;
        float barY = Constants.WORLD_HEIGHT - Constants.HUD_TURBO_BAR_H - Constants.HUD_MARGIN - 24f;
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        // Bar background
        game.shapeRenderer.setColor(new Color(0f, 0f, 0f, 0.5f));
        game.shapeRenderer.rect(barX, barY, Constants.HUD_TURBO_BAR_W, Constants.HUD_TURBO_BAR_H);
        // Bar fill — colour shifts when turbo active
        float fill = turboMeter / Constants.TURBO_MAX;
        game.shapeRenderer.setColor(turboActive ? new Color(1f, 0.4f, 0f, 1f) : accent);
        game.shapeRenderer.rect(barX, barY, Constants.HUD_TURBO_BAR_W * fill, Constants.HUD_TURBO_BAR_H);
        game.shapeRenderer.end();

        // Turbo label
        game.batch.begin();
        game.fontBody.setColor(Color.WHITE);
        game.fontBody.draw(game.batch, "TURBO",
                barX, barY + Constants.HUD_TURBO_BAR_H + 20f);
        game.batch.end();

        // Pause button (top-left)
        UiFactory.drawButton(game.shapeRenderer, game.batch, game.fontBody,
                "II", rectPause.x, rectPause.y, rectPause.width, rectPause.height);

        // Turbo activate button (bottom-right)
        String turboLabel = turboActive ? "TURBO ON" : (turboMeter > 0 ? "TURBO!" : "TURBO");
        Color turboFill = turboActive ? new Color(1f, 0.4f, 0f, 1f) : UiFactory.COLOR_PRIMARY;
        drawColoredButton(turboLabel, rectTurbo.x, rectTurbo.y, rectTurbo.width, rectTurbo.height, turboFill);
    }

    /** Draw a button with a custom fill colour. */
    private void drawColoredButton(String label, float x, float y, float w, float h, Color fillColor) {
        float r = h * 0.35f;
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        game.shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        UiFactory.drawRoundedRect(game.shapeRenderer, new Color(0f, 0f, 0f, 0.4f),
                x + 3f, y - 3f, w, h, r);
        UiFactory.drawRoundedRect(game.shapeRenderer, fillColor, x, y, w, h, r);
        game.shapeRenderer.end();

        game.batch.begin();
        glyphLayout.setText(game.fontBody, label);
        game.fontBody.setColor(Color.WHITE);
        game.fontBody.draw(game.batch, label,
                x + (w - glyphLayout.width) / 2f,
                y + (h + glyphLayout.height) / 2f);
        game.batch.end();
    }

    // -------------------------------------------------------------------------
    // Lifecycle
    // -------------------------------------------------------------------------

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        // Assets managed by AssetManager — not disposed here
    }

    // -------------------------------------------------------------------------

    private float[] screenToWorld(int sx, int sy) {
        float wx = sx * (Constants.WORLD_WIDTH  / Gdx.graphics.getWidth());
        float wy = (Gdx.graphics.getHeight() - sy) * (Constants.WORLD_HEIGHT / Gdx.graphics.getHeight());
        return new float[]{wx, wy};
    }
}
