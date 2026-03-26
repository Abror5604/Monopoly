package com.company;
public class Property {
    private String name;
    private int price;
    private int rent;
    private int houseRent;
    private int hotelRent;
    private String colorGroup;
    private Player owner;
    private int houses;
    private boolean hasHotel;
    private String type; // "property", "railroad", "utility", "tax", "special"

    public Property(String name, int price, int rent, int houseRent, int hotelRent, String colorGroup, String type) {
        this.name = name;
        this.price = price;
        this.rent = rent;
        this.houseRent = houseRent;
        this.hotelRent = hotelRent;
        this.colorGroup = colorGroup;
        this.type = type;
        this.owner = null;
        this.houses = 0;
        this.hasHotel = false;
    }

    public int calculateRent() {
        if (hasHotel) return hotelRent;
        if (houses > 0) return houseRent * houses;
        return rent;
    }

    public boolean isOwned() {
        return owner != null;
    }

    public boolean isBuyable() {
        return type.equals("property") || type.equals("railroad") || type.equals("utility");
    }

    // Getters and setters
    public String getName() { return name; }
    public int getPrice() { return price; }
    public int getRent() { return rent; }
    public String getColorGroup() { return colorGroup; }
    public String getType() { return type; }
    public Player getOwner() { return owner; }
    public void setOwner(Player owner) { this.owner = owner; }
    public int getHouses() { return houses; }
    public void setHouses(int houses) { this.houses = houses; }
    public boolean isHasHotel() { return hasHotel; }
    public void setHasHotel(boolean hasHotel) { this.hasHotel = hasHotel; }

    @Override
    public String toString() {
        String ownerName = (owner != null) ? owner.getName() : "No owner";
        return String.format("[%s | $%d | Rent: $%d | Owner: %s]", name, price, calculateRent(), ownerName);
    }
}
