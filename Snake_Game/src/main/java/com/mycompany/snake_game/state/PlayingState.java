package com.mycompany.snake_game.state;

/**
 * Concrete State đại diện cho trạng thái "Đang chơi".
 */
class PlayingState implements GameState {

    @Override
    public void onEnter(GameController controller) {
    }

    @Override
    public void onUpdate(GameController controller, long now) {
        controller.performGameTick(now);
    }

    @Override
    public String getStatus() {
        return "Playing";
    }
}
