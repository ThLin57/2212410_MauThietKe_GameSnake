package com.mycompany.snake_game.command;

import java.util.Objects;

/**
 * Command thay đổi hướng di chuyển.
 */
public class ChangeDirectionCommand implements Command {

    private final Runnable action;

    public ChangeDirectionCommand(Runnable action) {
        this.action = Objects.requireNonNull(action, "action cannot be null");
    }

    @Override
    public void execute() {
        action.run();
    }
}
