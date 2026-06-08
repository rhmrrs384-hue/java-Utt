packgae utt.tests;

 import static org.junit.Assert.*;
 import org.junit.Before;
 import org.junit.Test;
 import uttt.UTTTFactory;
 import uttt.game.MarkInterface;
 import uttt.utils.Symbol;

 public class MarkTest{
    MarkInterface mark;
    @Before
    public void set() throws Exception{
        // creates new mark before every test 
        mark = UTTTFactory.createMark(Symbol.CROSS, 5);
    }

    // all tests for get symbol() = >

    @Test
    public void crossreturn(){
        // should return cross or else bug
        assertEquals(Symbol.CROSS, mark.getSymbol());
    }

    @Test 
    public void circlereturn () {
        // checks if the circle output symbol or not 
        MarkInterface circlemark = UTTTFactory.createMark(Symbol.CIRCLE,0);
        assertEquals(Symbol.CIRCLE , circlemark.getSymbol());
    }

    @Test 
    public void returnempty(){
        MarkInterface mark_Empty = UTTTFactory.createMark(Symbol.EMPTY,0);
        assertEquals(Symbol.EMPTY, mark_Empty.getSymbol());

    }


    // all tests for get positions:

    @Test
    public void inboundposition(){
        // creating a position within valid boundary safe zone and checking
        assertEquals(5, mark.getPosition());
    }

     // creating a position on valid boundary safe zone and checking 

    @Test
    public void boundaryposition_min(){
        //0
        MarkInterface boundary_pos_min = UTTTFactory.createMark(Symbol.CROSS, 0);
        assertEquals(0, boundary_pos_min.getPosition());
    }

    @Test
    public void boundaryposition_max(){
        //8
        MarkInterface boundary_pos_max = UTTTFactory.createMark(Symbol.CROSS, 8);
        assertEquals(8, boundary_pos_max.getPosition());
    }

    // setSymbols tests:

    @Test
    public void cross_to_circle(){
        
        mark.setSymbol(Symbol.CIRCLE);
        assertEquals(Symbol.CIRCLE, mark.getSymbol());
    }

    @Test
    public void cross_to_empty(){
        
        mark.setSymbol(Symbol.EMPTY);
        assertEquals(Symbol.EMPTY, mark.getSymbol());
    }

    @Test
    public void circle_to_cross(){
        
        MarkInterface markcircle = UTTTFactory.createMark(Symbol.CIRCLE, 0);

        markcircle.setSymbol(Symbol.CROSS);
        assertEquals(Symbol.CROSS, markcircle.getSymbol());
    }

    @Test(expected =  IllegalArgumentException.class)
    public void throwsnull() {

        mark.setSymbol(null);

    }





 }
