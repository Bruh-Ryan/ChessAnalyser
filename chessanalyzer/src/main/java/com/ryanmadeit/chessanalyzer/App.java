package com.ryanmadeit.chessanalyzer;


import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {

    boolean system_works=true;
    String playerName ;
    int year;
    int month;
    String data;

    @Override
    public void start(Stage primaryStage) {
        // Create a root layout (e.g., StackPane)
        StackPane root = new StackPane();
        // Create a scene with the root and set dimensions
        Scene scene = new Scene(root, 800, 600);

        VBox inputFieldBox = new VBox(20);

        TextField username = new TextField();
        username.setPromptText("type user name here");
        
        TextField yearTime = new TextField();
        yearTime.setPromptText("enter"+"eg:"+"(2000)");

        TextField monthTime = new TextField();
        monthTime.setPromptText("eg. 08");

        Button button = new Button("click!");
        inputFieldBox.getChildren().addAll(username,yearTime,monthTime,button);
        root.getChildren().add(inputFieldBox);
        
        
        
        //events:
        button.setOnMousePressed(eh->{
             Networks net = new Networks();
        int status_code=net.getResponse();
        playerName= username.getText();
        year = Integer.parseInt(yearTime.getText());
        month=Integer.parseInt(monthTime.getText());
        if(status_code==0){
            System.out.println("Connected!");
            system_works=true;

        }
        else{
            System.out.println("System Faliure");
            system_works=false;
        }
        //data::::::::::::::::::
        // 1️⃣ Get the moves (PGN) for the player
        String Moves_Data =net.getMoves(playerName, year, month);
         // 2️⃣ Prepare a safe prompt for ChatGPT
        String safePrompt = Moves_Data.replace("\"", "\\\"");
         // 3️⃣ Send PGN/moves to ChatGPT via botAnalyser
        String analysis = net.botAnalyser(safePrompt);// this returns ChatGPT's response
        System.out.println(analysis);// print analysis for now
    
        //::::::::::::::::::::::::::::::::::::
        // Pane output_box = new Pane();
        HBox printBox = new HBox();
        Label opText = new Label();
        opText.setText(Moves_Data);
        printBox.getChildren().add(opText);
        printBox.setAlignment(Pos.BOTTOM_CENTER);
        root.getChildren().add(printBox);
        
        });
        
        
        // Set the scene on the stage and show it
        primaryStage.setTitle("Chess Analyzer");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
