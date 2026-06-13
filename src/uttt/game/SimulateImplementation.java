package uttt.game;

import uttt.utils.Symbol;

public class SimulateImplementation implements SimulatorInterface {

    private BoardInterface[] boards = new BoardInterface[9];

    public SimulateImplementation() {
        for (int i = 0; i < 9; i++) {
            // making objects
            this.boards[i] = new BoardImplementation();
        }
    }

    // methods :
    public BoardInterface[] getBoards() {
        return this.boards;
    }

    public void setBoards(BoardInterface[] boards) throws IllegalArgumentException {

    }

}
