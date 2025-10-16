package mainPackage;


import javafx.scene.shape.Polygon;
import javafx.scene.transform.Rotate;
import javafx.scene.paint.Color;

import static mainPackage.HexagonalBoardController.HEX_RADIUS;
import static mainPackage.HexagonalBoardController.TRUNCATION_RATIO;

import static mainPackage.HexagonalBoardController.calculateXPosition;
import static mainPackage.HexagonalBoardController.calculateYPosition;

public class RayTile {

    Polygon polygon = new Polygon();
    Direction d;
    int x;
    int y;
    Color fill;
    Color stroke;
    Boolean clicked;

    RayTile(Direction d, int x, int y, Color fill, Color stroke) {
        this.d = d;
        this.x = x;
        this.y = y;
        this.fill = fill;
        this.stroke = stroke;
        clicked = false;

        double angle = Math.toRadians(30);

        polygon.getPoints().addAll(Math.cos(angle)*HEX_RADIUS*TRUNCATION_RATIO, -Math.sin(angle)*HEX_RADIUS*TRUNCATION_RATIO,
                Math.cos(angle)*HEX_RADIUS*TRUNCATION_RATIO, Math.sin(angle)*HEX_RADIUS*TRUNCATION_RATIO,
                Math.cos(angle)*HEX_RADIUS, Math.sin(angle)*HEX_RADIUS,
                Math.cos(angle)*HEX_RADIUS, -Math.sin(angle)*HEX_RADIUS);
        switch (d) {
            case E -> polygon.getTransforms().add(new Rotate(0, 0, 0));
            case SE -> polygon.getTransforms().add(new Rotate(60, 0, 0));
            case SW -> polygon.getTransforms().add(new Rotate(120, 0, 0));
            case W -> polygon.getTransforms().add(new Rotate(180, 0, 0));
            case NW -> polygon.getTransforms().add(new Rotate(240, 0, 0));
            case NE -> polygon.getTransforms().add(new Rotate(300, 0, 0));
        }
        polygon.setLayoutX(calculateXPosition(x,y));
        polygon.setLayoutY(calculateYPosition(x,y));
        polygon.setFill(fill);
        polygon.setStroke(stroke);
    }


}
