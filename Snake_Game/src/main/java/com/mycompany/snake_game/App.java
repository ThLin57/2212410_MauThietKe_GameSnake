package com.mycompany.snake_game;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Main Application class cho Snake Game.
 * Khởi tạo JavaFX application và thiết lập giao diện chính.
 * 
 * <p>Class này chịu trách nhiệm:</p>
 * <ul>
 *   <li>Load FXML layout và CSS styles</li>
 *   <li>Cấu hình Stage (window) chính</li>
 *   <li>Khởi động ứng dụng</li>
 * </ul>
 * 
 * @author Snake Game Team
 * @version 1.0
 */
public class App extends Application {

    /** Scene hiện tại của ứng dụng */
    private static Scene scene;

    /**
     * Khởi tạo và hiển thị giao diện chính của game.
     * 
     * @param stage Stage chính của JavaFX application
     * @throws IOException nếu không tải được file FXML
     */
    @Override
    public void start(Stage stage) throws IOException {
        Parent root = loadFXML("primary");
        scene = new Scene(root);
        scene.getStylesheets().add(App.class.getResource("styles.css").toExternalForm());
        
        stage.setTitle("Snake Game - Design Patterns Demo");
        stage.setResizable(false);  // Cố định kích thước để đảm bảo game grid không bị méo
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Chuyển đổi scene root sang FXML mới.
     * 
     * @param fxml tên file FXML (không cần extension)
     * @throws IOException nếu không tải được file FXML
     */
    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    /**
     * Load FXML file và trả về Parent node.
     * 
     * @param fxml tên file FXML (không cần extension .fxml)
     * @return Parent node từ FXML
     * @throws IOException nếu không tìm thấy hoặc không đọc được file
     */
    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    /**
     * Entry point của ứng dụng.
     * 
     * @param args command line arguments
     */
    public static void main(String[] args) {
        launch();
    }

}