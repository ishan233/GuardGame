package com.assignment3.guard;

import java.util.*;

public class Dijkstra {
    public enum Status { RUNNING, FOUND, NOTFOUND }

    public Status status = Status.RUNNING;

    private final int rows;
    private final int cols;
    private final int startKey;
    private final int endKey;
    private final byte[][] grid;

    private final int[] dist;
    private final int[] prev;
    private final boolean[] settled;

    private final PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));

    private static final int[] dRow = {-1, 1, 0, 0};
    private static final int[] dCol = {0, 0, -1, 1};

    public Dijkstra(byte[][] grid, int startRow, int startCol, int endRow, int endCol) {
        this.grid = grid;
        this.rows = grid.length;
        this.cols = grid[0].length;
        this.startKey = startRow * cols + startCol;
        this.endKey = endRow * cols + endCol;

        dist = new int[rows * cols];
        prev = new int[rows * cols];
        settled = new boolean[rows * cols];

        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(prev, -1);

        dist[startKey] = 0;
        pq.offer(new int[]{0, startKey});
    }

    public void step() {
        if (status != Status.RUNNING) return;
        if (pq.isEmpty()) { status = Status.NOTFOUND; return; }

        int[] top = pq.poll();
        int v = top[1];

        if (settled[v]) return;
        settled[v] = true;

        if (v == endKey) { status = Status.FOUND; return; }

        int vRow = v / cols;
        int vCol = v % cols;

        for (int i = 0; i < 4; i++) {
            int nRow = vRow + dRow[i];
            int nCol = vCol + dCol[i];

            if (!inBound(nRow, nCol)) continue;
            if (grid[nRow][nCol] == -1) continue; // blocked

            int nKey = nRow * cols + nCol;
            int newDist = dist[v] + grid[nRow][nCol];

            if (newDist < dist[nKey]) {
                dist[nKey] = newDist;
                prev[nKey] = v;
                pq.offer(new int[]{newDist, nKey});
            }
        }
    }

    public void solve() {
        while (status == Status.RUNNING) {
            step();
        }
    }

    public List<Integer> getPath() {
        List<Integer> path = new ArrayList<>();
        if (status != Status.FOUND) return path;

        for (int current = endKey; current != -1; current = prev[current]) {
            path.add(current);
        }

        Collections.reverse(path);
        return path;
    }

    public boolean inBound(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }

    // Convert flat key back to world position
    public int keyToRow(int key) { return key / cols; }
    public int keyToCol(int key) { return key % cols; }
}
