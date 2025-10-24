
# 🐍 Snake Game - JavaFX

Game rắn săn mồi cổ điển với JavaFX, áp dụng Design Patterns.

## Giới thiệu

Game Snake được xây dựng bằng JavaFX với kiến trúc sử dụng các Design Patterns (Singleton, Observer, State, Command) để code dễ đọc, dễ bảo trì.

## Tính năng

- Gameplay mượt mà 60 FPS
- Đồ họa với hiệu ứng gradient và glow
- Điều khiển: Arrow Keys hoặc WASD
- Pause/Resume và Restart
- Theo dõi điểm số real-time

## Cài đặt

**Yêu cầu:** Java 11+, Maven 3.6+, JavaFX 17+

```powershell
git clone https://github.com/username/snake-game.git
cd snake-game
mvn clean install
mvn javafx:run
```

## Cách chơi

- **Arrow Keys/WASD:** Di chuyển
- **SPACE:** Pause/Resume
- **ENTER:** Restart (khi Game Over)

Ăn thức ăn (chấm đỏ) để tăng điểm. Tránh va chạm tường và thân mình.

## Design Patterns

- **Singleton:** GameManager quản lý state toàn cục
- **Observer:** Tự động cập nhật UI khi game state thay đổi
- **State:** PlayingState, PausedState, GameOverState
- **Command:** Xử lý input linh hoạt
- **Enum với Behavior:** Direction (UP, DOWN, LEFT, RIGHT)

## Cấu trúc

```
src/
├── model/ # Snake, Food, Direction
├── observer/ # GameObserver interface
├── state/ # GameState và các concrete states
├── command/ # Command pattern
├── GameManager.java
├── GameController.java
└── PrimaryController.java
```
