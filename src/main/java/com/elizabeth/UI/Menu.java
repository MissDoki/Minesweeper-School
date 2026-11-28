package com.elizabeth.UI;

import com.elizabeth.Data.GameBoard;
import com.elizabeth.Data.Images;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class Menu extends Application {
    @Override
    public void start(Stage stage) {
        GameBoard game = new GameBoard();
        Images image = new Images();
        ImageView background = new ImageView(image.getBackground());
        StackPane behind = new StackPane(background);
        BorderPane space = new BorderPane(game.init());

        behind.getChildren().add(space);
        stage.setResizable(false);
        stage.setTitle("Minesweeper");
        stage.setScene(new Scene(behind, 687, 600));
        stage.show();
    }
}
