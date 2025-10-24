package com.mycompany.snake_game.state;

/**
 * State interface cho các trạng thái của game (Playing, Paused, GameOver).
 */
public interface GameState {
    
    void onEnter(GameController controller);

    void onUpdate(GameController controller, long now);

    String getStatus();
}
