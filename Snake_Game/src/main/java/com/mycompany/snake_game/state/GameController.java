package com.mycompany.snake_game.state;

import com.mycompany.snake_game.GameManager;
import com.mycompany.snake_game.model.Food;
import com.mycompany.snake_game.model.Snake;
import com.mycompany.snake_game.model.Direction;
import javafx.animation.AnimationTimer;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/**
 * Controller chính quản lý game loop, rendering và state transitions.
 */
public class GameController {

    private static final int SCORE_PER_FOOD = 10;
    private static final long UPDATE_INTERVAL_NANOS = 160_000_000L;

    private final GameManager manager = GameManager.getInstance();
    private final Canvas canvas;
    private final GraphicsContext graphics;

    private final GameState playingState = new PlayingState();
    private final GameState pausedState = new PausedState();
    private final GameState gameOverState = new GameOverState();
    private GameState currentState;

    private final AnimationTimer timer = new AnimationTimer() {
        @Override
        public void handle(long now) {
            if (currentState != null) {
                currentState.onUpdate(GameController.this, now);
            }
        }
    };

    private long lastUpdate;

    public GameController(Canvas canvas) {
        this.canvas = canvas;
        this.graphics = canvas.getGraphicsContext2D();
        resizeCanvas();
    }

    private void resizeCanvas() {
        double width = manager.getGridWidth() * manager.getCellSize();
        double height = manager.getGridHeight() * manager.getCellSize();
        canvas.setWidth(width);
        canvas.setHeight(height);
    }

    public void prepareNewGame() {
        manager.resetGame();
        manager.notifyStatusChange("Ready");
        drawFrame();
    }

    public void startGame() {
        if (isPlaying()) {
            return;
        }
        prepareNewGame();
        setState(playingState);
    }

    public void restartGame() {
        prepareNewGame();
        setState(playingState);
    }

    public void togglePause() {
        if (isPlaying()) {
            setState(pausedState);
        } else if (isPaused()) {
            setState(playingState);
        }
    }

    public void pauseGame() {
        if (isPlaying()) {
            setState(pausedState);
        }
    }

    public void resumeGame() {
        if (isPaused()) {
            setState(playingState);
        }
    }

    public boolean isPlaying() {
        return currentState == playingState;
    }

    public boolean isPaused() {
        return currentState == pausedState;
    }

    public boolean isGameOver() {
        return currentState == gameOverState;
    }

    public void queueDirection(Direction direction) {
        Snake snake = manager.getSnake();
        if (snake != null) {
            snake.setPendingDirection(direction);
        }
    }

    void performGameTick(long now) {
        if (lastUpdate == 0L) {
            lastUpdate = now;
            return;
        }
        
        if ((now - lastUpdate) < UPDATE_INTERVAL_NANOS) {
            return;
        }
        lastUpdate = now;

        Snake snake = manager.getSnake();
        Food food = manager.getFood();
        if (snake == null || food == null) {
            return;
        }

        Point2D nextPosition = snake.previewNextPosition();

        if (isCollisionWithBounds(nextPosition)) {
            setState(gameOverState);
            return;
        }

        boolean willGrow = nextPosition.equals(food.getPosition());
        
        if (snake.willCollideWithSelf(nextPosition, willGrow)) {
            setState(gameOverState);
            return;
        }

        snake.commitMoveTo(nextPosition, willGrow);
        
        if (willGrow) {
            manager.increaseScore(SCORE_PER_FOOD);
            manager.spawnFood();
        }

        drawFrame();
    }

    private boolean isCollisionWithBounds(Point2D position) {
        return position.getX() < 0
                || position.getY() < 0
                || position.getX() >= manager.getGridWidth()
                || position.getY() >= manager.getGridHeight();
    }

    void setState(GameState newState) {
        if (newState == currentState) {
            return;
        }
        
        if (currentState instanceof PlayingState) {
            stopTimer();
        }
        
        currentState = newState;
        
        if (newState instanceof PlayingState) {
            startTimer();
        }
        
        manager.notifyStatusChange(newState.getStatus());
        newState.onEnter(this);
        drawFrame();
    }

    private void startTimer() {
        lastUpdate = 0L;
        timer.start();
    }

    private void stopTimer() {
        timer.stop();
        lastUpdate = 0L;
    }

    void drawFrame() {
        clearCanvas();
        drawGrid();
        drawSnake();
        drawFood();
        drawOverlays();
    }

    private void clearCanvas() {
        graphics.setFill(Color.web("#0a2e0a"));
        graphics.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
    }

    private void drawGrid() {
        int cellSize = manager.getCellSize();
        graphics.setStroke(Color.color(0.1, 0.3, 0.1, 0.3));
        graphics.setLineWidth(1);
        
        for (int x = 0; x <= manager.getGridWidth(); x++) {
            double xPos = x * cellSize;
            graphics.strokeLine(xPos, 0, xPos, canvas.getHeight());
        }
        
        for (int y = 0; y <= manager.getGridHeight(); y++) {
            double yPos = y * cellSize;
            graphics.strokeLine(0, yPos, canvas.getWidth(), yPos);
        }
    }

    private void drawSnake() {
        Snake snake = manager.getSnake();
        if (snake == null) {
            return;
        }
        int cellSize = manager.getCellSize();
        
        int totalSegments = 0;
        for (Point2D segment : snake.getSegments()) {
            totalSegments++;
        }
        
        int segmentIndex = 0;
        for (Point2D segment : snake.getSegments()) {
            double x = segment.getX() * cellSize;
            double y = segment.getY() * cellSize;
            
            if (segmentIndex == 0) {
                drawShadow(x, y, cellSize);
                
                graphics.setFill(Color.web("#80ff80"));
                graphics.fillRoundRect(x + 2, y + 2, cellSize - 4, cellSize - 4, 8, 8);
                
                graphics.setFill(Color.color(1, 1, 1, 0.3));
                graphics.fillRoundRect(x + 3, y + 3, cellSize - 10, cellSize - 10, 6, 6);
                
                graphics.setFill(Color.BLACK);
                graphics.fillOval(x + 6, y + 6, 3, 3);
                graphics.fillOval(x + cellSize - 9, y + 6, 3, 3);
            } else {
                double ratio = (double) segmentIndex / totalSegments;
                Color bodyColor = Color.web("#4ddb4d").interpolate(Color.web("#2a7a2a"), ratio);
                
                drawShadow(x, y, cellSize);
                graphics.setFill(bodyColor);
                graphics.fillRoundRect(x + 2, y + 2, cellSize - 4, cellSize - 4, 7, 7);
                
                graphics.setFill(Color.color(1, 1, 1, 0.1));
                graphics.fillRoundRect(x + 3, y + 3, cellSize - 8, cellSize - 8, 6, 6);
            }
            segmentIndex++;
        }
    }

    private void drawShadow(double x, double y, int cellSize) {
        graphics.setFill(Color.color(0, 0, 0, 0.3));
        graphics.fillRoundRect(x + 3, y + 3, cellSize - 3, cellSize - 3, 8, 8);
    }

    private void drawFood() {
        Food food = manager.getFood();
        if (food == null) {
            return;
        }
        int cellSize = manager.getCellSize();
        double x = food.getPosition().getX() * cellSize;
        double y = food.getPosition().getY() * cellSize;
        
        graphics.setFill(Color.color(0, 0, 0, 0.3));
        graphics.fillOval(x + 4, y + 4, cellSize - 5, cellSize - 5);
        
        graphics.setFill(Color.color(1, 0.4, 0.4, 0.5));
        graphics.fillOval(x + 1, y + 1, cellSize - 2, cellSize - 2);
        
        graphics.setFill(Color.web("#ff4444"));
        graphics.fillOval(x + 3, y + 3, cellSize - 6, cellSize - 6);
        
        graphics.setFill(Color.color(1, 1, 1, 0.6));
        graphics.fillOval(x + 5, y + 5, cellSize - 14, cellSize - 14);
    }

    private void drawOverlays() {
        if (currentState == gameOverState) {
            drawOverlay("Game Over", "Press Restart or Enter");
        } else if (currentState == pausedState) {
            drawOverlay("Paused", "Press Pause or Space to resume");
        }
    }

    private void drawOverlay(String title, String subtitle) {
        graphics.setFill(Color.color(0, 0, 0, 0.5));
        graphics.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        graphics.setFill(Color.WHITE);
        graphics.setFont(Font.font("Consolas", FontWeight.BOLD, 36));
        drawCenteredText(title, -20);

        graphics.setFont(Font.font("Consolas", 18));
        drawCenteredText(subtitle, 20);
    }

    private void drawCenteredText(String text, double offsetY) {
        Text measuringText = new Text(text);
        measuringText.setFont(graphics.getFont());
        double textWidth = measuringText.getLayoutBounds().getWidth();
        double textHeight = measuringText.getLayoutBounds().getHeight();
        
        double x = (canvas.getWidth() - textWidth) / 2;
        double y = (canvas.getHeight() / 2) + offsetY + textHeight / 4;
        
        graphics.fillText(text, x, y);
    }

    AnimationTimer getTimer() {
        return timer;
    }
}
