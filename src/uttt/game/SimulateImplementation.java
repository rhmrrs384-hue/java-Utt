package uttt.game;

import static org.junit.Assert.fail;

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
            if (!isMovePossible(i)) {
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
        // is the valid board being played on:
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
        return Symbol.CIRCLE;
    }

    public void run(PlayerInterface playerOne, PlayerInterface playerTwo, UserInterface ui)
            throws IllegalArgumentException {

    }
}
