package com.assignment3.guard;

public class GridUtils {
    public static final int GRID_COLS = 32;
    public static final int GRID_ROWS = 18;
    public static final float WORLD_WIDTH = 16f;
    public static final float WORLD_HEIGHT = 9f;

    public static int worldToGridX(float worldX) {
        return (int)(worldX / WORLD_WIDTH * GRID_COLS);
    }

    public static int worldToGridY(float worldY) {
        return (int)(worldY / WORLD_HEIGHT * GRID_ROWS);
    }

    public static float gridToWorldX(int col) {
        return (float) col / GRID_COLS * WORLD_WIDTH;
    }

    public static float gridToWorldY(int row) {
        return (float) row / GRID_ROWS * WORLD_HEIGHT;
    }
}
