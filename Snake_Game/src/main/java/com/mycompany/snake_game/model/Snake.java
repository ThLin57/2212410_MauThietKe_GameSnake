package com.mycompany.snake_game.model;

import javafx.geometry.Point2D;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.Iterator;

/**
 * Class đại diện cho con rắn trong game.
 */
public class Snake {

    private final Deque<Point2D> body = new ArrayDeque<>();
    private Direction currentDirection;
    private Direction pendingDirection;

    public Snake(Point2D start, int initialLength, Direction initialDirection) {
        this.currentDirection = initialDirection;
        buildInitialBody(start, initialLength, initialDirection);
    }

    private void buildInitialBody(Point2D start, int length, Direction direction) {
        double dx = 0, dy = 0;
        
        switch (direction) {
            case RIGHT: dx = -1; break;
            case LEFT:  dx = 1;  break;
            case DOWN:  dy = -1; break;
            case UP:    dy = 1;  break;
        }
        
        for (int i = 0; i < length; i++) {
            body.addLast(start.add(dx * i, dy * i));
        }
    }

    public void setPendingDirection(Direction newDirection) {
        if (newDirection == null || newDirection == currentDirection || 
            newDirection.isOpposite(currentDirection)) {
            return;
        }
        this.pendingDirection = newDirection;
    }

    /**
     * Xem trước vị trí tiếp theo (không thực sự di chuyển).
     */
    public Point2D previewNextPosition() {
        Direction directionToMove = pendingDirection != null ? pendingDirection : currentDirection;
        return directionToMove.move(body.peekFirst());
    }

    public void commitMoveTo(Point2D nextPosition, boolean grow) {
        if (pendingDirection != null) {
            currentDirection = pendingDirection;
            pendingDirection = null;
        }
        
        body.addFirst(nextPosition);
        
        if (!grow) {
            body.removeLast();
        }
    }

    public boolean willCollideWithSelf(Point2D nextPosition, boolean grow) {
        if (grow) {
            return body.contains(nextPosition);
        }
        
        Iterator<Point2D> iterator = body.iterator();
        while (iterator.hasNext()) {
            Point2D segment = iterator.next();
            if (!iterator.hasNext()) break;
            if (segment.equals(nextPosition)) return true;
        }
        return false;
    }

    public boolean contains(Point2D point) {
        return body.contains(point);
    }

    public Point2D getHead() {
        return body.peekFirst();
    }

    public Direction getCurrentDirection() {
        return currentDirection;
    }

    public Iterable<Point2D> getSegments() {
        return Collections.unmodifiableCollection(body);
    }
}
