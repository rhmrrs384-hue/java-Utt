package uttt.game;

import uttt.utils.Move;
import uttt.utils.Symbol;

public class HumanPlayerImplementation implements PlayerInterface {

    // cant change thi ssymbol for each player stays the same thus final:
    private final Symbol symbol;

    public HumanPlayerImplementation(Symbol symbol) {
        if (symbol == null) {
            throw new IllegalArgumentException("Symbol cant be null");
        }
        this.symbol = symbol;
    }

    public Symbol getSymbol() {
        return this.symbol;
    }

    public Move getPlayerMove(SimulatorInterface game, UserInterface ui) throws IllegalArgumentException {
        if (game == null) {
            throw new IllegalArgumentException("Game cant be null");
        }
        if (ui == null) {
            throw new IllegalArgumentException("Ui cant be null");
        }
        return ui.getUserMove();
    }

}
