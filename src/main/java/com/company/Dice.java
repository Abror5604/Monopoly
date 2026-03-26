package com.company;
import java.util.Random;

public class Dice {
    private Random random;
    private int die1;
    private int die2;

    public Dice() {
        random = new Random();
    }

    public int roll() {
        die1 = random.nextInt(6) + 1;
        die2 = random.nextInt(6) + 1;
        System.out.println("🎲 Rolled: " + die1 + " + " + die2 + " = " + getTotal());
        return getTotal();
    }

    public int getTotal() {
        return die1 + die2;
    }

    public boolean isDoubles() {
        return die1 == die2;
    }

    public int getDie1() { return die1; }
    public int getDie2() { return die2; }
}
