package mainPackage;

import javafx.scene.paint.Color;
import javafx.scene.Group;
import javafx.scene.shape.Polygon;
import org.testng.annotations.Test;
import static org.junit.jupiter.api.Assertions.*;

public class HexagonalBoardControllerTest {

    @Test
    void testCreateBoardGroup() {
        // Test creating a board group
        assertNotNull(HexagonalBoardController.createBoardGroup(Color.WHITE, Color.BLACK, Color.BLUE));
    }

    @Test
    void testPlaceAtoms() {
        // Test placing atoms
        int totalAtoms = HexagonalBoardController.placeAtoms();
        assertTrue(totalAtoms == 5, "Total atoms should be 5");
    }

    @Test
    void testIsValidGridPosition() {
        // Test valid grid positions
        assertTrue(HexagonalBoardController.isValidGridPosition(1, 1));
        assertTrue(HexagonalBoardController.isValidGridPosition(5, 5));
        assertTrue(HexagonalBoardController.isValidGridPosition(9, 9));

        // Test invalid grid positions
        assertFalse(HexagonalBoardController.isValidGridPosition(0, 0));
        assertFalse(HexagonalBoardController.isValidGridPosition(10, 10));
        assertFalse(HexagonalBoardController.isValidGridPosition(5, 10));
    }


    @Test
    void testCreateHexagon() {
        // Test creation of hexagon
        Polygon hexagon = HexagonalBoardController.createHexagon();
        assertNotNull(hexagon, "Hexagon creation failed");
    }
}
