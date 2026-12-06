package org.example;

public class Score {

    private int score = 100;

    public Score(){ }

    public void decreaseScore(){
        score-=1;
    }

    public void increaseScore(){
        score+=10;
    }
}
