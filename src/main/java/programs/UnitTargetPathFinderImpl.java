package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.EdgeDistance;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    private static final int[][] DIRECTIONS = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1},
            {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int[][] distances = initializeDistances();
        boolean[][] visited = new boolean[WIDTH][HEIGHT];
        Edge[][] predecessors = new Edge[WIDTH][HEIGHT];
        boolean[][] blocked = getBlockedCells(existingUnitList, attackUnit, targetUnit);

        PriorityQueue<EdgeDistance> priorityQueue =
                new PriorityQueue<>(Comparator.comparingInt(EdgeDistance::getDistance));
        addStartingPointToQueue(priorityQueue, attackUnit, distances);

        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        while (!priorityQueue.isEmpty()) {
            EdgeDistance current = priorityQueue.poll();
            int cx = current.getX();
            int cy = current.getY();

            if (!isInside(cx, cy) || visited[cx][cy]) {
                continue;
            }
            visited[cx][cy] = true;

            if (targetReached(cx, cy, targetX, targetY)) {
                break;
            }

            updateNeighbors(current, blocked, distances, predecessors, priorityQueue);
        }

        return buildPath(predecessors, attackUnit, targetUnit, distances);
    }

    private int[][] initializeDistances() {
        int[][] distances = new int[WIDTH][HEIGHT];
        for (int[] row : distances) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }
        return distances;
    }

    private boolean[][] getBlockedCells(List<Unit> existingUnitList,
                                        Unit attackUnit,
                                        Unit targetUnit) {
        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        for (Unit unit : existingUnitList) {
            if (unit.isAlive() && unit != attackUnit && unit != targetUnit) {
                int x = unit.getxCoordinate();
                int y = unit.getyCoordinate();
                if (isInside(x, y)) {
                    blocked[x][y] = true;
                }
            }
        }
        return blocked;
    }

    private void addStartingPointToQueue(PriorityQueue<EdgeDistance> queue,
                                         Unit attackUnit,
                                         int[][] distances) {
        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        if (!isInside(startX, startY)) {
            return;
        }
        distances[startX][startY] = 0;
        queue.offer(new EdgeDistance(startX, startY, 0));
    }


    private boolean targetReached(int cx, int cy, int targetX, int targetY) {
        return cx == targetX && cy == targetY;
    }

    private void updateNeighbors(EdgeDistance current,
                                 boolean[][] blocked,
                                 int[][] distances,
                                 Edge[][] predecessors,
                                 PriorityQueue<EdgeDistance> queue) {
        int cx = current.getX();
        int cy = current.getY();
        int currentDist = current.getDistance();

        for (int[] dir : DIRECTIONS) {
            int nx = cx + dir[0];
            int ny = cy + dir[1];

            if (!isInside(nx, ny)) {
                continue;
            }
            if (blocked[nx][ny]) {
                continue;
            }


            int newDist = currentDist + 1;
            if (newDist < distances[nx][ny]) {
                distances[nx][ny] = newDist;
                predecessors[nx][ny] = new Edge(cx, cy);
                queue.offer(new EdgeDistance(nx, ny, newDist));
            }
        }
    }


    private List<Edge> buildPath(Edge[][] predecessors,
                                 Unit attackUnit,
                                 Unit targetUnit,
                                 int[][] distances) {
        List<Edge> path = new ArrayList<>();

        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();


        if (!isInside(targetX, targetY) ||
                distances[targetX][targetY] == Integer.MAX_VALUE) {
            return path; // пустой список
        }

        int x = targetX;
        int y = targetY;
        while (true) {
            path.add(new Edge(x, y));
            Edge prev = predecessors[x][y];

            int startX = attackUnit.getxCoordinate();
            int startY = attackUnit.getyCoordinate();

            if (prev == null) {

                if (x == startX && y == startY) {
                    break;
                } else {

                    path.clear();
                    return path;
                }
            }

            x = prev.getX();
            y = prev.getY();

            if (x == startX && y == startY) {
                path.add(new Edge(x, y));
                break;
            }
        }

        reverseList(path);
        return path;
    }

    private boolean isInside(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    private void reverseList(List<Edge> list) {
        int i = 0;
        int j = list.size() - 1;
        while (i < j) {
            Edge tmp = list.get(i);
            list.set(i, list.get(j));
            list.set(j, tmp);
            i++;
            j--;
        }
    }
}