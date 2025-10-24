package com.mycompany.snake_game.state;

/**
 * Concrete State đại diện cho trạng thái "Game Over".
 */
class GameOverState implements GameState {

    @Override
    public void onEnter(GameController controller) {
    }

    @Override
    public void onUpdate(GameController controller, long now) {
    }

    @Override
    public String getStatus() {
        return "Game Over";
    }
}
