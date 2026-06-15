package uttt.tests;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import uttt.UTTTFactory;
import uttt.game.BoardInterface;
import uttt.game.SimulatorInterface;
import uttt.utils.Symbol;

public class SimulatorTest {

    SimulatorInterface simulator;

    @Before
    public void set() {
        simulator = UTTTFactory.createSimulator();
    }

    @Test
    public void gamenotended() {
        assertFalse(simulator.isGameOver());
    }

    @Test
    public void winnernotyet() {
        assertEquals(Symbol.EMPTY, simulator.getWinner());
    }

    @Test
    public void negativeoutofboundboard() {
        assertEquals(-1, simulator.getIndexNextBoard());
    }

    @Test
    public void initialsymbolcorrect() {
        assertEquals(Symbol.CROSS, simulator.getCurrentPlayerSymbol());
    }

    @Test
    public void changingplayertocircle() {
        simulator.setCurrentPlayerSymbol(Symbol.CIRCLE);
        assertEquals(Symbol.CIRCLE, simulator.getCurrentPlayerSymbol());
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullthrowerException() {
        simulator.setCurrentPlayerSymbol(null);
    }

    @Test
    public void nextboardi() {
        simulator.setMarkAt(Symbol.CROSS, 4, 2);
        assertEquals(2, simulator.getIndexNextBoard());
    }

    @Test
    public void freetoplayanywhere() {
        simulator.setIndexNextBoard(-1);
        assertTrue(simulator.isMovePossible(5));
    }

    @Test
    public void notallowedtomoveacctorules() {
        simulator.setIndexNextBoard(2);
        assertFalse(simulator.isMovePossible(5));
    }

    @Test
    public void movingpossible() {
        simulator.setIndexNextBoard(3);
        assertTrue(simulator.isMovePossible(3, 0));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ninthboardindexnotexist() {
        simulator.setMarkAt(Symbol.CROSS, 9, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativeboardindexnotexist() {
        simulator.setMarkAt(Symbol.CROSS, -1, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ninthindexmarknotexist() {
        simulator.setMarkAt(Symbol.CROSS, 0, 9);
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativemarkindexnotexist() {
        simulator.setMarkAt(Symbol.CROSS, 0, -1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void outofboundboardcanthave() {
        simulator.setIndexNextBoard(10);
    }

    @Test(expected = IllegalArgumentException.class)
    public void belownegativeonenotexist() {
        simulator.setIndexNextBoard(-2);
    }

    @Test(expected = IllegalArgumentException.class)
    public void exactlynineboards() {
        BoardInterface[] invalidBoards = new BoardInterface[3];
        simulator.setBoards(invalidBoards);
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullsymexception() {
        simulator.setMarkAt(null, 0, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullboardsexception() {
        simulator.setBoards(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void movepossibleexception() {
        simulator.isMovePossible(-1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void movepossiblenineborads() {
        simulator.isMovePossible(9);
    }

    @Test(expected = IllegalArgumentException.class)
    public void movepossiblenegative() {
        simulator.isMovePossible(0, -1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void moveposs() {
        simulator.isMovePossible(0, 9);
    }

    @Test
    public void playerschange() {
        simulator.setMarkAt(Symbol.CROSS, 0, 0);
        assertEquals(Symbol.CIRCLE, simulator.getCurrentPlayerSymbol());
    }

    @Test
    public void returnstrueandposcorrect() {
        boolean result = simulator.setMarkAt(Symbol.CROSS, 2, 5);

        assertTrue(result);

        assertNotNull(simulator.getBoards());
        assertEquals(Symbol.CROSS, simulator.getBoards()[2].getMarks()[5].getSymbol());
    }

    @Test
    public void invalidmovesnegativeoneetup() {

        assertTrue(simulator.setMarkAt(Symbol.CROSS, 0, 4));

        boolean overwriteResult = simulator.setMarkAt(Symbol.CIRCLE, 0, 4);
        assertFalse(overwriteResult);

        assertEquals(Symbol.CROSS, simulator.getBoards()[0].getMarks()[4].getSymbol());

        boolean wrongBoardResult = simulator.setMarkAt(Symbol.CIRCLE, 1, 0);
        assertFalse(wrongBoardResult);

        assertEquals(Symbol.EMPTY, simulator.getBoards()[1].getMarks()[0].getSymbol());

    }

    @Test
    public void wholegamewon() {
        BoardInterface[] boards = new BoardInterface[9];
        for (int i = 0; i < 9; i++) {
            boards[i] = UTTTFactory.createBoard();
        }

        boards[0].setMarkAt(Symbol.CROSS, 0);
        boards[0].setMarkAt(Symbol.CROSS, 1);
        boards[0].setMarkAt(Symbol.CROSS, 2);
        boards[1].setMarkAt(Symbol.CROSS, 0);
        boards[1].setMarkAt(Symbol.CROSS, 1);
        boards[1].setMarkAt(Symbol.CROSS, 2);
        boards[2].setMarkAt(Symbol.CROSS, 0);
        boards[2].setMarkAt(Symbol.CROSS, 1);
        boards[2].setMarkAt(Symbol.CROSS, 2);

        simulator.setBoards(boards);

        assertTrue(simulator.isGameOver());
        assertEquals(Symbol.CROSS, simulator.getWinner());
    }

}