package com.company;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Board {
    public static final int BOARD_SIZE = 40;
    private List<Property> tiles;

    public Board() {
        tiles = new ArrayList<>();
        setupBoard();
    }

    private void setupBoard() {
        tiles.add(new Property("GO",               0,   0,  0,   0,  "none",   "special"));
        tiles.add(new Property("New York",         60,   2, 10,  30,  "brown",  "property"));
        tiles.add(new Property("Community Chest",   0,   0,  0,   0,  "none",   "special"));
        tiles.add(new Property("São Paulo",         60,   4, 20,  40,  "brown",  "property"));
        tiles.add(new Property("Income Tax",         0, 200,  0,   0,  "none",   "tax"));
        tiles.add(new Property("Railroad West",   200,  25,  0,   0,  "none",   "railroad"));
        tiles.add(new Property("Paris",           100,   6, 30,  90,  "light",  "property"));
        tiles.add(new Property("Chance",            0,   0,  0,   0,  "none",   "special"));
        tiles.add(new Property("Rome",            100,   6, 30,  90,  "light",  "property"));
        tiles.add(new Property("Berlin",          120,   8, 40, 100,  "light",  "property"));
        tiles.add(new Property("Visiting Jail",     0,   0,  0,   0,  "none",   "special"));
        tiles.add(new Property("Tokyo",           140,  10, 50, 150,  "pink",   "property"));
        tiles.add(new Property("Electric Co.",    150,   0,  0,   0,  "none",   "utility"));
        tiles.add(new Property("Madrid",          140,  10, 50, 150,  "pink",   "property"));
        tiles.add(new Property("Sydney",          160,  12, 60, 180,  "pink",   "property"));
        tiles.add(new Property("Railroad North",  200,  25,  0,   0,  "none",   "railroad"));
        tiles.add(new Property("Dubai",           180,  14, 70, 200,  "orange", "property"));
        tiles.add(new Property("Community Chest",   0,   0,  0,   0,  "none",   "special"));
        tiles.add(new Property("Singapore",       180,  14, 70, 200,  "orange", "property"));
        tiles.add(new Property("Toronto",         200,  16, 80, 220,  "orange", "property"));
        tiles.add(new Property("Free Parking",      0,   0,  0,   0,  "none",   "special"));
        tiles.add(new Property("London",          220,  18, 90, 250,  "red",    "property"));
        tiles.add(new Property("Chance",            0,   0,  0,   0,  "none",   "special"));
        tiles.add(new Property("Moscow",          220,  18, 90, 250,  "red",    "property"));
        tiles.add(new Property("Beijing",         240,  20,100, 300,  "red",    "property"));
        tiles.add(new Property("Railroad East",   200,  25,  0,   0,  "none",   "railroad"));
        tiles.add(new Property("Mumbai",          260,  22,110, 330,  "yellow", "property"));
        tiles.add(new Property("Cairo",           260,  22,110, 330,  "yellow", "property"));
        tiles.add(new Property("Water Works",     150,   0,  0,   0,  "none",   "utility"));
        tiles.add(new Property("Mexico City",     280,  24,120, 360,  "yellow", "property"));
        tiles.add(new Property("Go To Jail",        0,   0,  0,   0,  "none",   "special"));
        tiles.add(new Property("Chicago",         300,  26,130, 390,  "green",  "property"));
        tiles.add(new Property("Lagos",           300,  26,130, 390,  "green",  "property"));
        tiles.add(new Property("Community Chest",   0,   0,  0,   0,  "none",   "special"));
        tiles.add(new Property("Bangkok",         320,  28,150, 450,  "green",  "property"));
        tiles.add(new Property("Railroad South",  200,  25,  0,   0,  "none",   "railroad"));
        tiles.add(new Property("Chance",            0,   0,  0,   0,  "none",   "special"));
        tiles.add(new Property("Los Angeles",     350,  35,175, 500,  "blue",   "property"));
        tiles.add(new Property("Luxury Tax",        0, 100,  0,   0,  "none",   "tax"));
        tiles.add(new Property("Hong Kong",       400,  50,200, 600,  "blue",   "property"));
    }

    public Property getTile(int position) { return tiles.get(position); }
    public List<Property> getTiles() { return tiles; }

    public List<Property> getPropertiesByColor(String color) {
        return tiles.stream()
                .filter(p -> p.getColorGroup().equals(color) && p.getType().equals("property"))
                .collect(Collectors.toList());
    }
}
