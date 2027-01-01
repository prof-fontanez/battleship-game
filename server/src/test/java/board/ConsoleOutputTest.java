package board;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.Duration;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests what {@link ConsoleView} prints, on its own and during a whole {@link Game}.
 */
class ConsoleOutputTest {
    private final PrintStream originalOut = System.out;
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final ConsoleView view = new ConsoleView();

    @BeforeEach
    void captureOutput() {
        System.setOut(new PrintStream(output, true));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOut);
    }

    @Test
    void describesEachResult() {
        view.showShot(new Coordinates(0, 0), new ShotResult.Miss());
        view.showShot(new Coordinates(9, 9), new ShotResult.Hit());
        view.showShot(new Coordinates(2, 4), new ShotResult.Sunk(ShipType.CARRIER));
        view.showShot(new Coordinates(2, 4), new ShotResult.AlreadyCalled());

        assertEquals(List.of(
                "coordinates A1 is a miss.",
                "coordinates J10 is a hit!",
                "coordinates C5 is a hit!",
                "You sank their carrier",
                "Coordinate already called."), lines());
    }

    @Test
    void gameEndsWhenAllShipsAreSunk() {
        Board board = new Board();
        board.placeShipOnBoard(new GamePiece(1, ShipType.DESTROYER), new Coordinates(0, 0), Orientation.H);
        board.placeShipOnBoard(new GamePiece(2, ShipType.CRUISER), new Coordinates(4, 4), Orientation.V);

        new Game(board, new ShotGenerator(new Random(42)), view, Duration.ZERO).play();

        assertTrue(board.allShipsSunk());
        assertEquals(5, lines().stream().filter(line -> line.endsWith("is a hit!")).count());
        assertEquals(1, lines().stream().filter("You sank their destroyer"::equals).count());
        assertEquals(1, lines().stream().filter("You sank their cruiser"::equals).count());
        assertEquals("You win! Game over.", lines().getLast());
    }

    private List<String> lines() {
        return output.toString().lines().toList();
    }
}
