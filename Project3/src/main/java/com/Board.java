package com;

import java.io.Serializable;
import java.util.*;

public class Board implements Serializable
{
    public static final int BOARD_SIZE = 40;
    public static final int NUM_PROPERTIES = 30;
    public static final int DECK_SIZE = 2;
    private final Random rand = new Random();

    private int currentTurnIndex = 0;

    private Player[] players;
    private final Property[] properties = new Property[BOARD_SIZE];
    private final Card[] chanceDeck = new Card[DECK_SIZE];
    private final Card[] chestDeck = new Card[DECK_SIZE];

    public Board(Player[] players)
    {
        this.players = players;

        int prop = 0, space = 0;
        String color = "";
        while (prop < NUM_PROPERTIES)
        {
            if (space != 0 && space != 10 && space != 20 && space != 30 && space != 7 && space != 22 && space != 36
                && space != 2 && space != 17 && space != 33)
            {
                if (space < 10) color = "red";
                else if (space < 20) color = "orange";
                else if (space < 30) color = "yellow";
                else if (space < 40) color = "brown";

                properties[space] = new Property(("Property " + (prop+1)), (100 + 10*prop), (20 + 5*prop), color);
                prop++;
            }

            space++;
        }
        properties[0] = new Property("GO", 0, 0, "none");
        properties[10] = new Property("Just Visiting", 0, 0, "none");
        properties[20] = new Property("Free Parking", 0, 0, "none");
        properties[30] = new Property("Go To Jail", 0, 0, "none");

        properties[7] = new Property("Chance", 0, 0, "none");
        properties[22] = new Property("Chance", 0, 0, "none");
        properties[36] = new Property("Chance", 0, 0, "none");

        properties[2] = new Property("Community Chest", 0, 0, "none");
        properties[17] = new Property("Community Chest", 0, 0, "none");
        properties[33] = new Property("Community Chest", 0, 0, "none");

        chanceDeck[0] = new Card("Advance to GO.", 0);
        chanceDeck[1] = new Card("Go to Jail.", 30);

        chestDeck[0] = new Card("You get $45.", 45);
        chestDeck[1] = new Card("You pay $50.", -50);

    }

    public int getCurrentTurnIndex()
    {
        if (players.length == 1)
        {
            return 0;
        }

        return currentTurnIndex;
    }

    public void advanceTurn()
    {
        if (players.length == 1) return;
        currentTurnIndex = (currentTurnIndex + 1) % players.length;
    }

    public Property[] getProperties() {return properties;}
    public Player[] getPlayers() {return players;}

    public boolean playerCanBuildHouse(Player p, Property prop) {return prop.canBuildHouse(p, this);}

    public boolean playerCanBuildHotel(Player p, Property prop) {return prop.canBuildHotel(p, this);}

    public void purchaseProperty(Player p, Property prop)
    {
        prop.setOwner(p);
        p.pay(prop.getPrice());
    }

    public void removeBankruptPlayer(Player p)
    {
        for (Property prop : properties)
        {
            if (prop.getOwner() == p)
            {
                prop.setOwner(null);
            }
        }

        Player[] newPlayers = new Player[players.length - 1];
        int i = 0;
        for (Player player : players)
        {
            if(!player.equals(p))
            {
                newPlayers[i] = player;
                i++;
            }
        }
        players = newPlayers;
    }

    public String drawChance(Player p)
    {
        int cardNum = rand.nextInt(2);
        p.setLocation(chanceDeck[cardNum].getValue());
        return chanceDeck[cardNum].getDescription();
    }

    public String drawChest(Player p)
    {
        int chestNum = rand.nextInt(2);
        p.getPayed(chestDeck[chestNum].getValue());
        return chestDeck[chestNum].getDescription();
    }

}
