package mainPackage;

import javafx.animation.*;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Cursor;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.Random;

import static mainPackage.HexagonalBoardController.createBoardGroup;

public class mainApplication extends Application {

    int width = 1200;
    int height = 675;

    Color boardFill = Color.web("#ffaf5c");
    Color boardStroke = Color.web("#ff8c00");
    Color backingCircleColor = Color.web("#e07000");

    Color color1 = Color.web("#ff8c00");    // Body Color
    Color color2 = Color.web("#ffaf5c");    // Button Color
    Color color3 = Color.web("#ffffff");    // Text Color

    Scene mainMenuScene; // Declare mainMenuScene as a field to make it accessible

    // Create black squares
    Pane blackSquare = new Pane();
    Pane whiteSquare = new Pane();
    Pane anotherSquare = new Pane();

    // Create texts for the keys
    Text keyText1 = new Text("Ray Absorbed");
    Text keyText2 = new Text("Ray Reflected");
    Text keyText3 = new Text("Ray Exited");

    @Override
    public void start(Stage primaryStage) throws IOException {
        // Constructing the gameBoardScene
        Group hexBoard = createBoardGroup(boardFill, boardStroke, backingCircleColor);
        VBox keysBox = new VBox(10); // Set spacing between keys
        keysBox.setAlignment(Pos.TOP_LEFT); // Align items to the left
        // Set background color and corner radius for black square
        blackSquare.setPrefSize(20, 20);
        blackSquare.setBackground(new Background(new BackgroundFill(Color.BLACK, new CornerRadii(10), Insets.EMPTY)));

        // Set background color and corner radius for white square
        whiteSquare.setPrefSize(20, 20);
        whiteSquare.setBackground(new Background(new BackgroundFill(Color.WHITE, new CornerRadii(10), Insets.EMPTY)));

        // Set background color and corner radius for another square
        anotherSquare.setPrefSize(20, 20);
        anotherSquare.setBackground(new Background(new BackgroundFill(Color.BLUE, new CornerRadii(10), Insets.EMPTY)));
        // Define the duration for color changing
        Duration duration = Duration.seconds(1);

        // Create a random color generator
        Random random = new Random();

        // Define a keyframe event for color changing
        EventHandler<ActionEvent> colorChangeHandler = event -> {
            // Generate a random color
            Color randomColor = Color.rgb(random.nextInt(256), random.nextInt(256), random.nextInt(256));
            // Update the background color of anotherSquare
            BackgroundFill backgroundFill = new BackgroundFill(randomColor, new CornerRadii(10), Insets.EMPTY);
            Background background = new Background(backgroundFill);
            anotherSquare.setBackground(background);
        };

        // Create a timeline for color changing
        Timeline colorChangeTimeline = new Timeline(new KeyFrame(duration, colorChangeHandler));

        // Set the timeline to repeat indefinitely
        colorChangeTimeline.setCycleCount(Timeline.INDEFINITE);
        // Start the timeline
        colorChangeTimeline.play();

        // Add the mouse cursor effect
        anotherSquare.setOnMouseEntered(event -> anotherSquare.setCursor(Cursor.HAND));

        // Set text color and font for the keys
        keyText1.setFill(Color.WHITE);
        keyText2.setFill(Color.WHITE);
        keyText3.setFill(Color.WHITE);
        keyText1.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        keyText2.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        keyText3.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        // Create HBoxes to hold the squares and texts
        HBox keyBox1 = new HBox(10); // Set spacing between square and text
        keyBox1.setAlignment(Pos.TOP_LEFT); // Align items to the left
        keyBox1.getChildren().addAll(blackSquare, keyText1);

        HBox keyBox2 = new HBox(10); // Set spacing between square and text
        keyBox2.setAlignment(Pos.TOP_LEFT); // Align items to the left
        keyBox2.getChildren().addAll(whiteSquare, keyText2);

        HBox keyBox3 = new HBox(10); // Set spacing between square and text
        keyBox3.setAlignment(Pos.TOP_LEFT); // Align items to the left
        keyBox3.getChildren().addAll(anotherSquare, keyText3);

        // Adjust positions of key boxes
        keyBox1.setTranslateX(-625);
        keyBox1.setTranslateY(-280);
        keyBox2.setTranslateX(-625);
        keyBox2.setTranslateY(-220);
        keyBox3.setTranslateX(-625);
        keyBox3.setTranslateY(-160);

        // Add the key boxes to the main menu VBox
        hexBoard.getChildren().addAll(keyBox1, keyBox2, keyBox3);

        // Creating a back button
        Button backButton = new Button("Back");
        backButton.setStyle("-fx-background-color: #ffaf5c; -fx-text-fill: white; -fx-font-size: 20px; -fx-padding: 10px 20px;");
        addHoverEffect(backButton);
        backButton.setOnAction((event) -> {
            primaryStage.setScene(mainMenuScene); // Switch to main menu scene
        });
        backButton.setTranslateX(470);
        backButton.setTranslateY(290);

        //Display score
        Text scoreBoard = new Text(10, 30, "Score: 0");
        scoreBoard.setFill(Color.WHITE);
        scoreBoard.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        scoreBoard.setEffect(new DropShadow(5, Color.BLACK));
        scoreBoard.setTranslateX(350);
        scoreBoard.setTranslateY(-300);
        // Set alignment to top right
        StackPane.setAlignment(scoreBoard, Pos.TOP_RIGHT);
        Button revealButton = new Button("Reveal");
        revealButton.setStyle("-fx-background-color: #ffaf5c; -fx-text-fill: white; -fx-font-size: 20px; -fx-padding: 10px 20px;");
        addHoverEffect(backButton);
        revealButton.setOnAction((event) -> {
            if (HexagonalBoardController.placedGuesses >= HexagonalBoardController.totalAtoms) {
                HexagonalBoardController.reveal();
                scoreBoard.setVisible(true);
                scoreBoard.setText("Score: " + HexagonalBoardController.score);
            } else {
                System.out.println("Too few atoms guessed");
            }

        });
        revealButton.setTranslateX(470);
        revealButton.setTranslateY(200);

        //Button to play again
        Button playAgainButton = new Button("Play Again");
        playAgainButton.setStyle("-fx-background-color: #ffaf5c; -fx-text-fill: white; -fx-font-size: 20px; -fx-padding: 10px 20px;");
        addHoverEffect(playAgainButton);
        // Initialize atomCountText
        Text atomCountText = new Text("Number of Atoms: " + HexagonalBoardController.totalAtoms);
        atomCountText.setFill(Color.WHITE);
        atomCountText.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        atomCountText.setEffect(new DropShadow(5, Color.BLACK));
        atomCountText.setTranslateX(-600); // Move the atom count text a bit more to the left
        Group gameElementsGroup = new Group(hexBoard, revealButton, backButton, scoreBoard, playAgainButton, atomCountText, keyBox1, keyBox2, keyBox3);

        // Creating a StackPane to hold gameElementsGroup
        StackPane gameBoardPane = new StackPane(gameElementsGroup);




        Scene gameBoardScene = new Scene(gameBoardPane, width, height);

        // Inside the action event for the "Play Again" button
        playAgainButton.setOnAction((event) -> {
            primaryStage.setScene(mainMenuScene);
            // Reset the game board
            HexagonalBoardController.resetBoard(boardFill, boardStroke, backingCircleColor);
            // Reset the score to 0
            scoreBoard.setText("Score: 0");
            // Remove the previous atomCountText before adding a new one
            gameBoardPane.getChildren().remove(atomCountText);
            // Create a new atomCountText
            Text finalAtomCountText = new Text("Number of Atoms: " + HexagonalBoardController.totalAtoms);
            finalAtomCountText.setFill(Color.WHITE);
            finalAtomCountText.setFont(Font.font("Arial", FontWeight.BOLD, 24));
            finalAtomCountText.setEffect(new DropShadow(5, Color.BLACK));
            finalAtomCountText.setTranslateX(-600); // Move the atom count text a bit more to the left
            // Add the new atomCountText to the gameBoardPane
            gameElementsGroup.getChildren().add(finalAtomCountText);
        });


        playAgainButton.setTranslateX(-470);
        playAgainButton.setTranslateY(290);


        gameBoardPane.setBackground(new Background(new BackgroundFill(color1, null, null)));


        // Constructing the mainMenuScene
        Button mainMenuStartGameBT = new Button("Start Game");
        mainMenuStartGameBT.setStyle("-fx-background-color: #ffaf5c; -fx-text-fill: white; -fx-font-size: 20px; -fx-padding: 10px 20px;");
        mainMenuStartGameBT.setOnAction((event) -> {
            primaryStage.setScene(gameBoardScene);
        });

        Button mainMenuQuitBT = new Button("Quit");
        mainMenuQuitBT.setStyle("-fx-background-color: #ffaf5c; -fx-text-fill: white; -fx-font-size: 20px; -fx-padding: 10px 20px;");
        mainMenuQuitBT.setOnAction((event) -> {
            primaryStage.close();
        });
        Text instructionsText = new Text(
                "Welcome to BlackBox+!\n\nInstructions:\n" +
                        "1. Click on the edges of the board to place ray markers.\n" +
                        "2. Use logic to deduce the location of the atoms.\n" +
                        "3. Make your final guesses for the atoms positions.\n" +
                        "4. Have fun!"
        );
        instructionsText.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        instructionsText.setFill(color3);


        VBox mainMenuVBox = new VBox(50, instructionsText, mainMenuStartGameBT, mainMenuQuitBT);
        mainMenuVBox.setAlignment(Pos.CENTER);
        mainMenuVBox.setBackground(new Background(new BackgroundFill(color1, null, null)));
        mainMenuVBox.setPadding(new Insets(50));

        mainMenuScene = new Scene(mainMenuVBox, width, height); // Initialize mainMenuScene

        // Add background animation to the main menu
        LinearGradient gradient1 = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#ff8c00")),
                new Stop(1, Color.web("#ffaf5c")));
        LinearGradient gradient2 = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#ffaf5c")),
                new Stop(1, Color.web("#ff8c00")));
        BackgroundFill backgroundFill1 = new BackgroundFill(gradient1, null, null);
        BackgroundFill backgroundFill2 = new BackgroundFill(gradient2, null, null);
        Animation animation = new Transition() {
            {
                setCycleDuration(Duration.seconds(3));
                setInterpolator(Interpolator.LINEAR);
            }

            protected void interpolate(double frac) {
                if (frac < 0.5) {
                    mainMenuVBox.setBackground(new Background(backgroundFill1));
                } else {
                    mainMenuVBox.setBackground(new Background(backgroundFill2));
                }
            }
        };
        animation.setCycleCount(Animation.INDEFINITE);
        animation.play();

        // Add shadow effect to buttons
        DropShadow dropShadow = new DropShadow();
        dropShadow.setRadius(5);
        dropShadow.setOffsetX(3);
        dropShadow.setOffsetY(3);
        dropShadow.setColor(Color.rgb(0, 0, 0, 0.5));
        mainMenuStartGameBT.setEffect(dropShadow);
        mainMenuQuitBT.setEffect(dropShadow);

        // Add fade-in animation to the main menu components
        FadeTransition fadeInTransition = new FadeTransition(Duration.seconds(2), mainMenuVBox);
        fadeInTransition.setFromValue(0);
        fadeInTransition.setToValue(1);
        fadeInTransition.setCycleCount(1);
        fadeInTransition.play();

        // Add hover effect to buttons
        addHoverEffect(mainMenuStartGameBT);
        addHoverEffect(mainMenuQuitBT);

        // Set drop shadow effect to blackSquare and its text
        addDropShadow(blackSquare);
        addDropShadow(keyText1);

        // Set drop shadow effect to whiteSquare and its text
        addDropShadow(whiteSquare);
        addDropShadow(keyText2);

        // Set drop shadow effect to anotherSquare and its text
        addDropShadow(anotherSquare);
        addDropShadow(keyText3);

        // Present Stage
        primaryStage.setResizable(false);
        primaryStage.setTitle("BlackBox+");
        primaryStage.setScene(mainMenuScene);
        primaryStage.show();
    }

    // Function to add hover effect to buttons
    public void addHoverEffect(Button button) {
        DropShadow hoverShadow = new DropShadow();
        hoverShadow.setRadius(5);
        hoverShadow.setOffsetX(3);
        hoverShadow.setOffsetY(3);
        hoverShadow.setColor(Color.rgb(255, 255, 255, 0.8));

        button.setOnMouseEntered(e -> button.setEffect(hoverShadow));
        button.setOnMouseExited(e -> button.setEffect(null));
    }

    // Create a method to add drop shadow effect to a Node
    private void addDropShadow(Node node) {
        DropShadow dropShadow = new DropShadow();
        dropShadow.setRadius(5);
        dropShadow.setOffsetX(3);
        dropShadow.setOffsetY(3);
        dropShadow.setColor(Color.rgb(0, 0, 0, 0.5));
        node.setEffect(dropShadow);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
