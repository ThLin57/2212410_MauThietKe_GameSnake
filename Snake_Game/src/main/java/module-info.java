module com.mycompany.snake_game {
    requires javafx.controls;
    requires javafx.fxml;
    requires transitive javafx.graphics;

    opens com.mycompany.snake_game to javafx.fxml;
    exports com.mycompany.snake_game;
    exports com.mycompany.snake_game.command;
    exports com.mycompany.snake_game.input;
    exports com.mycompany.snake_game.model;
    exports com.mycompany.snake_game.observer;
    exports com.mycompany.snake_game.state;
}
