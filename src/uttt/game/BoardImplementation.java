package uttt.game;

import uttt.utils.Symbol;

public class BoardImplementation implements BoardInterface {

    // fields
    // array of type marks with 9 indexes made her
    private MarkInterface[] cells = new MarkInterface[9];

    // constructor
    public BoardImplementation() {

        for (int i = 0; i < 9; i++) {

            // making objects of MarkImplemnt here and assigning to each array index
            this.cells[i] = new MarkImplementation(Symbol.EMPTY, i);

        }
    }

    // methods
    public MarkInterface[] getMarks() {
        return this.cells;
    }

    public void setMarks(MarkInterface[] marks) throws IllegalArgumentException {

        if (marks == null) {
            throw new IllegalArgumentException("null not right value to enter");
        }
        if (marks.length != 9) {
            throw new IllegalArgumentException("array sixw not right");
        }
        for (int i = 0; i < 9; i++) {
            if (marks[i] == null) {
                throw new IllegalArgumentException("null not right value to enter");
            }
            if (marks[i].getSymbol() == null) {
                throw new IllegalArgumentException("null not right value to enter");
            }
            if (marks[i].getPosition() > 8 || marks[i].getPosition() < 0) {
                throw new IllegalArgumentException("wrong position");
            }

            this.cells[i].setSymbol(marks[i].getSymbol());
        }
    }

    public boolean setMarkAt(Symbol symbol, int markIndex) throws IllegalArgumentException {

        if (symbol == null) {
            throw new IllegalArgumentException("null not right value to enter");
        }

        if (markIndex > 8 || markIndex < 0) {
            throw new IllegalArgumentException("value not in range");
        }
        if (isClosed()) {
            return false;
        }
        if (this.cells[markIndex].getSymbol() == Symbol.EMPTY) {
            this.cells[markIndex].setSymbol(symbol);
            return true;
        } else {
            return false;
        }
    }

    public boolean whoWon(Symbol symbol) {
        return ((cells[0].getSymbol() == symbol && cells[1].getSymbol() == symbol && cells[2].getSymbol() == symbol) ||
                (cells[3].getSymbol() == symbol && cells[4].getSymbol() == symbol && cells[5].getSymbol() == symbol) ||
                (cells[6].getSymbol() == symbol && cells[7].getSymbol() == symbol && cells[8].getSymbol() == symbol) ||
                (cells[0].getSymbol() == symbol && cells[3].getSymbol() == symbol && cells[6].getSymbol() == symbol) ||
                (cells[1].getSymbol() == symbol && cells[4].getSymbol() == symbol && cells[7].getSymbol() == symbol) ||
                (cells[2].getSymbol() == symbol && cells[5].getSymbol() == symbol && cells[8].getSymbol() == symbol) ||
                (cells[0].getSymbol() == symbol && cells[4].getSymbol() == symbol && cells[8].getSymbol() == symbol) ||
                (cells[2].getSymbol() == symbol && cells[4].getSymbol() == symbol && cells[6].getSymbol() == symbol));
    }

    public boolean isClosed() {
        boolean movePossible = false;

        for (int i = 0; i < 9; i++) {
            if (cells[i].getSymbol() == Symbol.EMPTY) {
                movePossible = true;
                break;
            }
        }

        if (!movePossible || whoWon(Symbol.CIRCLE) || whoWon(Symbol.CROSS)) {
            return true;
        } else {
            return false;
        }
    }

    public boolean isMovePossible(int markIndex) throws IllegalArgumentException {

        boolean possible = false;
        boolean possibleClosed = false;

        if (markIndex > 8 || markIndex < 0) {
            throw new IllegalArgumentException("index not in range");
        }

        if (cells[markIndex].getSymbol() == Symbol.EMPTY) {
            possible = true;
        }
        if (this.isClosed()) {
            possibleClosed = true;
        }

        return possible && !possibleClosed;

    }

    public Symbol getWinner() {

        Symbol winnerSymbol = Symbol.EMPTY;
        if (whoWon(Symbol.CIRCLE)) {
            winnerSymbol = Symbol.CIRCLE;
        }
        if (whoWon(Symbol.CROSS)) {
            winnerSymbol = Symbol.CROSS;
        }

        return winnerSymbol;
    }

}
