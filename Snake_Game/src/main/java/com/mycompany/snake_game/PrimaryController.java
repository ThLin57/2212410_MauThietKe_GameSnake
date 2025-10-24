package com.mycompany.snake_game;

import com.mycompany.snake_game.command.ChangeDirectionCommand;
import com.mycompany.snake_game.command.Command;
import com.mycompany.snake_game.command.TogglePauseCommand;
import com.mycompany.snake_game.input.InputHandler;
import com.mycompany.snake_game.model.Direction;
import com.mycompany.snake_game.observer.GameObserver;
import com.mycompany.snake_game.state.GameController;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;

import java.net.URL;
import java.util.EnumMap;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * Controller chính cho giao diện game Snake.
 * 
 * <p>Class này chịu trách nhiệm:</p>
 * <ul>
 *   <li>Khởi tạo và quản lý GameController</li>
 *   <li>Xử lý sự kiện từ UI (buttons, keyboard)</li>
 *   <li>Implement GameObserver để cập nhật UI khi game state thay đổi</li>
 *   <li>Cấu hình input commands (Command Pattern)</li>
 * </ul>
 * 
 * <p><b>Design Patterns áp dụng:</b></p>
 * <ul>
 *   <li><b>Observer Pattern:</b> Implement GameObserver để nhận thông báo</li>
 *   <li><b>Command Pattern:</b> Dùng InputHandler và Commands cho keyboard input</li>
 *   <li><b>MVC Pattern:</b> Controller kết nối Model (GameManager) và View (FXML)</li>
 * </ul>
 * 
 * @author Snake Game Team
 * @version 1.0
 */
public class PrimaryController implements Initializable, GameObserver {

    // ==================== FXML Components ====================

    @FXML
    private BorderPane rootPane;

    @FXML
    private Canvas gameCanvas;

    @FXML
    private Button startButton;

    @FXML
    private Button pauseButton;

    @FXML
    private Button restartButton;

    @FXML
    private Button exitButton;

    @FXML
    private Label scoreLabel;

    @FXML
    private Label statusLabel;

    // ==================== Instance Fields ====================

    /** Controller quản lý game logic và rendering */
    private GameController gameController;
    
    /** Handler xử lý keyboard input (Command Pattern) */
    private final InputHandler inputHandler = new InputHandler();

    // ==================== Initialization ====================

    /**
     * Khởi tạo controller khi FXML được load.
     * 
     * <p>Các bước khởi tạo:</p>
     * <ol>
     *   <li>Tạo GameController với canvas</li>
     *   <li>Cấu hình input commands (keyboard bindings)</li>
     *   <li>Setup focus handling cho canvas</li>
     *   <li>Đăng ký làm observer của GameManager</li>
     *   <li>Attach key event handler cho canvas</li>
     *   <li>Chuẩn bị game mới và update UI</li>
     * </ol>
     * 
     * @param location không sử dụng
     * @param resources không sử dụng
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // 1. Khởi tạo GameController
        gameController = new GameController(gameCanvas);
        
        // 2. Cấu hình input commands (Command Pattern)
        configureInputCommands();
        
        // 3. Setup focus handling
        setupFocusHandling();

        // 4. Đăng ký làm observer (Observer Pattern)
        GameManager.getInstance().registerObserver(this);

        // 5. Attach keyboard event handler
        gameCanvas.setFocusTraversable(true);
        gameCanvas.addEventHandler(KeyEvent.KEY_PRESSED, this::handleKeyPressed);
        gameCanvas.setOnMouseClicked(event -> gameCanvas.requestFocus());

        // 6. Chuẩn bị game mới
        gameController.prepareNewGame();
        updateControlsForReadyState();
    }

    /**
     * Cấu hình input commands - map phím với actions.
     * 
     * <p><b>Command Pattern:</b> Tạo command map để map KeyCode với Command objects.
     * Điều này cho phép dễ dàng thay đổi key bindings mà không sửa game logic.</p>
     * 
     * <p><b>Key bindings:</b></p>
     * <ul>
     *   <li>UP / W → Di chuyển lên</li>
     *   <li>DOWN / S → Di chuyển xuống</li>
     *   <li>LEFT / A → Di chuyển trái</li>
     *   <li>RIGHT / D → Di chuyển phải</li>
     *   <li>SPACE → Pause/Resume</li>
     *   <li>ENTER → Restart (khi game over)</li>
     * </ul>
     */
    private void configureInputCommands() {
        Map<KeyCode, Command> commandMap = new EnumMap<>(KeyCode.class);
        
        // Commands di chuyển (tái sử dụng command cho WASD và Arrow keys)
        Command moveUpCmd = new ChangeDirectionCommand(() -> gameController.queueDirection(Direction.UP));
        commandMap.put(KeyCode.UP, moveUpCmd);
        commandMap.put(KeyCode.W, moveUpCmd);
        
        Command moveDownCmd = new ChangeDirectionCommand(() -> gameController.queueDirection(Direction.DOWN));
        commandMap.put(KeyCode.DOWN, moveDownCmd);
        commandMap.put(KeyCode.S, moveDownCmd);
        
        Command moveLeftCmd = new ChangeDirectionCommand(() -> gameController.queueDirection(Direction.LEFT));
        commandMap.put(KeyCode.LEFT, moveLeftCmd);
        commandMap.put(KeyCode.A, moveLeftCmd);
        
        Command moveRightCmd = new ChangeDirectionCommand(() -> gameController.queueDirection(Direction.RIGHT));
        commandMap.put(KeyCode.RIGHT, moveRightCmd);
        commandMap.put(KeyCode.D, moveRightCmd);
        
        // Command pause/resume
        commandMap.put(KeyCode.SPACE, new TogglePauseCommand(gameController));
        
        // Command restart (lambda expression)
        commandMap.put(KeyCode.ENTER, () -> {
            if (gameController.isGameOver()) {
                gameController.restartGame();
            }
        });
        
        inputHandler.setCommandMap(commandMap);
    }

    /**
     * Thiết lập focus handling cho canvas.
     * 
     * <p>Đảm bảo canvas luôn có focus khi scene được load
     * để nhận keyboard input.</p>
     */
    private void setupFocusHandling() {
        rootPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(gameCanvas::requestFocus);
            }
        });
    }

    /**
     * Xử lý sự kiện nhấn phím.
     * 
     * <p>Delegate cho InputHandler để execute command tương ứng.</p>
     * 
     * @param event KeyEvent từ JavaFX
     */
    private void handleKeyPressed(KeyEvent event) {
        inputHandler.handle(event.getCode());
        event.consume();
    }

    // ==================== Button Event Handlers ====================

    /**
     * Xử lý khi nhấn nút Start.
     * 
     * <p>Bắt đầu game mới nếu đang không chơi.</p>
     */
    @FXML
    private void handleStart() {
        if (!gameController.isPlaying()) {
            gameController.startGame();
            gameCanvas.requestFocus();
        }
    }

    /**
     * Xử lý khi nhấn nút Pause/Resume.
     * 
     * <p>Toggle giữa Playing và Paused states.</p>
     */
    @FXML
    private void handlePause() {
        gameController.togglePause();
        gameCanvas.requestFocus();
    }

    /**
     * Xử lý khi nhấn nút Restart.
     * 
     * <p>Reset game về trạng thái ban đầu và bắt đầu lại.</p>
     */
    @FXML
    private void handleRestart() {
        gameController.restartGame();
        gameCanvas.requestFocus();
    }

    /**
     * Xử lý khi nhấn nút Exit.
     * 
     * <p>Đóng ứng dụng.</p>
     */
    @FXML
    private void handleExit() {
        Platform.exit();
    }

    // ==================== GameObserver Implementation ====================

    /**
     * Được gọi khi điểm số thay đổi (Observer Pattern).
     * 
     * <p>Cập nhật score label trên UI. Phải chạy trên JavaFX Application Thread.</p>
     * 
     * @param score điểm số mới
     */
    @Override
    public void onScoreChanged(int score) {
        Platform.runLater(() -> scoreLabel.setText(String.valueOf(score)));
    }

    /**
     * Được gọi khi trạng thái game thay đổi (Observer Pattern).
     * 
     * <p>Cập nhật status label và enable/disable buttons phù hợp.</p>
     * 
     * @param status trạng thái mới ("Playing", "Paused", "Game Over", "Ready")
     */
    @Override
    public void onStatusChanged(String status) {
        Platform.runLater(() -> {
            statusLabel.setText(status);
            updateControls(status);
        });
    }

    // ==================== UI Update Helpers ====================

    /**
     * Cập nhật trạng thái của các buttons dựa trên game status.
     * 
     * <p>Logic enable/disable buttons:</p>
     * <ul>
     *   <li><b>Playing:</b> Disable Start, Enable Pause, Enable Restart</li>
     *   <li><b>Paused:</b> Disable Start, Enable Resume, Enable Restart</li>
     *   <li><b>Game Over:</b> Enable Start, Disable Pause, Enable Restart</li>
     *   <li><b>Ready:</b> Enable Start, Disable Pause, Disable Restart</li>
     * </ul>
     * 
     * @param status trạng thái hiện tại
     */
    private void updateControls(String status) {
        switch (status) {
            case "Playing":
                startButton.setDisable(true);
                pauseButton.setDisable(false);
                pauseButton.setText("⏸ Pause");
                restartButton.setDisable(false);
                break;
                
            case "Paused":
                startButton.setDisable(true);
                pauseButton.setDisable(false);
                pauseButton.setText("▶ Resume");
                restartButton.setDisable(false);
                break;
                
            case "Game Over":
                startButton.setDisable(false);
                pauseButton.setDisable(true);
                pauseButton.setText("⏸ Pause");
                restartButton.setDisable(false);
                break;
                
            case "Ready":
            default:
                updateControlsForReadyState();
                break;
        }
    }

    /**
     * Cập nhật buttons cho trạng thái Ready (ban đầu).
     * 
     * <p>Enable Start, Disable Pause và Restart.</p>
     */
    private void updateControlsForReadyState() {
        startButton.setDisable(false);
        pauseButton.setDisable(true);
        pauseButton.setText("⏸ Pause");
        restartButton.setDisable(true);
    }
}
