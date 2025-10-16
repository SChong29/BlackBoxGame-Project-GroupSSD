package mainPackage;

import javafx.scene.paint.Color;
import org.testng.annotations.Test;

import static mainPackage.HexagonalBoardController.HEX_RADIUS;
import static mainPackage.HexagonalBoardController.TRUNCATION_RATIO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RayTileTest {

    @Test
    public void testRayTileInitialization() {
        RayTile rayTile = new RayTile(Direction.E, 3, 4, Color.RED, Color.BLACK);
        assertEquals(Direction.E, rayTile.d);
        assertEquals(3, rayTile.x);
        assertEquals(4, rayTile.y);
        assertEquals(Color.RED, rayTile.fill);
        assertEquals(Color.BLACK, rayTile.stroke);
        assertEquals(false, rayTile.clicked); // Initial click state should be false
    }

    @Test
    public void testPolygonPoints() {
        RayTile rayTile = new RayTile(Direction.SE, 2, 3, Color.BLUE, Color.GREEN);
        double angle = Math.toRadians(30);
        double expectedX1 = Math.cos(angle) * HEX_RADIUS * TRUNCATION_RATIO;
        double expectedY1 = -Math.sin(angle) * HEX_RADIUS * TRUNCATION_RATIO;
        double expectedX2 = Math.cos(angle) * HEX_RADIUS * TRUNCATION_RATIO;
        double expectedY2 = Math.sin(angle) * HEX_RADIUS * TRUNCATION_RATIO;
        double expectedX3 = Math.cos(angle) * HEX_RADIUS;
        double expectedY3 = Math.sin(angle) * HEX_RADIUS;
        double expectedX4 = Math.cos(angle) * HEX_RADIUS;
        double expectedY4 = -Math.sin(angle) * HEX_RADIUS;

        assertEquals(expectedX1, rayTile.polygon.getPoints().get(0));
        assertEquals(expectedY1, rayTile.polygon.getPoints().get(1));
        assertEquals(expectedX2, rayTile.polygon.getPoints().get(2));
        assertEquals(expectedY2, rayTile.polygon.getPoints().get(3));
        assertEquals(expectedX3, rayTile.polygon.getPoints().get(4));
        assertEquals(expectedY3, rayTile.polygon.getPoints().get(5));
        assertEquals(expectedX4, rayTile.polygon.getPoints().get(6));
        assertEquals(expectedY4, rayTile.polygon.getPoints().get(7));
    }

    @Test
    public void testPolygonLayout() {
        RayTile rayTile = new RayTile(Direction.SW, 1, 1, Color.YELLOW, Color.ORANGE);
        double expectedX = HexagonalBoardController.calculateXPosition(1, 1);
        double expectedY = HexagonalBoardController.calculateYPosition(1, 1);

        assertEquals(expectedX, rayTile.polygon.getLayoutX());
        assertEquals(expectedY, rayTile.polygon.getLayoutY());
    }
}
