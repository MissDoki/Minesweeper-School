package com.elizabeth.Data;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class GameBoard {
    private final StackPane display = new StackPane();
    private final Images image = new Images();
    private final GridPane gameArea = new GridPane();
    private final Random rand = new Random();
    private final Label bombCounter = new Label();
    private final Label timerDisplay = new Label();
    private final AtomicBoolean timerPause = new AtomicBoolean(true);
    private final AtomicInteger timerSeconds = new AtomicInteger(0);
    private ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private final int rows = 7;
    private final int cols = 7;
    private final int bombsAmountDefault = 11;
    private int bombsAmount;
    private int flagCount;
    private boolean safeClick;
    private boolean gameover;
    private final List<List<Cell>> cells = new ArrayList<>(cols);

    public Node init() {
        // Reset game
        bombsAmount = bombsAmountDefault;
        safeClick = true;
        gameover = false;
        flagCount = 0;
        timerPause.set(true);
        resetTimer();
        scheduler = Executors.newSingleThreadScheduledExecutor();
        timerDisplay.setText("Time: 00:00:00");
        cells.clear();

        // Set up game
        for (int x = 0; x < rows; x++) {
            List<Cell> column = new ArrayList<>(rows);
            cells.add(column);
            for (int y = 0; y < cols; y++) {
                Cell cell = new Cell(x, y);
                column.add(cell);
                ImageView buttonImage = new ImageView(image.getButton());
                Button button = new Button();
                cell.setUI(buttonImage, button);
                button.setPadding(Insets.EMPTY);
                button.setPrefSize(48, 48);
                gameArea.add(button, x, y, 1, 1);
                button.setGraphic(buttonImage);
                button.setStyle("-fx-padding: 0;\n" +
                        "    -fx-background-color: #c0c0c0;\n" +
                        "    -fx-border-width: 2 1 1 2;\n" +
                        "    -fx-border-color: white #808080 #808080 white;");

                button.setOnMouseClicked(e ->{
                    if (gameover) {return;}
                    if (timerPause.get() && !safeClick) {return;}
                    if(cell.isRevealed()){return;}
                    if(e.getButton() == MouseButton.SECONDARY){
                        cell.setFlagged(!cell.isFlagged());
                        if (cell.isFlagged()) {
                            flagCount++;
                            cell.getImageView().setImage(image.getButtonFlag());
                        }else{
                            flagCount--;
                            cell.getImageView().setImage(image.getButton());
                        }
                        if(didWin()){
                            winScreen();
                        }
                    }else if(e.getButton() == MouseButton.PRIMARY){
                        if(!cell.isFlagged()){
                            reveal(cell);
                            if(didWin()){
                                winScreen();
                            }
                        }
                    }
                    updateBombCounter();
                });
            }
        }

        // Set up displays
        HBox textDisplays = new HBox();
        textDisplays.setAlignment(Pos.CENTER);
        textDisplays.setSpacing(20);
        textDisplays.getChildren().addAll(bombCounter, timerDisplay);
        updateBombCounter();

        HBox tiles = new HBox(gameArea);
        tiles.setAlignment(Pos.CENTER);
        gameArea.setPadding(new Insets(20,0,0,0));

        HBox bottomLayout = new HBox();
        Button restart = new Button("RESTART");
        Button pause = new Button("PAUSE");
        Button quit = new Button("QUIT");

        restart.setOnMouseClicked(e ->{ reset(); });

        pause.setOnMouseClicked(e ->{ pauseUnpause(pause); });

        quit.setOnMouseClicked(e ->{ quit(); });
        restart.setStyle("-fx-background-color: transparent;");
        pause.setStyle("-fx-background-color: transparent;");
        quit.setStyle("-fx-background-color: transparent;");

        bottomLayout.getChildren().addAll(restart, pause, quit);
        bottomLayout.setAlignment(Pos.CENTER);
        bottomLayout.setSpacing(60);
        bottomLayout.setPadding(new Insets(10,0,0,0));

        VBox layout = new VBox();
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(0, 0, 0, 0));
        layout.getChildren().addAll(textDisplays, tiles, bottomLayout);
        layout.setPadding(new Insets(35,0,0,0));

        display.getChildren().clear();
        display.getChildren().add(layout);
        return display;
    }

    public List<Cell> getAdjacentCells(int rows, int cols){
        List<Cell> adjacentCell = new ArrayList<>();
        for(int x = rows -1; x <= rows +1; x++){
            if(x < 0){continue;}
            if(x >= this.rows){continue;}

            for(int y = cols -1; y <= cols +1; y++){
                if(y < 0){continue;}
                if(y >= this.cols){continue;}
                if(y == cols && x == rows){continue;}
                adjacentCell.add(cells.get(x).get(y));
            }
        }
        return adjacentCell;
    }

    public void updateBombCounter() {
        bombCounter.setText("Bombs left: " + Math.max(bombsAmount - flagCount, 0));
    }

    public void updateTimer() {
        int seconds = timerSeconds.get();
        int hours = 0;
        while(seconds >= 3600){
            hours ++;
            seconds -= 3600;
        }
        int minutes = 0;
        while(seconds >= 60){
            minutes ++;
            seconds -= 60;
        }
        timerDisplay.setText(String.format("Time: %02d:%02d:%02d", hours,minutes,seconds));
    }

    public void resetTimer(){
        timerPause.set(true);
        scheduler.shutdown();
    }

    public void reset() {init();}

    public void pauseUnpause(Button pause){
        if (safeClick) {return;}

        boolean wasPaused = timerPause.get();
        timerPause.set(!wasPaused);

        if (wasPaused) {
            pause.setText("PAUSE");
        } else {
            pause.setText("UNPAUSE");
        }
    }

    public void quit(){
        Platform.exit();
    }

    public void reveal(Cell cell) {
        if(safeClick){
            generateMines(cell.getRow(), cell.getColumn());
            safeClick = false;
            timerPause.set(false);
            scheduler.scheduleAtFixedRate(new Runnable(){
                public void run(){
                    if(!timerPause.get()){
                        timerSeconds.incrementAndGet();
                        Platform.runLater(() -> updateTimer());
                    }
                }
            }, 1, 1, TimeUnit.SECONDS);
        }

        if (cell.isBomb()){
            cell.setRevealed(true);
            cell.getImageView().setImage(image.getBaseBomb());
            if (!gameover) {
                gameover = true;
                gameOver();
            }
            return;
        }

        if (cell.isRevealed() || cell.isFlagged()) {
            return;
        }
        cell.setRevealed(true);
        int minesInArea = getNearbyMines(cell.getRow(), cell.getColumn());
        if (minesInArea == 0) {
            cell.getImageView().setImage(image.getBaseButton());
            List<Cell> adjacentCells = getAdjacentCells(cell.getRow(), cell.getColumn());
            for (Cell adjacent : adjacentCells) {
                reveal(adjacent);
            }
        } else {
            cell.getImageView().setImage(image.getBaseButton());
            cell.getButton().setText("" + minesInArea);
            cell.getButton().setContentDisplay(ContentDisplay.CENTER);
        }
    }

    public void revealAllBombs() {
        for (int x = 0; x < rows; x++) {
            for (int y = 0; y < cols; y++) {
                Cell cell = cells.get(x).get(y);
                if (cell.isBomb()) {
                    if (!cell.isFlagged()) {
                        reveal(cell);
                    }
                }
            }
        }
    }

    public void gameOver() {
        revealAllBombs();
        resetTimer();
        ImageView imageLoader = new ImageView();
        imageLoader.setImage(this.image.getGameOver());

        HBox gameoverScreen = new HBox(imageLoader);
        gameoverScreen.setAlignment(Pos.CENTER);
        display.getChildren().add(gameoverScreen);
        imageLoader.requestFocus();
        imageLoader.setOnKeyPressed(e ->{
            if(e.getCode() == KeyCode.ENTER){
                reset();
            }
        });
    }

    public void winScreen(){
        resetTimer();
        ImageView imageLoader = new ImageView();
        imageLoader.setImage(this.image.getVictory());

        HBox winScreen = new HBox(imageLoader);
        winScreen.setAlignment(Pos.CENTER);
        display.getChildren().add(winScreen);
        imageLoader.requestFocus();
        imageLoader.setOnKeyPressed(e ->{
            if(e.getCode() == KeyCode.ENTER){
                reset();
            }
        });
    }

    public boolean didWin() {
        for(int x = 0; x < rows; x++){
            for(int y = 0; y < cols; y++){
                Cell cell = cells.get(x).get(y);
                if(cell.isBomb()){
                    if(!cell.isFlagged()){
                        return false;
                    }
                }
                else{
                    if(!cell.isRevealed()){
                        return false;
                    }
                    if(cell.isFlagged()){
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public int getNearbyMines(int row, int column) {
        List<Cell> checkMines = getAdjacentCells(row, column);
        int mines = 0;
        for(Cell cell : checkMines){
            if(cell.isBomb()){
                mines ++;
            }
        }
        return mines;
    }

    public void generateMines(int row, int column) {
        int generate = bombsAmount;
        int failedAttempt = 0;
        while(generate > 0 && failedAttempt < 80){
            int x = rand.nextInt(rows);
            int y = rand.nextInt(cols);
            if(x >= row -1 && x <= row +1)        {
                if(y >= column -1 && y <= column +1)  {continue;}
            }
            Cell cell = cells.get(x).get(y);
            if(!cell.isBomb()){
                cell.setBomb(true);
                generate --;
                failedAttempt = 0;
            }else {failedAttempt ++;}
        }
        if(generate > 0){
            System.out.println("Failed to generate all the expected bombs.");
            bombsAmount -= generate;
        }
        System.out.println("Succesfully generated " + bombsAmount + " bombs!");
    }
}
