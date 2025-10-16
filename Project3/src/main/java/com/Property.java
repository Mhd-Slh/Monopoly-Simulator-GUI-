package com;

import java.io.Serializable;

public class Property implements Serializable
{
    private final String name;
    Player owner = null;
    private final int price;
    private final int rent;
    private final String colorSet;
    private int houses = 0;
    private boolean hotel = false;
    public static final int housePrice = 50;
    public static final int hotelPrice = 100;

    public Property(String name, int purchasePrice, int rentPrice, String colorSet)
    {
        this.name = name;
        this.price = purchasePrice;
        this.rent = rentPrice;
        this.colorSet =  colorSet;
    }

    public String getName() {return name;}
    public int getPrice() {return price;}
    public Player getOwner() {return owner;}
    public void setOwner(Player owner) {this.owner = owner;}
    public boolean isOwned() {return owner != null;}

    public String getColorSet() {return colorSet;}
    public int getHouses() {return houses;}
    public boolean hasHotel() {return hotel;}

    public boolean canBuildHouse(Player p, Board b) {return ((!hotel && houses < 4)) && (p.ownsFullSet(colorSet, b));}
    public boolean canBuildHotel(Player p, Board b) {return ((!hotel && houses == 4)) && (p.ownsFullSet(colorSet, b));}

    public void buildHouse(Player p, Board b)
    {
        if (!canBuildHouse(p, b)) throw new IllegalStateException("Cannot build house");
        houses++;
        p.pay(housePrice);
    }

    public void buildHotel(Player p, Board b)
    {
        if (!canBuildHotel(p, b)) throw new IllegalStateException("Cannot build hotel");
        houses = 0;
        hotel = true;
        p.pay(hotelPrice);
    }

    public int getRent(Board b) {
        if (hotel) return rent * 5;
        if (houses > 0) return rent * (1 + houses);
        if (owner != null && owner.ownsFullSet(colorSet, b)) return rent * 2;
        return rent;
    }

}
