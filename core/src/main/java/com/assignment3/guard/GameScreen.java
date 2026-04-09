package com.assignment3.guard;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GameScreen extends ScreenAdapter {
    private static final float WORLD_WIDTH = 16f;
    private static final float WORLD_HEIGHT = 9f;


    private byte[][] worldGrid;

    private final SpriteBatch batch;
    private final OrthographicCamera camera = new OrthographicCamera();;
    private final Viewport gameViewport=new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
    private final GuardGame game;
    private final BitmapFont font;
    private final GlyphLayout layout = new GlyphLayout();


    //assets
    private final Texture bgdTexture;
    private final Texture playerTexture;
    private final Texture treeTexture ;
    private final Texture houseTexture;
    private final List<Obstacles> obstacles = new ArrayList<>();
    private final Texture guardTexture;

    private final Vector2 inputMovement = new Vector2();


    private final Guard guard;
    private boolean gameOver = false;
    private boolean shouldRestart = false;

    private final Player player;



    public GameScreen(GuardGame game) {
        this.game = game;
        this.batch = game.getBatch();
        this.font = game.getFont();

        // load textures
        bgdTexture = new Texture(Gdx.files.internal("bgd.png"));
        playerTexture = new Texture(Gdx.files.internal("player.png"));
        treeTexture = new Texture(Gdx.files.internal("oak_tree.png"));
        houseTexture = new Texture(Gdx.files.internal("house.png"));
        guardTexture = new Texture(Gdx.files.internal("guard.png"));

        // initialize game objects after textures are loaded
        player = new Player(WORLD_WIDTH / 2, WORLD_HEIGHT / 2, gameViewport, playerTexture);
        guard = new Guard(1f, 1f, guardTexture, game.getChaseMusic());

        spawnObstacles();
        worldGrid = buildGrid();
    }


    @Override
    public void resize(int width, int height) {
        gameViewport.update(width, height, true);
    }

    private void processInput(){
        if (gameOver && Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            shouldRestart = true;
            return;
        }
        inputMovement.setZero();
        if (Gdx.input.isKeyPressed(Input.Keys.W)||Gdx.input.isKeyPressed(Input.Keys.UP)) {
            inputMovement.y += 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.S)||Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            inputMovement.y -= 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.A)||Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            inputMovement.x -= 1;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D)||Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            inputMovement.x += 1;
        }
        inputMovement.nor();
        player.changeDirection(inputMovement);
    }

    private void updateLogic(float deltaTime) {
        if (gameOver) return;
        player.update(deltaTime);
        guard.update(deltaTime, player, worldGrid);
        checkCollision();
        if (guard.hasCaughtPlayer(player)) {
            gameOver = true;
        }
    }

        @Override
    public void render(float deltaTime) {
        processInput();
        updateLogic(deltaTime);
        draw();
            if (shouldRestart) {
                game.setScreen(new GameScreen(game));
                dispose();
            }
    }

    private void checkCollision() {
        for (Obstacles obstacle : obstacles) {
            if (player.overlaps(obstacle)) {
                player.undoMove(); //  stop player
            }

        }
    }

    private void draw() {
        ScreenUtils.clear(Color.BLACK);

        gameViewport.apply();



        batch.setProjectionMatrix(camera.combined);
        batch.begin();


        drawBackground();
        for (Obstacles obstacle : obstacles) {
                obstacle.draw(batch);
        }
        guard.draw(batch);


        player.draw(batch);
        batch.end();

        // Draw FOV cone behind sprites
        game.getShapeRenderer().setProjectionMatrix(camera.combined);
        game.getShapeRenderer().begin(ShapeRenderer.ShapeType.Filled);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        guard.drawFOV(game.getShapeRenderer());
        game.getShapeRenderer().end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        if(gameOver){
            game.setScreen(new GameOverScreen(game));
            game.getChaseMusic().pause();
        }
    }

    private void drawBackground() {
        float u2 = gameViewport.getWorldWidth() / WORLD_WIDTH;
        float v2 = gameViewport.getWorldHeight() / WORLD_HEIGHT;

        batch.draw(bgdTexture,
            0, 0,
            gameViewport.getWorldWidth(),
            gameViewport.getWorldHeight(),
            0, 0,
            u2, v2
        );
    }


    private void spawnObstacles() {

        // Houses
        obstacles.add(new Obstacles(5f, 0f, houseTexture));
        obstacles.add(new Obstacles(9f, 6f, houseTexture));
        obstacles.add(new Obstacles(13f, 4f, houseTexture));
        obstacles.add(new Obstacles(3f, 5f, houseTexture));

        // Trees
        obstacles.add(new Obstacles(3f, 1f, treeTexture));
        obstacles.add(new Obstacles(6f, 7f, treeTexture));
        obstacles.add(new Obstacles(1f, 6f, treeTexture));
        obstacles.add(new Obstacles(10f, 0f, treeTexture));
        obstacles.add(new Obstacles(12f, 7f, treeTexture));
        obstacles.add(new Obstacles(14f, 1f, treeTexture));
        obstacles.add(new Obstacles(7f, 4f, treeTexture));
        obstacles.add(new Obstacles(11f, 4f, treeTexture));

    }

    private byte[][] buildGrid() {
        byte[][] grid = new byte[GridUtils.GRID_ROWS][GridUtils.GRID_COLS];
        for (byte[] row : grid) Arrays.fill(row, (byte) 1);

        for (Obstacles obstacle : obstacles) {
            int col = GridUtils.worldToGridX(obstacle.rect.x);
            int row = GridUtils.worldToGridY(obstacle.rect.y);
            int colEnd = GridUtils.worldToGridX(obstacle.rect.x + obstacle.rect.width);
            int rowEnd = GridUtils.worldToGridY(obstacle.rect.y + obstacle.rect.height);

            for (int r = row; r <= rowEnd; r++) {
                for (int c = col; c <= colEnd; c++) {
                    if (r >= 0 && r < GridUtils.GRID_ROWS && c >= 0 && c < GridUtils.GRID_COLS) {
                        grid[r][c] = -1;
                    }
                }
            }
        }
        return grid;
    }


    @Override
    public void dispose(){
        bgdTexture.dispose();
        playerTexture.dispose();
        treeTexture.dispose();
        houseTexture.dispose();
        guardTexture.dispose();
    }
}
