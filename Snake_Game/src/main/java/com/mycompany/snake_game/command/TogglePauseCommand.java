package com.mycompany.snake_game.command;

import com.mycompany.snake_game.state.GameController;

import java.util.Objects;

/**
 * Command toggle pause/resume game.
 */
public class TogglePauseCommand implements Command {

    private final GameController controller;

    public TogglePauseCommand(GameController controller) {
        this.controller = Objects.requireNonNull(controller, "controller cannot be null");
    }

    @Override
    public void execute() {
        controller.togglePause();
    }
}
