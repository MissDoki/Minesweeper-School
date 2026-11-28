package com.elizabeth.Data;
import javafx.scene.image.Image;

public class Images {
    private final Image background = new Image(getClass().getResourceAsStream("/Background/gamebackground.png"));
    private final Image gameover = new Image(getClass().getResourceAsStream("/Background/gameover.png"));
    private final Image victory = new Image(getClass().getResourceAsStream("/Background/victory.png"));
    private final Image button = new Image(getClass().getResourceAsStream("/Icons/Button.png"));
    private final Image buttonFlag = new Image(getClass().getResourceAsStream("/Icons/ButtonFlag.png"));
    private final Image baseButton = new Image(getClass().getResourceAsStream("/Icons/ButtonBase.png"));
    private final Image baseBomb = new Image(getClass().getResourceAsStream("/Icons/ButtonBomb.png"));

    public Image getBackground()              {return background;}
    public Image getButton()                  {return button;}
    public Image getButtonFlag()              {return buttonFlag;}
    public Image getBaseButton()              {return baseButton;}
    public Image getBaseBomb()                {return baseBomb;}
    public Image getGameOver()                {return gameover;}
    public Image getVictory()                 {return victory;}
}
