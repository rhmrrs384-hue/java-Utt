package uttt.tests;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import uttt.UTTTFactory;
import uttt.game.MarkInterface;
import uttt.utils.Symbol;

public class MarkTest {
    MarkInterface mark;

    @Before
    public void set() throws Exception {
        // creates new mark before every test
        mark = UTTTFactory.createMark(Symbol.CROSS, 5);
    }

    // all tests for get symbol() = >

    @Test
    public void crossreturn() {
        // should return cross or else bug
        assertEquals(Symbol.CROSS, mark.getSymbol());
    }

    @Test
    public void circlereturn() {
        // checks if the circle output symbol or not
        MarkInterface circlemark = UTTTFactory.createMark(Symbol.CIRCLE, 0);
        assertEquals(Symbol.CIRCLE, circlemark.getSymbol());
    }

    @Test
    public void returnempty() {
        MarkInterface markEmpty = UTTTFactory.createMark(Symbol.EMPTY, 0);
        assertEquals(Symbol.EMPTY, markEmpty.getSymbol());

    }

    // all tests for get positions:

    @Test
    public void inboundposition() {
        // creating a position within valid boundary safe zone and checking
        assertEquals(5, mark.getPosition());
    }

    // creating a position on valid boundary safe zone and checking

    @Test
    public void boundarypositionmin() {
        // 0
        MarkInterface boundaryposmin = UTTTFactory.createMark(Symbol.CROSS, 0);
        assertEquals(0, boundaryposmin.getPosition());
    }

    @Test
    public void boundarypositionmax() {
        // 8
        MarkInterface boundaryposmax = UTTTFactory.createMark(Symbol.CROSS, 8);
        assertEquals(8, boundaryposmax.getPosition());
    }

    // setSymbols tests:

    @Test
    public void crosstocircle() {

        mark.setSymbol(Symbol.CIRCLE);
        assertEquals(Symbol.CIRCLE, mark.getSymbol());
    }

    @Test
    public void crosstoempty() {

        mark.setSymbol(Symbol.EMPTY);
        assertEquals(Symbol.EMPTY, mark.getSymbol());
    }

    @Test
    public void circletocross() {

        MarkInterface markcircle = UTTTFactory.createMark(Symbol.CIRCLE, 0);

        markcircle.setSymbol(Symbol.CROSS);
        assertEquals(Symbol.CROSS, markcircle.getSymbol());
    }

    @Test(expected = IllegalArgumentException.class)
    public void throwsnull() {

        mark.setSymbol(null);

    }

}
