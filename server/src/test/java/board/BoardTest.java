package board;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardTest {
    private static final GamePiece DESTROYER = new GamePiece(1, ShipType.DESTROYER);
    private static final GamePiece CARRIER = new GamePiece(2, ShipType.CARRIER);

    private Board board;

    @BeforeEach
    void createBoard() {
        board = new Board();
    }

    @Test
    void newBoardIsOpenWater() {
        assertEquals(".".repeat(Board.SIZE * Board.SIZE), symbols());
    }

    @Test
    void verticalShipGoesDown() {
        board.placeShipOnBoard(DESTROYER, new Coordinates(3, 4), Orientation.V);

        assertEquals('1', board.symbolAt(new Coordinates(3, 4)));
        assertEquals('1', board.symbolAt(new Coordinates(4, 4)));
        assertEquals(2, countOf('1'));
    }

    @Test
    void horizontalShipGoesRight() {
        board.placeShipOnBoard(DESTROYER, new Coordinates(3, 4), Orientation.H);

        assertEquals('1', board.symbolAt(new Coordinates(3, 4)));
        assertEquals('1', board.symbolAt(new Coordinates(3, 5)));
        assertEquals(2, countOf('1'));
    }

    @ParameterizedTest
    @EnumSource(ShipType.class)
    void shipTakesAsManySquaresAsItsSize(ShipType type) {
        board.placeShipOnBoard(new GamePiece(7, type), new Coordinates(0, 0), Orientation.H);

        assertEquals(type.getSize(), countOf('7'));
    }

    @ParameterizedTest
    @CsvSource({"5, 0, V", "0, 5, H"})
    void shipCanTouchTheEdge(int row, int col, Orientation orientation) {
        board.placeShipOnBoard(CARRIER, new Coordinates(row, col), orientation);

        assertEquals(5, countOf('2'));
    }

    @ParameterizedTest
    @CsvSource({"6, 0, V", "0, 6, H", "-1, 0, V", "0, -1, H", "10, 0, H", "0, 10, V"})
    void shipOffTheBoardIsRejectedAndLeavesNothingBehind(int row, int col, Orientation orientation) {
        Coordinates head = new Coordinates(row, col);

        assertThrows(IllegalArgumentException.class, () -> board.placeShipOnBoard(CARRIER, head, orientation));
        assertEquals(0, countOf('2'));
        assertTrue(board.allShipsSunk());
    }

    @Test
    void overlappingShipIsRejectedAndLeavesNothingBehind() {
        board.placeShipOnBoard(DESTROYER, new Coordinates(0, 3), Orientation.V);
        Coordinates head = new Coordinates(0, 0);

        assertThrows(IllegalArgumentException.class, () -> board.placeShipOnBoard(CARRIER, head, Orientation.H));
        assertEquals(0, countOf('2'));
        assertEquals(2, countOf('1'));
    }

    @Test
    void shotAtOpenWaterIsAMiss() {
        Coordinates shot = new Coordinates(5, 5);

        assertEquals(new ShotResult.Miss(), board.move(shot));
        assertEquals('o', board.symbolAt(shot));
    }

    @Test
    void lastHitSinksTheShip() {
        board.placeShipOnBoard(DESTROYER, new Coordinates(0, 0), Orientation.H);

        assertEquals(new ShotResult.Hit(), board.move(new Coordinates(0, 0)));
        assertEquals(new ShotResult.Sunk(ShipType.DESTROYER), board.move(new Coordinates(0, 1)));
        assertEquals(2, countOf('*'));
    }

    @Test
    void repeatedShotIsReportedAndChangesNothing() {
        board.placeShipOnBoard(DESTROYER, new Coordinates(0, 0), Orientation.H);
        Coordinates hit = new Coordinates(0, 0);
        Coordinates miss = new Coordinates(5, 5);
        board.move(hit);
        board.move(miss);
        String before = symbols();

        assertEquals(new ShotResult.AlreadyCalled(), board.move(hit));
        assertEquals(new ShotResult.AlreadyCalled(), board.move(miss));
        assertEquals(before, symbols());
    }

    @Test
    void allShipsAreSunkOnlyAfterTheLastOne() {
        board.placeShipOnBoard(DESTROYER, new Coordinates(0, 0), Orientation.H);
        board.placeShipOnBoard(new GamePiece(3, ShipType.DESTROYER), new Coordinates(5, 0), Orientation.H);

        board.move(new Coordinates(0, 0));
        board.move(new Coordinates(0, 1));
        assertFalse(board.allShipsSunk());

        board.move(new Coordinates(5, 0));
        board.move(new Coordinates(5, 1));
        assertTrue(board.allShipsSunk());
    }

    private long countOf(char symbol) {
        return symbols().chars().filter(c -> c == symbol).count();
    }

    private String symbols() {
        StringBuilder symbols = new StringBuilder();
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                symbols.append(board.symbolAt(new Coordinates(row, col)));
            }
        }
        return symbols.toString();
    }
}
