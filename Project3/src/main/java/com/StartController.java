package com;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

public class StartController
{
    @FXML private Spinner<Integer> playerCountSpinner;
    @FXML private VBox namesBox;
    @FXML private Label messageLabel;

    private static final String SAVE_FILE = "monopoly_GUI_save.dat";

    @FXML
    public void initialize()
    {
        playerCountSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(2,8,2));
        playerCountSpinner.valueProperty().addListener((obs, oldV, newV) -> rebuildNameFields(newV));
        rebuildNameFields(2);
    }

    private void rebuildNameFields(int n)
    {
        namesBox.getChildren().clear();

        for (int i = 0; i < n; i++)
        {
            TextField tf = new TextField();
            tf.setPromptText("Player " + (i+1) + " name");
            namesBox.getChildren().add(tf);
        }
    }

    @FXML
    private void onNewGame()
    {
        int n = playerCountSpinner.getValue();
        Player[] players = new Player[n];

        for (int i = 0; i < n; i++)
        {
            TextField tf = (TextField) namesBox.getChildren().get(i);
            String name = tf.getText();
            if (name == null || name.trim().isEmpty())
            {
                messageLabel.setText("All players must have names.");
                return;
            }

            players[i] = new Player(name.trim());
        }
        Board board = new Board(players);
        openGame(board);
    }

    @FXML
    private void onLoadGame()
    {
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(Paths.get(SAVE_FILE))))
        {
            Board board = (Board) in.readObject();
            openGame(board);
        } catch (Exception e)
        {
            messageLabel.setText("Failed to load save: " + e.getMessage());
        }
    }

    private void openGame(Board board)
    {
        try
        {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/game.fxml"));
            Scene scene = new Scene(loader.load());
            GameController ctrl = loader.getController();
            ctrl.setBoard(board);
            Stage stage = (Stage) playerCountSpinner.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Monopoly Lite GUI - Play");
        } catch (IOException e)
        {
            e.printStackTrace();
            messageLabel.setText("Failed to open game screen.");
        }
    }
}
