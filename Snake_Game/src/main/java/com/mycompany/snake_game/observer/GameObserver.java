package com.mycompany.snake_game.observer;

/**
 * Observer interface cho game events.
 */
public interface GameObserver {
    
    void onScoreChanged(int score);
    
    void onStatusChanged(String status);
}
