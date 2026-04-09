package com.assignment3.guard;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;

public class Player extends GameObject{

    private static final  float SCALE=1/32f;
    private static float SPEED = 2f;

    private final Viewport gameViewport;
    private final Vector2 moveDirection =new Vector2();
    private final Vector2 previousPosition = new Vector2();

    public Player(float x, float y, Viewport gameViewport, Texture texture){
        super(x,y,texture.getWidth()*SCALE, texture.getHeight()*SCALE,texture);
        this.gameViewport=gameViewport;
    }


    @Override
    void update(float deltaTime){
        previousPosition.set(rect.x, rect.y);
        move(deltaTime);
    }
    public void undoMove() {
        rect.setPosition(previousPosition.x, previousPosition.y);
    }

    private void move(float deltaTime){
        if(moveDirection.isZero())
            return;

        float newX=rect.getX()+moveDirection.x*SPEED*deltaTime;
        float newY=rect.getY()+moveDirection.y*SPEED*deltaTime;

        newX= MathUtils.clamp(newX,0,gameViewport.getWorldWidth()-rect.getWidth());
        newY= MathUtils.clamp(newY,0,gameViewport.getWorldHeight()-rect.getHeight());

        rect.setPosition(newX,newY);
    }

    public void changeDirection(Vector2 direction){
        moveDirection.set(direction);
    }
}
