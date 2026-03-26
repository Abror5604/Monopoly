package com.company;
import java.util.ArrayList;
import java.util.List;

public class Player {
    private String name;
    private int balance;
    private int position;
    private boolean inJail;
    private int jailTurns;
    private boolean isBankrupt;
    private List<Property> properties;
    private String color; // hex color e.g. "#e74c3c"

    public Player(String name, String color) {
        this.name = name;
        this.color = color;
        this.balance = 1500;
        this.position = 0;
        this.inJail = false;
        this.jailTurns = 0;
        this.isBankrupt = false;
        this.properties = new ArrayList<>();
    }

    public void move(int steps) {
        int newPosition = (position + steps) % Board.BOARD_SIZE;
        if (newPosition < position && !inJail) {
            balance += 200;
            System.out.println(name + " passed GO and collected $200!");
        }
        position = newPosition;
    }

    public void goToJail() {
        position = 10;
        inJail = true;
        jailTurns = 0;
        System.out.println(name + " is sent to Jail!");
    }

    public boolean pay(int amount) {
        if (balance >= amount) { balance -= amount; return true; }
        return false;
    }

    public void receive(int amount) { balance += amount; }

    public void buyProperty(Property property) {
        if (pay(property.getPrice())) {
            property.setOwner(this);
            properties.add(property);
        }
    }

    public void declareBankruptcy() {
        isBankrupt = true;
        for (Property p : properties) p.setOwner(null);
        properties.clear();
        System.out.println(name + " has gone bankrupt!");
    }

    // Transfer a specific owned property to another player (used by deal system)
    public boolean transferProperty(Property property, Player recipient) {
        if (!properties.contains(property)) return false;
        properties.remove(property);
        property.setOwner(recipient);
        recipient.getProperties().add(property);
        return true;
    }

    public boolean ownsAllInGroup(String colorGroup, Board board) {
        List<Property> groupProps = board.getPropertiesByColor(colorGroup);
        for (Property p : groupProps) {
            if (p.getOwner() != this) return false;
        }
        return true;
    }

    public String getName()               { return name; }
    public int getBalance()               { return balance; }
    public int getPosition()              { return position; }
    public void setPosition(int p)        { this.position = p; }
    public boolean isInJail()             { return inJail; }
    public void setInJail(boolean v)      { this.inJail = v; }
    public int getJailTurns()             { return jailTurns; }
    public void setJailTurns(int v)       { this.jailTurns = v; }
    public boolean isBankrupt()           { return isBankrupt; }
    public List<Property> getProperties() { return properties; }
    public String getColor()              { return color; }

    @Override
    public String toString() {
        return String.format("[%s] %s | $%d | pos:%d", color, name, balance, position);
    }
}
