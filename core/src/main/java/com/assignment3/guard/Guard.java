package com.assignment3.guard;

import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import java.util.List;

public class Guard extends GameObject {

    public enum GuardState { PATROLLING, CHASING, RETURNING }

    private static final float PLAYER_SPEED = 2f;
    private static final float GUARD_SPEED = PLAYER_SPEED - 0.5f;
    private static final float CHASE_SPEED = PLAYER_SPEED - 0.5f;
    private static final float CATCH_DISTANCE = 0.4f;

    // FOV
    private static final float FOV_DEGREES = 120f;
    private static final float FOV_RANGE = 3f;

    // Patrol
    private static final float PATROL_MIN_ANGLE = -135f;
    private static final float PATROL_MAX_ANGLE = 135f;
    private static final float PATROL_ROTATE_SPEED = 30f;

    // Lost player timer
    private static final float LOST_PLAYER_DELAY = 4f;
    private float lostPlayerTimer = 0f;

    private float angle = 0f;
    private float patrolDirection = 1f;

    private GuardState state = GuardState.PATROLLING;

    private final float startX, startY;

    private List<Integer> returnPath;
    private int pathIndex = 0;
    private int gridCols;

    private Music chaseMusic;
    private byte[][] worldGrid;

    public Guard(float x, float y, Texture texture, Music chaseMusic) {
        super(x, y, texture.getWidth() / 32f, texture.getHeight() / 32f, texture);
        this.startX = x;
        this.startY = y;
        this.chaseMusic = chaseMusic;
    }

    @Override
    public void update(float deltaTime) {}

    public void update(float deltaTime, Player player, byte[][] grid) {
        this.worldGrid = grid; // store for ray cast
        switch (state) {
            case PATROLLING:
                patrol(deltaTime);
                if (canSeePlayer(player,worldGrid)) {
                    lostPlayerTimer = 0f;
                    state = GuardState.CHASING;
                    chaseMusic.play();
                }
                break;

            case CHASING:
                chasePlayer(deltaTime, player,worldGrid);
                if (!canSeePlayer(player,worldGrid)) {
                    lostPlayerTimer += deltaTime;
                    if (lostPlayerTimer >= LOST_PLAYER_DELAY) {
                        buildReturnPath(grid);
                        state = GuardState.RETURNING;
                        lostPlayerTimer = 0f;
                        chaseMusic.stop();
                    }
                } else {
                    lostPlayerTimer = 0f;
                }
                break;

            case RETURNING:
                followPath(deltaTime);
                if (canSeePlayer(player,worldGrid)) {
                    state = GuardState.CHASING;
                    lostPlayerTimer = 0f;
                    chaseMusic.play();
                }
                break;
        }
    }

    private void patrol(float deltaTime) {
        angle += PATROL_ROTATE_SPEED * patrolDirection * deltaTime;
        if (angle >= PATROL_MAX_ANGLE) {
            angle = PATROL_MAX_ANGLE;
            patrolDirection = -1f;
        } else if (angle <= PATROL_MIN_ANGLE) {
            angle = PATROL_MIN_ANGLE;
            patrolDirection = 1f;
        }
    }

    private void chasePlayer(float deltaTime, Player player, byte[][] grid) {
        Vector2 direction = new Vector2(
            player.rect.x - rect.x,
            player.rect.y - rect.y
        );
        angle = direction.angleDeg();
        direction.nor();

        float nextX = rect.x + direction.x * CHASE_SPEED * deltaTime;
        float nextY = rect.y + direction.y * CHASE_SPEED * deltaTime;

        // Simple collision check: check if the center of the guard would be in a wall
        int gX = GridUtils.worldToGridX(nextX + rect.width / 2);
        int gY = GridUtils.worldToGridY(nextY + rect.height / 2);

        if (gY >= 0 && gY < grid.length && gX >= 0 && gX < grid[0].length) {
            if (grid[gY][gX] != -1) {
                rect.x = nextX;
                rect.y = nextY;
            }
        }
    }

    private void buildReturnPath(byte[][] grid) {
        int startCol = GridUtils.worldToGridX(rect.x);
        int startRow = GridUtils.worldToGridY(rect.y);
        int endCol = GridUtils.worldToGridX(startX);
        int endRow = GridUtils.worldToGridY(startY);

        gridCols = GridUtils.GRID_COLS;

        Dijkstra dijkstra = new Dijkstra(grid, startRow, startCol, endRow, endCol);
        dijkstra.solve();

        returnPath = dijkstra.getPath();
        pathIndex = 0;
    }

    private void followPath(float deltaTime) {
        if (returnPath == null || returnPath.isEmpty() || pathIndex >= returnPath.size()) {
            rect.setPosition(startX, startY);
            angle = 0f;
            state = GuardState.PATROLLING;
            return;
        }

        int key = returnPath.get(pathIndex);
        int targetRow = key / gridCols;
        int targetCol = key % gridCols;

        float targetX = GridUtils.gridToWorldX(targetCol);
        float targetY = GridUtils.gridToWorldY(targetRow);

        Vector2 direction = new Vector2(targetX - rect.x, targetY - rect.y);
        angle = direction.angleDeg();

        if (direction.len() < 0.05f) {
            pathIndex++;
        } else {
            direction.nor();
            rect.x += direction.x * GUARD_SPEED * deltaTime;
            rect.y += direction.y * GUARD_SPEED * deltaTime;
        }
    }

    private boolean isLineOfSightClear(Player player, byte[][] grid) {
        Vector2 start = new Vector2();
        Vector2 end = new Vector2();
        getCenter(start);
        player.getCenter(end);

        float distance = start.dst(end);
        int steps = (int) (distance * 10); // Check every 0.1 world units

        Vector2 checkPoint = new Vector2();
        for (int i = 1; i <= steps; i++) {
            float t = (float) i / steps;
            checkPoint.set(start).lerp(end, t);

            int gridX = GridUtils.worldToGridX(checkPoint.x);
            int gridY = GridUtils.worldToGridY(checkPoint.y);

            if (gridY >= 0 && gridY < grid.length && gridX >= 0 && gridX < grid[0].length) {
                if (grid[gridY][gridX] == -1) {
                    return false; // Found an obstacle
                }
            }
        }
        return true;
    }

    public boolean canSeePlayer(Player player, byte[][] grid) {
        Vector2 guardCenter = new Vector2();
        Vector2 playerCenter = new Vector2();
        getCenter(guardCenter);
        player.getCenter(playerCenter);

        Vector2 toPlayer = new Vector2(playerCenter).sub(guardCenter);
        float dist = toPlayer.len();

        // 1. Check if player is too far away
        if (dist > FOV_RANGE) return false;

        // 2. Check if player is within the FOV angle
        float angleToPlayer = toPlayer.angleDeg();
        float angleDiff = Math.abs(angle - angleToPlayer) % 360f;
        if (angleDiff > 180f) angleDiff = 360f - angleDiff;

        if (angleDiff > FOV_DEGREES / 2f) return false;

        // 3. Raycast: Check if a wall blocks the view
        return isLineOfSightClear(player, grid);
    }

    public boolean hasCaughtPlayer(Player player) {
        Vector2 guardCenter = new Vector2();
        Vector2 playerCenter = new Vector2();
        getCenter(guardCenter);
        player.getCenter(playerCenter);
        return guardCenter.dst(playerCenter) < CATCH_DISTANCE;
    }

    public void drawFOV(ShapeRenderer shapeRenderer) {
        Vector2 center = new Vector2();
        getCenter(center);

        switch (state) {
            case PATROLLING:
                shapeRenderer.setColor(1, 1, 0, 0.3f);
                break;
            case CHASING:
                shapeRenderer.setColor(1, 0, 0, 0.4f);
                break;
            case RETURNING:
                shapeRenderer.setColor(0, 1, 0, 0.3f);
                break;
        }

        int segments = 20;
        float halfFOV = FOV_DEGREES / 2f;
        float angleStep = FOV_DEGREES / segments;

        for (int i = 0; i < segments; i++) {
            float a1 = angle - halfFOV + i * angleStep;
            float a2 = angle - halfFOV + (i + 1) * angleStep;

            float x1 = center.x + MathUtils.cosDeg(a1) * FOV_RANGE;
            float y1 = center.y + MathUtils.sinDeg(a1) * FOV_RANGE;
            float x2 = center.x + MathUtils.cosDeg(a2) * FOV_RANGE;
            float y2 = center.y + MathUtils.sinDeg(a2) * FOV_RANGE;

            shapeRenderer.triangle(center.x, center.y, x1, y1, x2, y2);
        }
    }

    public GuardState getState() { return state; }
    public float getAngle() { return angle; }
}
