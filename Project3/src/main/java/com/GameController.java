package com;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.Random;

public class GameController
{
    @FXML ListView<Player> playersList;
    @FXML TextArea spaceDetails;
    @FXML Label turnLabel;
    @FXML Button rollButton;
    @FXML Button endTurnButton;
    @FXML Label rollLabel;
    @FXML Label locationLabel;
    @FXML Label statusLabel;
    @FXML Label purchaseLabel;
    @FXML Button buyButton;
    @FXML Button buildHouseButton;
    @FXML Button buildHotelButton;

    private Board board;
    private final Random rand = new Random();
    private static final String SAVE_FILE = "monopoly_GUI_save.dat";

    public void setBoard(Board board)
    {
        this.board = board;
        refreshAll();
    }

    private void refreshAll()
    {
        Player[] players = board.getPlayers();
        playersList.getItems().setAll(players);
        Player p = players[board.getCurrentTurnIndex()];
        setTurnLabel(p);
        rollLabel.setText("");
        locationLabel.setText("");
        statusLabel.setText("");
        purchaseLabel.setText("");
        buyButton.setDisable(true);
        buildHouseButton.setDisable(true);
        buildHotelButton.setDisable(true);
    }

    @FXML
    private void onRollDice()
    {
        refreshAll();

        Player p = currentPlayer();
        if (p == null) return;

        if (p.isInJail())
        {
            p.setInJail(false);
            p.pay(50);
            p.setLocation(0);
            setTurnLabel(p);
            rollLabel.setText(p.getName() + " paid $50 to get out of jail.");
            rollButton.setDisable(true);

            if (p.isBankrupt()) board.removeBankruptPlayer(p);

            return;
        }

        int die1 = rand.nextInt(6) + 1;
        int die2 = rand.nextInt(6) + 1;
        int roll = die1 + die2;
        rollLabel.setText(p.getName() + " rolled a " + die1 + " and a " + die2 + ". Steps: " + roll);

        if (die1 == die2)
        {
            p.incrementDoubles();
            rollButton.setDisable(false);
        }
        else
        {
            p.resetDoubles();
            rollButton.setDisable(true);
        }

        if (p.getDoubleRolls() > 2)
        {
            rollLabel.setText(rollLabel.getText() + "\n" + p.getName() +
                                " rolled doubles " + p.getDoubleRolls() + " times and is now in jail.");
            p.setInJail(true);
            p.resetDoubles();
            p.setLocation(30);
            setTurnLabel(p);
            rollButton.setDisable(true);
            return;
        }

        int pOldLocation = p.getLocation();
        p.move(roll, Board.BOARD_SIZE);
        setTurnLabel(p);
        if (pOldLocation > p.getLocation())
        {
            locationLabel.setText(p.getName() + " passed GO and got $200.");
            p.getPayed(200);
            setTurnLabel(p);
        }

        Property landed = board.getProperties()[p.getLocation()];
        locationLabel.setText(p.getName() + " landed on " + landed.getName() + ". Space: " + p.getLocation() + ".");
        setTurnLabel(p);

        setSpaceDetails(landed);

        if (p.getLocation() == 30)
        {
            locationLabel.setText(p.getName() + " is now in jail.");
            p.setInJail(true);
            p.resetDoubles();
            rollButton.setDisable(true);
            return;
        }

        if (p.getLocation() == 0 || p.getLocation() == 10 || p.getLocation() == 20)
        {
            locationLabel.setText(locationLabel.getText() + "\nLanded on a non-buyable space.");
            buyButton.setDisable(true);
            buildHouseButton.setDisable(true);
            buildHotelButton.setDisable(true);
            return;
        }

        if (p.getLocation() == 7 || p.getLocation() == 22 || p.getLocation() == 36)
        {
            buyButton.setDisable(true);
            buildHouseButton.setDisable(true);
            buildHotelButton.setDisable(true);

            statusLabel.setText(board.drawChance(p));
            setTurnLabel(p);
            return;
        }

        if (p.getLocation() == 2 || p.getLocation() == 17 || p.getLocation() == 33)
        {
            buyButton.setDisable(true);
            buildHouseButton.setDisable(true);
            buildHotelButton.setDisable(true);

            statusLabel.setText(board.drawChest(p));
            setTurnLabel(p);

            if (p.isBankrupt())
            {
                statusLabel.setText(statusLabel.getText() + "\n" + p.getName() + " is now bankrupt.");
                board.removeBankruptPlayer(p);
            }

            setTurnLabel(p);

            return;
        }

        if (landed.isOwned() && !landed.getOwner().equals(p))
        {
            buyButton.setDisable(true);
            buildHouseButton.setDisable(true);
            buildHotelButton.setDisable(true);

            if(landed.getRent(board) > p.getMoney())
            {
                landed.getOwner().getPayed(p.getMoney());
                p.pay(landed.getRent(board));
                setTurnLabel(p);
                statusLabel.setText(p.getName() + " couldn't pay $" + landed.getRent(board) + " to " +
                        landed.getOwner().getName() + " for rent.");
                board.removeBankruptPlayer(p);
            }
            else
            {
                landed.getOwner().getPayed(landed.getRent(board));
                p.pay(landed.getRent(board));
                setTurnLabel(p);

                statusLabel.setText(p.getName() + " paid $" + landed.getRent(board) + " to " +
                                    landed.getOwner().getName() + " for rent.");
            }

        }
        else if (!landed.isOwned() && (landed.getPrice() < p.getMoney()))
        {
            buyButton.setDisable(false);
            buildHouseButton.setDisable(true);
            buildHotelButton.setDisable(true);
            statusLabel.setText("This property is available for $" + landed.getPrice());
        }
        else if (!landed.isOwned() && (landed.getPrice() > p.getMoney()))
        {
            buyButton.setDisable(true);
            buildHouseButton.setDisable(true);
            buildHotelButton.setDisable(true);
        }
        else
        {
            buyButton.setDisable(true);
            buildHouseButton.setDisable(!board.playerCanBuildHouse(p, landed));
            buildHotelButton.setDisable(!board.playerCanBuildHotel(p, landed));
        }

    }

    @FXML
    private void onBuyProperty() {
        Player p = currentPlayer();
        if (p == null) return;
        Property prop = board.getProperties()[p.getLocation()];
        board.purchaseProperty(p, prop);
        setSpaceDetails(prop);
        setTurnLabel(p);
        purchaseLabel.setText(p.getName() + " bought " + prop.getName() + " for $" + prop.getPrice());
        buyButton.setDisable(true);

        if (p.ownsFullSet(prop.getColorSet(), board) && p.getMoney() > Property.housePrice) {buildHouseButton.setDisable(false);}

    }

    @FXML
    private void onBuildHouse() {
        Player p = currentPlayer();
        if (p == null) return;
        Property prop = board.getProperties()[p.getLocation()];
        prop.buildHouse(p, board);
        setSpaceDetails(prop);
        setTurnLabel(p);
        purchaseLabel.setText("Built house on " + prop.getName() + " for $" + Property.housePrice);

        if (!prop.canBuildHouse(p, board) || (p.getMoney() < Property.housePrice)) {buildHouseButton.setDisable(true);}
        if (prop.canBuildHotel(p, board) && (p.getMoney() > Property.hotelPrice)) {buildHotelButton.setDisable(false);}

    }

    @FXML
    private void onBuildHotel() {
        Player p = currentPlayer();
        if (p == null) return;
        Property prop = board.getProperties()[p.getLocation()];
        prop.buildHotel(p, board);
        setSpaceDetails(prop);
        setTurnLabel(p);
        purchaseLabel.setText("Built hotel on " + prop.getName() + " for $" + Property.hotelPrice);

        buildHotelButton.setDisable(true);
    }

    @FXML
    private void onEndTurn()
    {
        Player p = currentPlayer();
        if (p == null) return;
        if (board.getPlayers().length <= 1)
        {
            rollButton.setDisable(true);
            endTurnButton.setDisable(true);
            buyButton.setDisable(true);
            buildHouseButton.setDisable(true);
            buildHotelButton.setDisable(true);
            board.advanceTurn();
            setTurnLabel(p);
            refreshAll();

            rollLabel.setText("Game Over. " + p.getName() + " has won.");
            return;

        }
        board.advanceTurn();
        buyButton.setDisable(true);
        buildHouseButton.setDisable(true);
        buildHotelButton.setDisable(true);
        refreshAll();
        rollButton.setDisable(false);
    }

    @FXML
    private void onSave()
    {
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(Paths.get(SAVE_FILE))))
        {
            out.writeObject(board);
            rollLabel.setText("Game saved.");
        }
        catch (IOException e)
        {
            rollLabel.setText("Save failed: " + e.getMessage());
        }
    }

    private Player currentPlayer()
    {
        Player[] players = board.getPlayers();
        if (players.length == 0) return null;
        return players[board.getCurrentTurnIndex()];
    }

    private void setSpaceDetails(Property prop)
    {
        spaceDetails.setText(prop.getName() + "\nOwner: " + (prop.getOwner() == null ? "None" :
                (prop.getOwner().getName() + "\nHouses: " + prop.getHouses() +
                        "\nHotel: " + (prop.hasHotel() ? "Yes" : "No"))));
    }

    private void setTurnLabel(Player p)
    {
        turnLabel.setText("Turn: " + p.getName() + " - $" + p.getMoney() + " - " +
                            board.getProperties()[p.getLocation()].getName());
    }

}
