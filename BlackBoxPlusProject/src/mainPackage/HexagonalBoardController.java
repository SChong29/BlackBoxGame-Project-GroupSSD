package mainPackage;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Transform;
import javafx.scene.shape.Line;

import java.util.*;


public class HexagonalBoardController {

    private static Group group = new Group();

    private static final Color rayReflectedColor = Color.WHITE;
    private static final Color rayAbsorbedColor = Color.BLACK;

    // Distance from centre to any point of each hexagon
    public static final int HEX_RADIUS = 35;
    public static final double TRUNCATION_RATIO = 0.5;
    private static final double ROOT_3 = Math.sqrt(3);
    private static final int BOARD_HEIGHT = 9;
    private static final int BOARD_WIDTH = 9;

    private static boolean[][] atoms = new boolean[11][11];
    private static boolean[][] guesses = new boolean[11][11];
    private static ArrayList<Circle> atomGuesses = new ArrayList<>();

    private static RayTile selectedRayTile;

    private static ArrayList<RayTile> rayTiles = new ArrayList<>();
    private static ArrayList<Line> rays = new ArrayList<>();

    private static Random rand = new Random();

    public static boolean isRevealed = false;
    public static int totalAtoms;
    public static int score;
    public static int misplacedAtoms = 0;
    public static int placedRayMarkers = 0;
    static int placedGuesses = 0;

    /**
     * Returns a group populated with a 9-tile-wide hexagonal board
     * @param fill    := The colour to fill the hexagon tiles
     * @param stroke  := The colour to border the hexagon tiles
     * @return        := The group object containing the hexagonal board
     */

    static public Group createBoardGroup(Color fill, Color stroke, Color backingCircleColor) {
        totalAtoms = placeAtoms(); // Place hidden atoms randomly

        Circle backingCircle = new Circle(0,0, 310, backingCircleColor);
        group.getChildren().add(backingCircle);

        // Add hexagons to the group
        for (int x = 1; x < 10; x++) {
            for (int y = 1; y < 10; y++) {
                if (!isValidGridPosition(x, y)) {
                    continue;
                }

                Polygon hexagon = createHexagon();
                hexagon.setFill(fill);
                hexagon.setStroke(stroke);
                hexagon.setStrokeWidth(3);
                hexagon.setLayoutX(calculateXPosition(x, y));
                hexagon.setLayoutY(calculateYPosition(x, y));
                hexagon.setOnMouseEntered(e -> hexagon.setFill(Color.RED));
                hexagon.setOnMouseExited(e -> hexagon.setFill(fill));
                hexagon.setOnMouseClicked(e -> {
                    if(!isRevealed) {
                        int selectedTileX = calculateXIndex(hexagon.getLayoutX(), hexagon.getLayoutY());
                        int selectedTileY = calculateYIndex(hexagon.getLayoutX(), hexagon.getLayoutY());
                        if(guesses[selectedTileX][selectedTileY]) {
                            guesses[selectedTileX][selectedTileY] = false;
                            placedGuesses--;
                            for(Circle c : atomGuesses) {
                                if(c.getLayoutX() == hexagon.getLayoutX() && c.getLayoutY() == hexagon.getLayoutY()) {
                                    group.getChildren().remove(c);
                                    //atomGuesses.remove(c);
                                }
                            }
                        } else {
                            guesses[selectedTileX][selectedTileY] = true;
                            placedGuesses++;
                            Circle atomGuess = new Circle(0, 0, 20);
                            atomGuess.setFill(Color.color(0, 0, 0, 0));
                            atomGuess.setStroke(Color.color(0.6, 0.6, 0.6));
                            atomGuess.setStrokeWidth(2);
                            atomGuess.setMouseTransparent(true);
                            atomGuess.setLayoutX(hexagon.getLayoutX());
                            atomGuess.setLayoutY(hexagon.getLayoutY());
                            atomGuesses.add(atomGuess);
                            group.getChildren().add(atomGuess);
                        }
                    }
                });

                group.getChildren().add(hexagon);
            }
        }


        //Add rayTiles to ArrayList
        {
            rayTiles.add(new RayTile(Direction.E, 0, 1, fill, stroke));
            rayTiles.add(new RayTile(Direction.E, 0, 2, fill, stroke));
            rayTiles.add(new RayTile(Direction.E, 0, 3, fill, stroke));
            rayTiles.add(new RayTile(Direction.E, 0, 4, fill, stroke));
            rayTiles.add(new RayTile(Direction.E, 0, 5, fill, stroke));
            rayTiles.add(new RayTile(Direction.E, 1, 6, fill, stroke));
            rayTiles.add(new RayTile(Direction.E, 2, 7, fill, stroke));
            rayTiles.add(new RayTile(Direction.E, 3, 8, fill, stroke));
            rayTiles.add(new RayTile(Direction.E, 4, 9, fill, stroke));

            rayTiles.add(new RayTile(Direction.SE, 4, 0, fill, stroke));
            rayTiles.add(new RayTile(Direction.SE, 3, 0, fill, stroke));
            rayTiles.add(new RayTile(Direction.SE, 2, 0, fill, stroke));
            rayTiles.add(new RayTile(Direction.SE, 1, 0, fill, stroke));
            rayTiles.add(new RayTile(Direction.SE, 0, 0, fill, stroke));
            rayTiles.add(new RayTile(Direction.SE, 0, 1, fill, stroke));
            rayTiles.add(new RayTile(Direction.SE, 0, 2, fill, stroke));
            rayTiles.add(new RayTile(Direction.SE, 0, 3, fill, stroke));
            rayTiles.add(new RayTile(Direction.SE, 0, 4, fill, stroke));

            rayTiles.add(new RayTile(Direction.SW, 9, 4, fill, stroke));
            rayTiles.add(new RayTile(Direction.SW, 8, 3, fill, stroke));
            rayTiles.add(new RayTile(Direction.SW, 7, 2, fill, stroke));
            rayTiles.add(new RayTile(Direction.SW, 6, 1, fill, stroke));
            rayTiles.add(new RayTile(Direction.SW, 5, 0, fill, stroke));
            rayTiles.add(new RayTile(Direction.SW, 4, 0, fill, stroke));
            rayTiles.add(new RayTile(Direction.SW, 3, 0, fill, stroke));
            rayTiles.add(new RayTile(Direction.SW, 2, 0, fill, stroke));
            rayTiles.add(new RayTile(Direction.SW, 1, 0, fill, stroke));

            rayTiles.add(new RayTile(Direction.W, 6, 1, fill, stroke));
            rayTiles.add(new RayTile(Direction.W, 7, 2, fill, stroke));
            rayTiles.add(new RayTile(Direction.W, 8, 3, fill, stroke));
            rayTiles.add(new RayTile(Direction.W, 9, 4, fill, stroke));
            rayTiles.add(new RayTile(Direction.W, 10, 5, fill, stroke));
            rayTiles.add(new RayTile(Direction.W, 10, 6, fill, stroke));
            rayTiles.add(new RayTile(Direction.W, 10, 7, fill, stroke));
            rayTiles.add(new RayTile(Direction.W, 10, 8, fill, stroke));
            rayTiles.add(new RayTile(Direction.W, 10, 9, fill, stroke));

            rayTiles.add(new RayTile(Direction.NW, 10, 6, fill, stroke));
            rayTiles.add(new RayTile(Direction.NW, 10, 7, fill, stroke));
            rayTiles.add(new RayTile(Direction.NW, 10, 8, fill, stroke));
            rayTiles.add(new RayTile(Direction.NW, 10, 9, fill, stroke));
            rayTiles.add(new RayTile(Direction.NW, 10, 10, fill, stroke));
            rayTiles.add(new RayTile(Direction.NW, 9, 10, fill, stroke));
            rayTiles.add(new RayTile(Direction.NW, 8, 10, fill, stroke));
            rayTiles.add(new RayTile(Direction.NW, 7, 10, fill, stroke));
            rayTiles.add(new RayTile(Direction.NW, 6, 10, fill, stroke));

            rayTiles.add(new RayTile(Direction.NE, 9, 10, fill, stroke));
            rayTiles.add(new RayTile(Direction.NE, 8, 10, fill, stroke));
            rayTiles.add(new RayTile(Direction.NE, 7, 10, fill, stroke));
            rayTiles.add(new RayTile(Direction.NE, 6, 10, fill, stroke));
            rayTiles.add(new RayTile(Direction.NE, 5, 10, fill, stroke));
            rayTiles.add(new RayTile(Direction.NE, 4, 9, fill, stroke));
            rayTiles.add(new RayTile(Direction.NE, 3, 8, fill, stroke));
            rayTiles.add(new RayTile(Direction.NE, 2, 7, fill, stroke));
            rayTiles.add(new RayTile(Direction.NE, 1, 6, fill, stroke));
        }

        for(RayTile rt: rayTiles) {
            rt.polygon.setStrokeWidth(3);

            rt.polygon.setOnMouseEntered(e -> rt.polygon.setFill(Color.RED));
            rt.polygon.setOnMouseExited(e -> rt.polygon.setFill(rt.fill));
            rt.polygon.setOnMouseClicked(e -> {
                if(!isRevealed) {
                    if (!rt.clicked) {
                        placedRayMarkers++;
                        rt.clicked = true;
                        selectedRayTile = rt;
                        rays.addAll(rayMarch(selectedRayTile.x, selectedRayTile.y, selectedRayTile.d, new ArrayList<Line>()));
                    } else {
                        System.out.println("Ray Tile already clicked");
                    }
                }
            });
            group.getChildren().add(rt.polygon);

        }

        return group;
    }


    /**
     * Populates atoms[][] with 5 atoms
     * @return number of placed atoms
     */
    public static int placeAtoms() {

        int numAtoms = 5; // Fixed number of atoms

        for(int i = 1; i < 10; i++) {
            for(int j = 1; j < 10; j++) {
                atoms[i][j] = false;
            }
        }

        for (int i = 0; i < numAtoms; i++) {
            int x, y;
            do {
                // Generate random coordinates within the specified grid bounds
                x = rand.nextInt(9) + 1;
                y = rand.nextInt(9) + 1;
            } while (!isValidGridPosition(x, y) || atoms[x][y]); // Make sure to place atoms within the specified grid bounds and not on top of each other
            atoms[x][y] = true;
        }
        return numAtoms;
    }

    /**
     * Check if a given position is within the grid bounds
     *
     * @param x The x-coordinate of the position
     * @param y The y-coordinate of the position
     * @return true if the position is within the grid bounds, false otherwise
     **/
    public static boolean isValidGridPosition(int x, int y) {
        //x and y are between 0 and 8 (i.e. are in the full square grid)
        // and are within 4 tiles of the diagonal midline (i.e. they don't occupy the truncated corners)
        return (x >= 1 && x <= 9 && y >= 1 && y <= 9) && ((x - y) < 5 && (y - x) < 5);
    }

    /**
     * Check if a given position is a rayTile position
     * @param x The x-coordinate of the position
     * @param y The y-coordinate of the position
     * @return true if the position is a rayTile, false otherwise
     */
    public static boolean isValidRayTilePosition(int x, int y) {
        //x and y are between -1 and 9 (i.e. are in the full square grid or adjacent squares)
        // and are within 5 tiles of the diagonal midline (i.e. they don't occupy the truncated corners)
        // and are not grid tiles
        return (x >= 0 && x <= 11 && y >= 0 && y <= 11) && ((x - y) < 6 && (y - x) < 6) && !isValidGridPosition(x, y);
    }

    /**
     * Returns a hexagonal polygon object with a pointed top
     * @return := the hexagonal polygon
     */
    public static Polygon createHexagon() {
        Polygon hexagon = new Polygon();
        // loop through each point of the hexagon
        for (int i = 0; i < 6; i++) {
            // calc the pos of the current point
            double angleRad = Math.toRadians(60 * i + 30);
            double xPos = HEX_RADIUS * Math.cos(angleRad);
            double yPos = HEX_RADIUS * Math.sin(angleRad);
            hexagon.getPoints().addAll(xPos, yPos);
        }
        return hexagon;
    }


    /**
     * Returns the x coordinate for the centre of a tile, given by its row and column indexes
     * @param x := The x index of the tile
     * @param y := The y index of the tile
     * @return  := The relative x displacement from the origin of the board
     */
    static public double calculateXPosition(int x, int y) {
        return ((x-5) + (0.5 * (5-y))) * (HEX_RADIUS * ROOT_3);
    }

    /**
     * Returns the y coordinate for the centre of a tile, given by its row and column indexes
     * @param x := The x index of the tile
     * @param y := The y index of the tile
     * @return  := The relative y displacement from the origin of the board
     */
    static public double calculateYPosition(int x, int y) {
        return (y-5) * ((double)3 / 2 * HEX_RADIUS);
    }

    /**
     * Returns the column index for a tile given by its x and y coordinates relative to the centre of the board
     * @param x := The x displacement from the centre of the board
     * @param y := The y displacement from the centre of the board
     * @return  := The column index for the given tile coordinates
     */
    static private int calculateXIndex(double x, double y) {
        return (int) Math.round(x / HEX_RADIUS / ROOT_3 - (0.5 * (5-calculateYIndex(x, y))) + 5);
    }

    /**
     * Returns the row index for a tile given by its x and y coordinates relative to the centre of the board
     * @param x := The x displacement from the centre of the board
     * @param y := The y displacement from the centre of the board
     * @return  := The row index for the given tile coordinates
     */
    static private int calculateYIndex(double x, double y) {
        return (int) Math.round(y / ((double)3 / 2 * HEX_RADIUS) + 5);
    }

    /**
     * Returns the direction of a Ray Tile from the rotation that had been applied to it
     * @param rt := Ray tile to get direction of
     * @return   := Direction of the tile (E, SE, SW, W, NW, NE)
     */
    static private Direction calculateRayTileDirection(Polygon rt) {
        double angle = 0;
        for(Transform t : rt.getTransforms()) {
            if(t instanceof Rotate) {
                angle = ((Rotate) t).getAngle();
                break;
            }
        }
        if(-0.1 < angle && angle < 0.1) return Direction.E;
        if(59.9 < angle && angle < 60.1) return Direction.SE;
        if(119.9 < angle && angle < 120.1) return Direction.SW;
        if(179.9 < angle && angle < 180.1) return Direction.W;
        if(239.9 < angle && angle < 240.1) return Direction.NW;
        return Direction.NE;
    }

    /**
     * Creates an arraylist of lines that recursively marches forward from a given position with a given direction
     * Reflects off and is absorbed by atoms
     * @param x := the x index of the source tile
     * @param y := the y index of the source tile
     * @param d := the direction the ray is travelling
     * @param lines := the carried in arraylist of lines
     * @return complete arraylist of lines
     */
    static private ArrayList<Line> rayMarch(int x, int y, Direction d, ArrayList<Line> lines) {

        //Return completed ray when ray has marched off the screen
        if (isValidRayTilePosition(x, y) && (x != selectedRayTile.x || y != selectedRayTile.y)) {
            Color rayExitedColor = Color.color(0.5, rand.nextDouble(), rand.nextDouble());
            for(RayTile rt : rayTiles) {
                if(rt.x == x && rt.y == y && rt.d == inverseDirection(d)) {
                    rt.fill = rayExitedColor;
                    rt.polygon.setFill(rt.fill);
                }
            }
            selectedRayTile.fill = rayExitedColor;
            System.out.println("Ray Exited");
            for(Line l : lines) l.setStroke(rayExitedColor);
            return lines;
        }

        int left_x = 0;
        int left_y = 0;
        int forward_x = 0;
        int forward_y = 0;
        int right_x = 0;
        int right_y = 0;

        //Calculate indexes for tiles to the left, in front, and right of ray
        switch (d) {
            case E -> {
                left_x = x;
                left_y = y - 1;
                forward_x = x + 1;
                forward_y = y;
                right_x = x + 1;
                right_y = y + 1;
            }
            case SE -> {
                left_x = x + 1;
                left_y = y;
                forward_x = x + 1;
                forward_y = y + 1;
                right_x = x;
                right_y = y + 1;
            }
            case SW -> {
                left_x = x + 1;
                left_y = y + 1;
                forward_x = x;
                forward_y = y + 1;
                right_x = x - 1;
                right_y = y;
            }
            case W -> {
                left_x = x;
                left_y = y + 1;
                forward_x = x - 1;
                forward_y = y;
                right_x = x - 1;
                right_y = y - 1;
            }
            case NW -> {
                left_x = x - 1;
                left_y = y;
                forward_x = x - 1;
                forward_y = y - 1;
                right_x = x;
                right_y = y - 1;
            }
            case NE -> {
                left_x = x - 1;
                left_y = y - 1;
                forward_x = x;
                forward_y = y - 1;
                right_x = x + 1;
                right_y = y;
            }
        }

        //Handle Edge Absorption and Edge Reflection
        if (x == selectedRayTile.x && y == selectedRayTile.y) {

            //Handle Edge Absorption
            //Ray can only be absorbed if there is an atom ahead and none to either side
            if (atoms[forward_x][forward_y]) {
                //Only the tile ahead exists
                if (!isValidGridPosition(left_x, left_y) && !isValidGridPosition(right_x, right_y)) {
                    selectedRayTile.fill = rayAbsorbedColor;
                    for(Line l : lines) l.setStroke(rayAbsorbedColor);
                    System.out.println("Absorbed");
                    return lines;
                }
                //The left Tile does not exist and there is no atom to the right
                if (!isValidGridPosition(left_x, left_y) && !atoms[right_x][right_y]) {
                    selectedRayTile.fill = rayAbsorbedColor;
                    for(Line l : lines) l.setStroke(rayAbsorbedColor);
                    System.out.println("Absorbed");
                    return lines;
                }
                //The right tile does not exist and there is no atom to the left
                if (!isValidGridPosition((right_x), right_y) && !atoms[left_x][left_y]) {
                    selectedRayTile.fill = rayAbsorbedColor;
                    for(Line l : lines) l.setStroke(rayAbsorbedColor);
                    System.out.println("Absorbed");
                    return lines;
                }

            }

            //Handle Edge Reflection
            if(!isValidGridPosition(left_x, left_y) && isValidGridPosition(right_x, right_y)) {
                if(atoms[right_x][right_y]) {
                    selectedRayTile.fill = rayReflectedColor;
                    for(Line l : lines) l.setStroke(rayReflectedColor);
                    System.out.println("Reflected");
                    return lines;
                }
            } else if(isValidGridPosition(left_x, left_y) && !isValidGridPosition(right_x, right_y)) {
                if(atoms[left_x][left_y]) {
                    selectedRayTile.fill = rayReflectedColor;
                    for(Line l : lines) l.setStroke(rayReflectedColor);
                    System.out.println("Reflected");
                    return lines;
                }
            }
        }


        //Handle Absorption
        //Ray absorbed when tile in front contains atom, but tile to left and right do not
        if (!atoms[left_x][left_y] && atoms[forward_x][forward_y] && !atoms[right_x][right_y]) {
            selectedRayTile.fill = rayAbsorbedColor;
            for(Line l : lines) l.setStroke(rayAbsorbedColor);
            System.out.println("Absorbed");
            return lines;
        }

        //Handle 60 Reflection to the right
        //Ray reflected when only atom to the left
        if (atoms[left_x][left_y] && !atoms[forward_x][forward_y] && !atoms[right_x][right_y]) {
            switch (d) {
                case E -> {return rayMarch(x, y, Direction.SE, lines);}
                case SE -> {return rayMarch(x, y, Direction.SW, lines);}
                case SW -> {return rayMarch(x, y, Direction.W, lines);}
                case W -> {return rayMarch(x, y, Direction.NW, lines);}
                case NW -> {return rayMarch(x, y, Direction.NE, lines);}
                case NE -> {return rayMarch(x, y, Direction.E, lines);}
            }
        }

        //Handle 60 Reflection to the left
        //Ray reflected when only atom to the right
        if (!atoms[left_x][left_y] && !atoms[forward_x][forward_y] && atoms[right_x][right_y]) {
            switch (d) {
                case E -> {return rayMarch(x, y, Direction.NE, lines);}
                case SE -> {return rayMarch(x, y, Direction.E, lines);}
                case SW -> {return rayMarch(x, y, Direction.SE, lines);}
                case W -> {return rayMarch(x, y, Direction.SW, lines);}
                case NW -> {return rayMarch(x, y, Direction.W, lines);}
                case NE -> {return rayMarch(x, y, Direction.NW, lines);}
            }
        }

        //Handle 120 Reflection to the right
        //Ray reflected when only atom to the front and left
        if (atoms[left_x][left_y] && atoms[forward_x][forward_y] && !atoms[right_x][right_y]) {
            switch (d) {
                case E -> {return rayMarch(x, y, Direction.SW, lines);}
                case SE -> { return rayMarch(x, y, Direction.W, lines);}
                case SW -> {return rayMarch(x, y, Direction.NW, lines);}
                case W -> {return rayMarch(x, y, Direction.NE, lines);}
                case NW -> {return rayMarch(x, y, Direction.E, lines);}
                case NE -> {return rayMarch(x, y, Direction.SE, lines);}
            }
        }

        //Handle 120 Reflection to the left
        //Ray reflected when only atom to the front and right
        if (!atoms[left_x][left_y] && atoms[forward_x][forward_y] && atoms[right_x][right_y]) {
            switch (d) {
                case E -> {return rayMarch(x, y, Direction.NW, lines);}
                case SE -> {return rayMarch(x, y, Direction.NE, lines);}
                case SW -> {return rayMarch(x, y, Direction.E, lines);}
                case W -> {return rayMarch(x, y, Direction.SE, lines);}
                case NW -> {return rayMarch(x, y, Direction.SW, lines);}
                case NE -> {return rayMarch(x, y, Direction.W, lines);}
            }
        }

        //Handle 180 Reflection
        //Ray reflected when atom to the left and right
        if (atoms[left_x][left_y] && atoms[right_x][right_y]) {
            selectedRayTile.fill = rayReflectedColor;
            for(Line l : lines) l.setStroke(rayReflectedColor);
            System.out.println("Reflected");
            return lines;
        }

        // Calculate the positions
        double startX = calculateXPosition(x, y);
        double startY = calculateYPosition(x, y);
        double endX = calculateXPosition(forward_x, forward_y);
        double endY = calculateYPosition(forward_x, forward_y);

        // Create and configure the line
        Line line = new Line(startX, startY, endX, endY);
        line.setStrokeWidth(2);

        // Add the line to the list
        lines.add(line);

        // Recursively call rayMarch with updated coordinates
        return rayMarch(forward_x, forward_y, d, lines);


    }

    private static Direction inverseDirection(Direction d) {
        switch(d) {
            case E -> {return Direction.W;}
            case SE -> {return Direction.NW;}
            case SW -> {return Direction.NE;}
            case W -> {return Direction.E;}
            case NW -> {return Direction.SE;}
            default -> {return Direction.SW;}
        }
    }

    public static void reveal() {
        isRevealed = true;
        group.getChildren().addAll(rays);
        group.getChildren().removeAll(atomGuesses);


        //Draw Atoms
        for(int x = 0; x < 11; x++) {
            for(int y = 0; y < 11; y++) {
                if(atoms[x][y] && guesses[x][y]) {
                    //Correct Guess
                    Circle showAtom = new Circle(0, 0, 20, Color.GREEN);
                    showAtom.setLayoutX(calculateXPosition(x, y));
                    showAtom.setLayoutY(calculateYPosition(x, y));
                    group.getChildren().add(showAtom);
                } else if (atoms[x][y] && !guesses[x][y]) {
                    //Missed Atom
                    Circle showAtom = new Circle(0, 0, 20, Color.BLUE);
                    showAtom.setLayoutX(calculateXPosition(x, y));
                    showAtom.setLayoutY(calculateYPosition(x, y));
                    group.getChildren().add(showAtom);

                } else if (!atoms[x][y] && guesses[x][y]) {
                    //Incorrect Guess
                    Circle showAtom = new Circle(0, 0, 20, Color.RED);
                    showAtom.setLayoutX(calculateXPosition(x, y));
                    showAtom.setLayoutY(calculateYPosition(x, y));
                    group.getChildren().add(showAtom);

                    misplacedAtoms++;
                }
            }
        }

        //Draw circles of Influence
        for(int x = 0; x < 11; x++) {
            for(int y = 0; y < 11; y++) {
                if(atoms[x][y]) {
                    Circle influence = new Circle(0, 0, HEX_RADIUS*ROOT_3, Color.color(0,0,0,0));
                    influence.setStroke(Color.BLACK);
                    influence.setStrokeWidth(2);
                    influence.setLayoutX(calculateXPosition(x, y));
                    influence.setLayoutY(calculateYPosition(x, y));
                    group.getChildren().add(influence);
                }
            }
        }

        calculateScore();

    }


    public static void resetBoard(Color fill, Color stroke, Color backingCircleColor) {
        // Reset score and other variables
        totalAtoms = 0;
        misplacedAtoms = 0;
        placedRayMarkers = 0;
        placedGuesses = 0;
        score = 0; // Reset score to 0

        // Clear atoms and guesses arrays
        for (int i = 1; i < 10; i++) {
            for (int j = 1; j < 10; j++) {
                atoms[i][j] = false;
                guesses[i][j] = false;
            }
        }

        // Randomly select between 5 and 6 atoms
        totalAtoms = placeAtoms(); // Update totalAtoms with the new number of atoms

        // Clear atom guesses on the board
        group.getChildren().removeAll(atomGuesses);
        atomGuesses.clear();

        // Reset ray tiles to their original colors and clear ray markers
        for (RayTile rt : rayTiles) {
            rt.fill = fill;
            rt.polygon.setFill(fill);
            rt.clicked = false;
        }
        rays.clear();

        // Reset isRevealed flag
        isRevealed = false;

        // Clear previous rays from the board
        group.getChildren().removeAll(rays);

        // Clear previous content from the group
        group.getChildren().clear();

        // Recreate the hexagonal board with the original colors
        createBoardGroup(fill, stroke, backingCircleColor);

        // Update the score display
        calculateScore();
    }

    public static void calculateScore() {
        score = misplacedAtoms * 5 + placedRayMarkers;
    }

}
