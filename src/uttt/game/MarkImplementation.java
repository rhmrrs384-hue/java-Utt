package uttt.game;

import uttt.utils.Symbol;

public class MarkImplementation implements MarkInterface {

    // fields:
    private Symbol symbol;
    private int position;

    // constructor
    public MarkImplementation(Symbol sym, int pos) {
        this.setSymbol(sym);
        this.position = pos;
    }

    // methods:

    public Symbol getSymbol() {
        return this.symbol;
    }

    public int getPosition() {
        return this.position;
    }

    public void setSymbol(Symbol symbol) throws IllegalArgumentException {

        if (symbol == null) {
            throw new IllegalArgumentException("null not right value to enter");
        }
        this.symbol = symbol;
    }

}
