package com.elizabeth.Data;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;

public class Cell {
    private ImageView image;
    private Button button;
    private boolean revealed = false;
    private boolean flagged = false;
    private boolean bomb = false;
    private final int positionX;
    private final int positionY;

    public Cell(int row, int column){
        this.positionX = row;
        this.positionY = column;
    }

    public void setRevealed(boolean revealed){
        this.revealed = revealed;
    }
    public void setFlagged(boolean flagged){
        this.flagged = flagged;
    }
    public void setBomb(boolean bomb){
        this.bomb = bomb;
    }

    public boolean isRevealed()        {return revealed;}
    public boolean isFlagged()         {return flagged;}
    public boolean isBomb()            {return bomb;}
    public int getRow()                {return positionX;}
    public int getColumn()             {return positionY;}
    public ImageView getImageView()    {return image;}
    public Button getButton()          {return button;}

    public void setUI(ImageView image, Button button){
        this.image = image;
        this.button = button;
    }
}
