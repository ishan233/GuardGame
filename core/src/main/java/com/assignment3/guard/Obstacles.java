package com.assignment3.guard;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.Viewport;


public class Obstacles extends GameObject{

    private static final  float SCALE=1/32f;
    private static final float COLLISION_SCALE = 0.5f;

    private final float textureWidth;
    private final float textureHeight;

    public Obstacles(float x, float y, Texture texture) {
        super(x, y,texture.getWidth()*SCALE, texture.getHeight()*SCALE, texture);
        // Store original texture size
        textureWidth = texture.getWidth() * SCALE;
        textureHeight = texture.getHeight() * SCALE;

        // Shrink only the collision rect
        float newWidth = textureWidth * COLLISION_SCALE;
        float newHeight = textureHeight * COLLISION_SCALE;
        float offsetX = (textureWidth - newWidth) / 2f;
        float offsetY = (textureHeight - newHeight) / 2f;

        rect.set(x + offsetX, y + offsetY, newWidth, newHeight);
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (texture == null) return;
        // Draw at full texture size, not rect size
        float drawX = rect.x - (textureWidth - rect.width) / 2f;
        float drawY = rect.y - (textureHeight - rect.height) / 2f;
        batch.draw(texture, drawX, drawY, textureWidth, textureHeight);
    }



    @Override
    void update(float dt) {

    }
}
