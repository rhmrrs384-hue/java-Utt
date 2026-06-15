
package uttt.tests;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import uttt.UTTTFactory;
import uttt.game.BoardInterface;
import uttt.game.MarkInterface;
import uttt.utils.Symbol;

public class BoardTest {

    BoardInterface board;

    @Before
    public void set() throws Exception {
        // empty new board
        board = UTTTFactory.createBoard();
    }

    // board must not be closed if new game is being played
    @Test
    public void newboardnotclosed() {
        assertFalse(board.isClosed());
    }

    // if no winners only then new game can be played
    @Test
    public void hasnowinners() {
        assertEquals(Symbol.EMPTY, board.getWinner());
    }

    // are there 9 total marks :
    @Test
    public void isninemarks() {
        MarkInterface[] marks = board.getMarks(); // array of name marks created with type MarkInterface
        assertNotNull(marks); // checking if aaray not returned as null
        assertEquals(9, marks.length);
    }

    // new boards must start as Empty:
    @Test
    public void allempty() {
        MarkInterface[] marks = board.getMarks(); // array of name marks created with type MarkInterface
        for (MarkInterface mark : marks) {
            assertEquals(Symbol.EMPTY, mark.getSymbol());
        }
    }

    // valid value inside a mark should return true :

    @Test
    public void returnTrue() {
        assertTrue(board.setMarkAt(Symbol.CROSS, 4));
    }

    // actually stores the value in valid place
    @Test
    public void updatesSymbolCorrectly() {
        board.setMarkAt(Symbol.CROSS, 4);
        assertEquals(Symbol.CROSS, board.getMarks()[4].getSymbol());
    }

    // should not be able to add to an allready occupied spot
    @Test
    public void returfalseatoccupiedindex() {
        board.setMarkAt(Symbol.CROSS, 0);
        assertFalse(board.setMarkAt(Symbol.CIRCLE, 0));
    }

    // prev symbol must stay in its place if not added:

    @Test
    public void indexnotoverwrites() {
        board.setMarkAt(Symbol.CROSS, 0);
        board.setMarkAt(Symbol.CIRCLE, 0);
        assertEquals(Symbol.CROSS, board.getMarks()[0].getSymbol());
    }

    // exceptions:

    // out of bounds 9
    @Test(expected = IllegalArgumentException.class)
    public void exceptionIfoutofBound() {
        board.setMarkAt(Symbol.CROSS, 9);
    }

    // out of bound -1
    @Test(expected = IllegalArgumentException.class)
    public void exceptionIfoutofbound2() {
        board.setMarkAt(Symbol.CROSS, -1);
    }

    // passing null symbol :
    @Test(expected = IllegalArgumentException.class)
    public void nullException() {
        board.setMarkAt(null, 2);
    }

    // still more moves possible
    @Test
    public void moremovespossible() {
        assertTrue(board.isMovePossible(3));
    }

    // no more moves possible :
    @Test
    public void nomoremovespossible() {
        board.setMarkAt(Symbol.CROSS, 3);
        assertFalse(board.isMovePossible(3));
    }

    // exception if out of bound
    @Test(expected = IllegalArgumentException.class)
    public void exceptionifoutofbound3() {
        board.isMovePossible(11);
    }

    // no negeative moves allowed
    @Test(expected = IllegalArgumentException.class)
    public void negativeindexexception() {
        board.isMovePossible(-2);
    }

    // smaller arrays wil throw exception:
    @Test(expected = IllegalArgumentException.class)
    public void smallarrayexception() {
        MarkInterface[] invalarray = new MarkInterface[5];
        board.setMarks(invalarray);
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullarrayexception() {
        board.setMarks(null);
    }

    // horizontal line win
    @Test
    public void horizontalWin() {
        board.setMarkAt(Symbol.CIRCLE, 0);
        board.setMarkAt(Symbol.CIRCLE, 1);
        board.setMarkAt(Symbol.CIRCLE, 2);
        assertTrue(board.isClosed());
    }

    @Test
    public void horizonatalCorrectWinner() {
        board.setMarkAt(Symbol.CIRCLE, 0);
        board.setMarkAt(Symbol.CIRCLE, 1);
        board.setMarkAt(Symbol.CIRCLE, 2);
        assertEquals(Symbol.CIRCLE, board.getWinner());
    }

    // vertical line win
    @Test
    public void verticalWIn() {
        board.setMarkAt(Symbol.CIRCLE, 0);
        board.setMarkAt(Symbol.CIRCLE, 3);
        board.setMarkAt(Symbol.CIRCLE, 6);
        assertTrue(board.isClosed());
    }

    @Test
    public void verticalCorrectWinner() {
        board.setMarkAt(Symbol.CIRCLE, 0);
        board.setMarkAt(Symbol.CIRCLE, 3);
        board.setMarkAt(Symbol.CIRCLE, 6);
        assertEquals(Symbol.CIRCLE, board.getWinner());
    }

    // diagonal line win
    @Test
    public void diagonalWIn() {
        board.setMarkAt(Symbol.CROSS, 0);
        board.setMarkAt(Symbol.CROSS, 4);
        board.setMarkAt(Symbol.CROSS, 8);
        assertTrue(board.isClosed());
    }

    @Test
    public void diagionalCorrectWinner() {
        board.setMarkAt(Symbol.CROSS, 0);
        board.setMarkAt(Symbol.CROSS, 4);
        board.setMarkAt(Symbol.CROSS, 8);
        assertEquals(Symbol.CROSS, board.getWinner());
    }

    @Test
    public void antidiagonal() {
        board.setMarkAt(Symbol.CROSS, 2);
        board.setMarkAt(Symbol.CROSS, 4);
        board.setMarkAt(Symbol.CROSS, 6);
        assertTrue(board.isClosed());
    }

    @Test
    public void antidiagonalcorrectwinner() {
        board.setMarkAt(Symbol.CROSS, 2);
        board.setMarkAt(Symbol.CROSS, 4);
        board.setMarkAt(Symbol.CROSS, 6);
        assertEquals(Symbol.CROSS, board.getWinner());
    }

    @Test
    public void secnddrawwin() {
        board.setMarkAt(Symbol.CROSS, 3);
        board.setMarkAt(Symbol.CROSS, 4);
        board.setMarkAt(Symbol.CROSS, 5);
        assertTrue(board.isClosed());
        assertEquals(Symbol.CROSS, board.getWinner());
    }

    @Test
    public void thrddrawwin() {
        board.setMarkAt(Symbol.CROSS, 6);
        board.setMarkAt(Symbol.CROSS, 7);
        board.setMarkAt(Symbol.CROSS, 8);
        assertTrue(board.isClosed());
        assertEquals(Symbol.CROSS, board.getWinner());
    }

    @Test
    public void seccolwin() {
        board.setMarkAt(Symbol.CIRCLE, 1);
        board.setMarkAt(Symbol.CIRCLE, 4);
        board.setMarkAt(Symbol.CIRCLE, 7);
        assertTrue(board.isClosed());
        assertEquals(Symbol.CIRCLE, board.getWinner());
    }

    @Test
    public void thrdcolwin() {
        board.setMarkAt(Symbol.CIRCLE, 2);
        board.setMarkAt(Symbol.CIRCLE, 5);
        board.setMarkAt(Symbol.CIRCLE, 8);
        assertTrue(board.isClosed());
        assertEquals(Symbol.CIRCLE, board.getWinner());
    }

    @Test
    public void nomovescanbedone() {
        board.setMarkAt(Symbol.CROSS, 0);
        board.setMarkAt(Symbol.CROSS, 1);
        board.setMarkAt(Symbol.CROSS, 2);
        assertFalse(board.isMovePossible(5));
    }

    @Test
    public void correctlyupdates() {
        MarkInterface[] validMarks = new MarkInterface[9];
        for (int i = 0; i < 9; i++) {
            // Fill with a mix of symbols to ensure it copies properly
            Symbol sym = (i % 2 == 0) ? Symbol.CROSS : Symbol.CIRCLE;
            validMarks[i] = UTTTFactory.createMark(sym, i);
        }

        board.setMarks(validMarks);

        MarkInterface[] boardMarks = board.getMarks();
        assertNotNull(boardMarks);
        assertEquals(9, boardMarks.length);
        for (int i = 0; i < 9; i++) {
            Symbol expectedSymbol = (i % 2 == 0) ? Symbol.CROSS : Symbol.CIRCLE;
            assertEquals(expectedSymbol, boardMarks[i].getSymbol());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void exceptionforlargearray() {
        MarkInterface[] iarray = new MarkInterface[10];
        for (int i = 0; i < 10; i++) {
            iarray[i] = UTTTFactory.createMark(Symbol.CROSS, i < 9 ? i : 8);
        }
        board.setMarks(iarray);
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullarrayelmentexception() {
        MarkInterface[] array = new MarkInterface[9];
        for (int i = 0; i < 9; i++) {
            array[i] = UTTTFactory.createMark(Symbol.CROSS, i);
        }
        array[4] = null; // Put a null element inside a valid length array
        board.setMarks(array);
    }

    @Test
    public void boarddrws() {
        board.setMarkAt(Symbol.CROSS, 0);
        board.setMarkAt(Symbol.CIRCLE, 1);
        board.setMarkAt(Symbol.CROSS, 2);
        board.setMarkAt(Symbol.CIRCLE, 3);
        board.setMarkAt(Symbol.CROSS, 4);
        board.setMarkAt(Symbol.CIRCLE, 5);
        board.setMarkAt(Symbol.CIRCLE, 6);
        board.setMarkAt(Symbol.CROSS, 7);
        board.setMarkAt(Symbol.CIRCLE, 8);

        assertTrue(board.isClosed());
        assertEquals(Symbol.EMPTY, board.getWinner());
    }

}
