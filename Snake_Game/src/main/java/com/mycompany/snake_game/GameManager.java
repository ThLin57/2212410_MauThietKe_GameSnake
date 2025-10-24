package com.mycompany.snake_game;

import com.mycompany.snake_game.model.Direction;
import com.mycompany.snake_game.model.Food;
import com.mycompany.snake_game.model.Snake;
import com.mycompany.snake_game.observer.GameObserver;
import javafx.geometry.Point2D;

import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Singleton quản lý trạng thái toàn cục của game.
 */
public final class GameManager {
    
    private int score;
    private Snake snake;
    private Food food;
    private static final GameManager INSTANCE = new GameManager();

    private static final int CELL_SIZE = 20;
    private static final int GRID_WIDTH = 25;
    private static final int GRID_HEIGHT = 20;
    private static final int START_X = GRID_WIDTH / 2;
    private static final int START_Y = GRID_HEIGHT / 2;
    private static final int INITIAL_SNAKE_LENGTH = 3;
    private static final Direction INITIAL_DIRECTION = Direction.RIGHT;

    private final Random random = new Random();
    private final List<GameObserver> observers = new CopyOnWriteArrayList<>();


    private GameManager() {}

    public static GameManager getInstance() {
        return INSTANCE;
    }

    public synchronized void resetGame() {
        score = 0;
        snake = new Snake(new Point2D(START_X, START_Y),
                INITIAL_SNAKE_LENGTH, INITIAL_DIRECTION);
        spawnFood();
        notifyScoreChange();
    }

    public synchronized void increaseScore(int delta) {
        score += delta;
        notifyScoreChange();
    }

    public synchronized int getScore() {
        return score;
    }

    public synchronized Snake getSnake() {
        return snake;
    }

    public synchronized Food getFood() {
        return food;
    }

    public synchronized void spawnFood() {
        if (snake == null) return;
        
        Point2D newPosition;
        do {
            newPosition = new Point2D(random.nextInt(GRID_WIDTH),
                    random.nextInt(GRID_HEIGHT));
        } while (snake.contains(newPosition));

        if (food == null) {
            food = new Food(newPosition);
        } else {
            food.setPosition(newPosition);
        }
    }

    public int getCellSize() {
        return CELL_SIZE;
    }

    public int getGridWidth() {
        return GRID_WIDTH;
    }

    public int getGridHeight() {
        return GRID_HEIGHT;
    }

    public void registerObserver(GameObserver observer) {
        if (observer != null) {
            observers.add(observer);
            observer.onScoreChanged(score);
            observer.onStatusChanged("Ready");
        }
    }

    public void unregisterObserver(GameObserver observer) {
        observers.remove(observer);
    }

    public void notifyStatusChange(String status) {
        for (GameObserver observer : observers) {
            observer.onStatusChanged(status);
        }
    }

    private void notifyScoreChange() {
        for (GameObserver observer : observers) {
            observer.onScoreChanged(score);
        }
    }
}
