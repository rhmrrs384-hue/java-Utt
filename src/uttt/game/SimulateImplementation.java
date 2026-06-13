package uttt.game;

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

        indexNextBoard = -1; // free to play anywhere at start
    }

    // methods :
    public BoardInterface[] getBoards() {
        return this.boards;
    }

    public void setBoards(BoardInterface[] boards) throws IllegalArgumentException {

        for (int i = 0; i < 9; i++) {
            if (boards[i] == null) {
                throw new IllegalArgumentException("null not right value to enter");
            }
            this.boards[i] = boards[i];
        }
    }

}
