package com.mycompany.snake_game.input;

import com.mycompany.snake_game.command.Command;
import javafx.scene.input.KeyCode;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * InputHandler xử lý input từ bàn phím và thực thi Commands.
 */
public class InputHandler {

    private Map<KeyCode, Command> commandMap = new EnumMap<>(KeyCode.class);

    public void setCommandMap(Map<KeyCode, Command> commands) {
        if (commands == null) {
            this.commandMap = Collections.emptyMap();
        } else {
            this.commandMap = new EnumMap<>(commands);
        }
    }

    public void handle(KeyCode keyCode) {
        Command command = commandMap.get(keyCode);
        if (command != null) {
            command.execute();
        }
    }
}
