package com;

import java.io.Serializable;

public class Player implements Serializable
{
    private final String name;
    private int money = 1500, location = 0, doubleRolls = 0;
    private boolean inJail = false;

    public Player(String name)
    {
        this.name = name;
    }

    public String getName() {return name;}
    public int getMoney() {return money;}
    public int getLocation() {return location;}
    public boolean isInJail() {return inJail;}
    public int getDoubleRolls() {return doubleRolls;}

    public void getPayed(int money) {this.money += money;}
    public void pay(int money) {this.money -= money;}
    public boolean isBankrupt() {return (money <= 0);}

    public void setLocation(int location)
    {
        this.location = location;
        if (this.location == 30)
        {
            inJail = true;
        }
    }

    public void move(int steps, int boardSize) {location = ((location + steps) % boardSize);}

    public void setInJail(boolean inJail) {this.inJail = inJail;}

    public void resetDoubles() { doubleRolls = 0; }
    public void incrementDoubles() { doubleRolls++; }

    @Override
    public String toString()
    {
        return "Player: " + name;
    }

    public boolean ownsFullSet(String colorSet, Board board)
    {
        if (colorSet == null || colorSet.equals("None")) return false;

        int totalInSet = 0;
        int ownedInSet = 0;

        for (Property prop : board.getProperties())
        {
            if (prop.getColorSet().equals(colorSet))
            {
                totalInSet++;
                if (prop.getOwner() != null && prop.getOwner().equals(this))
                {
                    ownedInSet++;
                }
            }
        }

        return (totalInSet > 0) && (totalInSet == ownedInSet);
    }

}
