public class TicTacToe {
    public static void main(String[] args) {
    Game game = new Game();
}
}
enum CellState {
    EMPTY,
    X,
    O
}
enum GameState {
    IN_PROGRESS,
    DRAW,
    X_WINS,
    O_WINS
}
class Player {
    private int id;
    private CellState symbol;
    Player(int id, CellState symbol) {
        this.id = id;
        this.symbol = symbol;
    }
    public int getId() {
        return id;
    }
    public CellState getSymbol() {
        return symbol;
    }
}

class Board {
    private CellState[][] grid;
    private final int size;
    public Board(int size) {
        this.size = size;
        grid = new CellState[size][size];
        intializeBoard();
    }

    public int getSize() {
        return size;
    }

    private void intializeBoard() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                grid[i][j] = CellState.EMPTY;
            }
        }
    }

    public boolean makeMove(int row, int col, CellState value) {
        if(row < 0 || row >= size || col < 0 || col >= size || grid[row][col] != CellState.EMPTY) {
            return false;
        }
        grid[row][col] = value;
        return true;
    }

    public CellState getCell(int row, int col) {
        return grid[row][col];
    }

    public boolean isFull() {
        for(int i = 0; i < size; i++) {
            for(int j = 0; j < size; j++) {
                if(grid[i][j] == CellState.EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean checkWin(CellState symbol) {
        for(int i = 0; i < size; i++) {
            boolean rowWin = true;
            for(int j = 0; j < size; j++) {
                if(grid[i][j] != symbol) {
                    rowWin = false;
                    break;
                }
            }
            if(rowWin) return true;
        }
        for(int j = 0; j < size; j++) {
            boolean colWin = true;
            for(int i = 0; i < size; i++) {
                if(grid[i][j] != symbol) {
                    colWin = false;
                    break;
                }
            }
            if(colWin) return true;
        }

        boolean diag1Win = true;
        for (int i = 0; i < size; i++) {
            if (grid[i][i] != symbol) {
                diag1Win = false;
                break;
            }
        }
        if (diag1Win) return true;

        boolean diag2Win = true;
        for (int i = 0; i < size; i++) {
            if (grid[i][size - 1 - i] != symbol) {
                diag2Win = false;
                break;
            }
        }
        return diag2Win;

    }
}
class Game {
    private Board board;
    private Player player0;  // X
    private Player player1;  // O
    private Player currentPlayer;
    private GameState gameState;

    public Game() {
        this.board = new Board(3);
        this.player0 = new Player(0, CellState.X);
        this.player1 = new Player(1, CellState.O);
        this.currentPlayer = player0;
        this.gameState = GameState.IN_PROGRESS;
    }

    public GameState getGameState() {
        return gameState;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    private void switchPlayer() {
        currentPlayer = (currentPlayer == player0) ? player1 : player0;
    }

    public GameState makeMove(int row, int col) {
        if (gameState != GameState.IN_PROGRESS) {
            return gameState;
        }

        boolean moved = board.makeMove(row, col, currentPlayer.getSymbol());

        if (!moved) {
            return gameState; 
        }

        if (board.checkWin(currentPlayer.getSymbol())) {
            gameState = (currentPlayer.getSymbol() == CellState.X) ?
                    GameState.X_WINS : GameState.O_WINS;
            return gameState;
        }

        if (board.isFull()) {
            gameState = GameState.DRAW;
            return gameState;
        }

        switchPlayer();
        return GameState.IN_PROGRESS;
    }
}


