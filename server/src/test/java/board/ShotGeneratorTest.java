package board;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShotGeneratorTest {
    private static final int SQUARES = Board.SIZE * Board.SIZE;

    @Test
    void callsEveryCoordinateOnce() {
        Set<Coordinates> expected = new HashSet<>();
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                expected.add(new Coordinates(row, col));
            }
        }

        assertEquals(expected, new HashSet<>(allShots(new ShotGenerator(new Random()))));
    }

    @Test
    void sameSeedGivesTheSameShots() {
        assertEquals(allShots(new ShotGenerator(new Random(42))), allShots(new ShotGenerator(new Random(42))));
    }

    @Test
    void failsWhenThereAreNoShotsLeft() {
        ShotGenerator generator = new ShotGenerator(new Random());
        allShots(generator);

        assertThrows(NoSuchElementException.class, generator::nextShot);
    }

    private static List<Coordinates> allShots(ShotGenerator generator) {
        List<Coordinates> shots = new ArrayList<>();
        for (int i = 0; i < SQUARES; i++) {
            shots.add(generator.nextShot());
        }
        return shots;
    }
}
