package com.mycompany.snake_game.model;

import javafx.geometry.Point2D;

/**
 * Enum cho 4 hướng di chuyển của rắn.
 * Mỗi hướng chứa delta (dx, dy) để tính toán vị trí mới.
 */
public enum Direction {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /**
     * Tính toán vị trí mới sau khi di chuyển.
     */
    public Point2D move(Point2D current) {
        return current.add(dx, dy);
    }

    /**
     * Kiểm tra hai hướng có ngược nhau không (UP↔DOWN, LEFT↔RIGHT).
     */
    public boolean isOpposite(Direction other) {
        if (other == null) return false;
        
        return (this == UP && other == DOWN)
            || (this == DOWN && other == UP)
            || (this == LEFT && other == RIGHT)
            || (this == RIGHT && other == LEFT);
    }
}
