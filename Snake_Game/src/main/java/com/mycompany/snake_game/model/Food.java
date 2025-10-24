package com.mycompany.snake_game.model;

import javafx.geometry.Point2D;
import java.util.Objects;

/**
 * Class đại diện cho thức ăn trong game.
 */
public class Food {

    private Point2D position;

    public Food(Point2D initialPosition) {
        this.position = Objects.requireNonNull(initialPosition, "Food position cannot be null");
    }

    public Point2D getPosition() {
        return position;
    }

    public void setPosition(Point2D position) {
        this.position = Objects.requireNonNull(position, "Food position cannot be null");
    }
}
