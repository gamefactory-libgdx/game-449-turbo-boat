package com.turboboat994849.app;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Shared button-drawing utility — rounded style.
 * Primary: #0288D1  Shadow: black @ 40%  Text: white
 */
public class UiFactory {

    public static final Color COLOR_PRIMARY = new Color(0x0288D1ff);
    public static final Color COLOR_ACCENT  = new Color(0xFFB300ff);
    public static final Color COLOR_BG      = new Color(0x01579Bff);
    public static final Color COLOR_TEXT    = Color.WHITE;

    private static final Color COLOR_SHADOW = new Color(0f, 0f, 0f, 0.4f);

    private static final GlyphLayout layout = new GlyphLayout();

    /**
     * Draws a rounded-rect button with drop shadow then text.
     * Caller must NOT have ShapeRenderer or SpriteBatch active.
     * This method manages all begin/end calls internally.
     */
    public static void drawButton(ShapeRenderer sr, SpriteBatch batch, BitmapFont font,
                                  String label, float x, float y, float w, float h) {
        float r = h * 0.35f;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        sr.begin(ShapeRenderer.ShapeType.Filled);
        // Shadow offset (+3, -3)
        drawRoundedRect(sr, COLOR_SHADOW, x + 3f, y - 3f, w, h, r);
        // Button fill
        drawRoundedRect(sr, COLOR_PRIMARY, x, y, w, h, r);
        sr.end();

        // Text centred
        batch.begin();
        layout.setText(font, label);
        font.setColor(COLOR_TEXT);
        font.draw(batch, label,
                x + (w - layout.width) / 2f,
                y + (h + layout.height) / 2f);
        batch.end();
    }

    /** Draws a filled rounded rectangle using ShapeRenderer (must be begun in Filled mode). */
    public static void drawRoundedRect(ShapeRenderer sr, Color color,
                                       float x, float y, float w, float h, float r) {
        sr.setColor(color);
        sr.rect(x + r, y,     w - 2 * r, h);          // centre body
        sr.rect(x,     y + r, r,         h - 2 * r);  // left strip
        sr.rect(x + w - r, y + r, r,    h - 2 * r);  // right strip
        sr.circle(x + r,     y + r,     r, 20);
        sr.circle(x + w - r, y + r,     r, 20);
        sr.circle(x + r,     y + h - r, r, 20);
        sr.circle(x + w - r, y + h - r, r, 20);
    }
}
