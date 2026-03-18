package com.turboboat994849.app;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.turboboat994849.app.screens.MainMenuScreen;

public class MainGame extends Game {

    public SpriteBatch   batch;
    public ShapeRenderer shapeRenderer;
    public AssetManager  manager;

    public BitmapFont fontBody;
    public BitmapFont fontTitle;

    public boolean musicEnabled = true;
    public boolean sfxEnabled   = true;
    public Music   currentMusic = null;

    @Override
    public void create() {
        batch         = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        manager       = new AssetManager();

        // Generate fonts — ASSIGNED FONTS:
        //   Title font: assets/fonts/MotionControlBold.otf
        //   Body  font: assets/fonts/Born2bSporty.otf
        FreeTypeFontGenerator bodyGen  = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Born2bSporty.otf"));
        FreeTypeFontGenerator titleGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/MotionControlBold.otf"));

        FreeTypeFontGenerator.FreeTypeFontParameter param = new FreeTypeFontGenerator.FreeTypeFontParameter();

        // Body font
        param.size        = Constants.FONT_SIZE_BODY;
        param.borderWidth = 2;
        param.borderColor = new Color(0f, 0f, 0f, 0.85f);
        fontBody = bodyGen.generateFont(param);

        // Title font
        param.size        = Constants.FONT_SIZE_TITLE;
        param.borderWidth = 3;
        param.borderColor = new Color(0f, 0f, 0f, 0.85f);
        fontTitle = titleGen.generateFont(param);

        bodyGen.dispose();
        titleGen.dispose();

        // Load all audio assets
        manager.load("sounds/music/music_menu.ogg",      Music.class);
        manager.load("sounds/music/music_gameplay.ogg",  Music.class);
        manager.load("sounds/music/music_game_over.ogg", Music.class);

        manager.load("sounds/sfx/sfx_button_click.ogg",   Sound.class);
        manager.load("sounds/sfx/sfx_button_back.ogg",    Sound.class);
        manager.load("sounds/sfx/sfx_toggle.ogg",         Sound.class);
        manager.load("sounds/sfx/sfx_coin.ogg",           Sound.class);
        manager.load("sounds/sfx/sfx_hit.ogg",            Sound.class);
        manager.load("sounds/sfx/sfx_game_over.ogg",      Sound.class);
        manager.load("sounds/sfx/sfx_level_complete.ogg", Sound.class);
        manager.load("sounds/sfx/sfx_power_up.ogg",       Sound.class);

        manager.finishLoading();

        setScreen(new MainMenuScreen(this));
    }

    /** Play looping music — guards against restarting the same track. */
    public void playMusic(String path) {
        Music requested = manager.get(path, Music.class);
        if (requested == currentMusic && currentMusic.isPlaying()) return;
        if (currentMusic != null) currentMusic.stop();
        currentMusic = requested;
        currentMusic.setLooping(true);
        currentMusic.setVolume(0.7f);
        if (musicEnabled) currentMusic.play();
    }

    /** Play music once — game over jingle, never loops. */
    public void playMusicOnce(String path) {
        if (currentMusic != null) currentMusic.stop();
        currentMusic = manager.get(path, Music.class);
        currentMusic.setLooping(false);
        currentMusic.setVolume(0.7f);
        if (musicEnabled) currentMusic.play();
    }

    @Override
    public void dispose() {
        super.dispose();
        batch.dispose();
        shapeRenderer.dispose();
        if (fontBody  != null) fontBody.dispose();
        if (fontTitle != null) fontTitle.dispose();
        manager.dispose();
    }
}
