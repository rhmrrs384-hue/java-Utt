package uttt.game;

import static org.junit.Assert.fail;

import uttt.utils.Move;
import uttt.utils.Symbol;

public class SimulateImplementation implements SimulatorInterface {

    private BoardInterface[] boards = new BoardInterface[9];
    private Symbol currentPlayer;
    private int indexNextBoard;

    public SimulateImplementation() {
        for (int i = 0; i < 9; i++) {
            // making objects
            this.boards[i] = new BoardImplementation();
        }
        currentPlayer = Symbol.CROSS;
        indexNextBoard = -1; // free to play anywhere at start
    }

    // methods :
    public BoardInterface[] getBoards() {
        return this.boards;
    }

    public void setBoards(BoardInterface[] boards) throws IllegalArgumentException {
        if (boards == null) {
            throw new IllegalArgumentException("null not right value to enter");
        }
        if (boards.length != 9) {
            throw new IllegalArgumentException("must be exactly 9 indexes");
        }
        for (int i = 0; i < 9; i++) {

            if (boards[i] == null) {
                throw new IllegalArgumentException("null not right value to enter");
            }
            this.boards[i] = boards[i];
        }
    }

    public Symbol getCurrentPlayerSymbol() {
        return this.currentPlayer;
    }

    public void setCurrentPlayerSymbol(Symbol symbol) throws IllegalArgumentException {
        if (symbol == null) {
            throw new IllegalArgumentException("null not right value to enter");
        }
        this.currentPlayer = symbol;
    }

    public int getIndexNextBoard() {

        return this.indexNextBoard;
    }

    public void setIndexNextBoard(int index) throws IllegalArgumentException {
        if (index < -1 || index > 8) {
            throw new IllegalArgumentException("index out of bound");
        }
        this.indexNextBoard = index;
    }

    public boolean setMarkAt(Symbol symbol, int boardIndex, int markIndex) throws IllegalArgumentException {
        if (symbol == null) {
            throw new IllegalArgumentException("null not right value to enter");
        }
        if (boardIndex < 0 || boardIndex > 8) {
            throw new IllegalArgumentException("wrong boardindex dont exists");
        }
        if (markIndex < 0 || markIndex > 8) {
            throw new IllegalArgumentException("wrong markindex dont exists");
        }

        if (symbol != this.currentPlayer) {
            return false;
        }
        if (isGameOver()) {
            return false;
        }

        if (!isMovePossible(boardIndex, markIndex)) {
            return false;
        }

        boolean placed = this.boards[boardIndex].setMarkAt(symbol, markIndex);
        if (!placed) {
            return false;
        }

        if (this.boards[markIndex].isClosed() != true) {
            this.indexNextBoard = markIndex;
        } else {
            this.indexNextBoard = -1;
        }

        if (this.currentPlayer == Symbol.CIRCLE) {
            this.setCurrentPlayerSymbol(Symbol.CROSS);
        } else {
            this.setCurrentPlayerSymbol(Symbol.CIRCLE);
        }
        return true;

    }

    public boolean isGameOver() {
        if (getWinner() != Symbol.EMPTY) {
            return true;
        }
        for (int i = 0; i < 9; i++) {
            if (isMovePossible(i)) {
                for (int x = 0; x < 9; x++) {
                    if (this.boards[i].isMovePossible(x)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public boolean isMovePossible(int boardIndex) throws IllegalArgumentException {
        if (boardIndex < 0 || boardIndex > 8) {
            throw new IllegalArgumentException("Board index must be between 0 and 8");
        }
        if (this.boards[boardIndex].isClosed()) {
            return false;
        }

        // if a restriction && the board being accessed not meant to be accessed:
        if (this.indexNextBoard != -1 && boardIndex != this.indexNextBoard) {
            return false;
        }
        return true;
    }

    public boolean isMovePossible(int boardIndex, int markIndex) throws IllegalArgumentException {
        if (boardIndex < 0 || boardIndex > 8) {
            throw new IllegalArgumentException("Board index must be between 0 and 8");
        }
        if (markIndex < 0 || markIndex > 8) {
            throw new IllegalArgumentException("Mark index must be between 0 and 8");
        }
        if (!isMovePossible(boardIndex)) {
            return false;
        }
        return this.boards[boardIndex].isMovePossible(markIndex);
    }

    public Symbol getWinner() {
        Symbol winnerSymbol = Symbol.EMPTY;
        Symbol boardWinnerSymbol = Symbol.EMPTY;
        Symbol[] winArrSymbols = new Symbol[9];

        for (int i = 0; i < 9; i++) {
            boardWinnerSymbol = this.boards[i].getWinner();
            winArrSymbols[i] = boardWinnerSymbol;
        }

        int[][] winnPattern = { { 0, 1, 2 }, { 3, 4, 5 }, { 6, 7, 8 }, // horr
                { 0, 3, 6 }, { 1, 4, 7 }, { 2, 5, 8 }, // vert
                { 0, 4, 8 }, { 2, 4, 6 } }; // diagonal

        // outer loop to acces e.g {0,1,2} full one win cond
        for (int[] i : winnPattern) {
            if (winArrSymbols[i[0]] == Symbol.CIRCLE && winArrSymbols[i[1]] == Symbol.CIRCLE
                    && winArrSymbols[i[2]] == Symbol.CIRCLE) {
                winnerSymbol = Symbol.CIRCLE;
                break;
            }
            if (winArrSymbols[i[0]] == Symbol.CROSS && winArrSymbols[i[1]] == Symbol.CROSS
                    && winArrSymbols[i[2]] == Symbol.CROSS) {
                winnerSymbol = Symbol.CROSS;
                break;
            }
        }

        return winnerSymbol;
    }

    public void run(PlayerInterface playerOne, PlayerInterface playerTwo, UserInterface ui)
            throws IllegalArgumentException {

        if (playerOne == null || playerTwo == null || ui == null) {
            throw new IllegalArgumentException("cant be null");
        }
        ui.updateScreen(this);
        PlayerInterface current;
        while (!isGameOver()) {
            Symbol whosTurnSymbol = this.currentPlayer;
            if (whosTurnSymbol == Symbol.CROSS) {
                current = playerOne;
            } else {
                current = playerTwo;
            }
            Move move = current.getPlayerMove(this, ui);
            if (move != null) {

                int boardIndex = move.getBoardIndex();
                int markIndex = move.getMarkIndex();
                if (isMovePossible(boardIndex, markIndex)) {
                    setMarkAt(whosTurnSymbol, boardIndex, markIndex);
                    ui.updateScreen(this);
                }
            }
        }
        ui.showGameOverScreen(getWinner());
    }
}
