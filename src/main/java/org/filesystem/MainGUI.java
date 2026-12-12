package org.filesystem;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class MainGUI extends Application {
    private FileSystem fs = new FileSystem();
    private TreeView<String> directoryTree = new TreeView<>();
    private GridPane memoryGrid = new GridPane();
    private TextArea terminalLog = new TextArea();
    private TextField commandInput = new TextField();
    private Label currentPathLabel = new Label(); // Label baraye namayesh moghei-at (Requirement 3)

    private Rectangle[][] cellRectangles = new Rectangle[128][128];

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("MiniOS - Dashboard (Powered by A4)");

        // 1. Panel posheh ha (Samt-e-Chap)
        VBox leftPanel = new VBox(10);
        leftPanel.setPadding(new Insets(15));
        leftPanel.setPrefWidth(300);
        leftPanel.setStyle("-fx-background-color: #1e1e24; -fx-border-color: #33333c; -fx-border-width: 0 1 0 0;");

        Label treeLabel = new Label("📁 FILE SYSTEM TREE");
        treeLabel.setStyle("-fx-text-fill: #00adb5; -fx-font-weight: bold; -fx-font-size: 14px;");

        // Dynamic design baraye neshon dadan moghei-at
        currentPathLabel.setStyle("-fx-text-fill: #ffaa00; -fx-font-weight: bold; -fx-font-family: 'Courier New'; -fx-padding: 5 0 5 0;");

        directoryTree.setStyle("-fx-background-color: #111116; -fx-control-inner-background: #111116;");
        leftPanel.getChildren().addAll(treeLabel, currentPathLabel, directoryTree);
        VBox.setVgrow(directoryTree, Priority.ALWAYS);

        // 2. Matrix e Hafzeh (Vasat)
        VBox rightPanel = new VBox(10);
        rightPanel.setPadding(new Insets(15));
        rightPanel.setStyle("-fx-background-color: #16161a;");

        Label gridLabel = new Label("📟 IN-RAM (128x128)");
        gridLabel.setStyle("-fx-text-fill: #00adb5; -fx-font-weight: bold; -fx-font-size: 14px;");

        memoryGrid.setHgap(1);
        memoryGrid.setVgap(1);
        memoryGrid.setPadding(new Insets(5));
        memoryGrid.setStyle("-fx-background-color: #22252a; -fx-background-radius: 5;");

        for (int i = 0; i < 128; i++) {
            for (int j = 0; j < 128; j++) {
                Rectangle rect = new Rectangle(4, 4);
                rect.setFill(Color.web("#393e46"));
                cellRectangles[i][j] = rect;
                memoryGrid.add(rect, j, i);
            }
        }

        ScrollPane gridScroll = new ScrollPane(memoryGrid);
        gridScroll.setFitToWidth(true);
        gridScroll.setStyle("-fx-background: #16161a; -fx-border-color: transparent;");
        rightPanel.getChildren().addAll(gridLabel, gridScroll);

        // 3. Console va vorodi dastoorat (Pain)
        VBox bottomPanel = new VBox(10);
        bottomPanel.setPadding(new Insets(15));
        bottomPanel.setStyle("-fx-background-color: #111116; -fx-border-color: #33333c; -fx-border-width: 1 0 0 0;");

        terminalLog.setEditable(false);
        terminalLog.setPrefHeight(150);
        terminalLog.setStyle("-fx-control-inner-background: #07070a; -fx-text-fill: #a6e22e; -fx-font-family: 'Courier New';");
        terminalLog.appendText("MiniOS Creative Shell v2.0.0 Initialized.\nAll 15 advanced commands linked perfectly!\nType commands below...\n");

        HBox inputRow = new HBox(10);
        commandInput.setPromptText("Enter command (mkdir, mkfile, cd, rm, write, read, size, find, print, printjob, undo, biggest, smallest)...");
        commandInput.setStyle("-fx-background-color: #222831; -fx-text-fill: #ffffff; -fx-border-color: #393e46; -fx-border-radius: 3; -fx-background-radius: 3;");
        HBox.setHgrow(commandInput, Priority.ALWAYS);

        Button executeBtn = new Button("RUN");
        executeBtn.setStyle("-fx-background-color: #00adb5; -fx-text-fill: #ffffff; -fx-font-weight: bold; -fx-cursor: hand;");

        inputRow.getChildren().addAll(commandInput, executeBtn);
        bottomPanel.getChildren().addAll(terminalLog, inputRow);

        BorderPane rootLayout = new BorderPane();
        rootLayout.setLeft(leftPanel);
        rootLayout.setCenter(rightPanel);
        rootLayout.setBottom(bottomPanel);

        commandInput.setOnAction(e -> processCommand());
        executeBtn.setOnAction(e -> processCommand());

        updateUI();
        Scene scene = new Scene(rootLayout, 1150, 760);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void processCommand() {
        String line = commandInput.getText().trim();
        if (line.isEmpty()) return;

        terminalLog.appendText("> " + line + "\n");
        commandInput.clear();

        // Parse advanced logic for data input with space
        String[] parts = line.split("\\s+", 3);
        String cmd = parts[0];
        String result = "";

        try {
            switch (cmd) {
                case "mkfs": result = fs.mkfs(); break;
                case "mkdir": result = parts.length > 1 ? fs.mkdir(parts[1]) : "ERR: missing folder name"; break;
                case "ls": result = fs.ls(); break;
                case "cd": result = parts.length > 1 ? fs.cd(parts[1]) : "ERR: missing path"; break;
                case "mkfile": result = parts.length > 2 ? fs.mkfile(parts[1], Integer.parseInt(parts[2])) : "ERR: usage: mkfile [name] [size]"; break;
                case "rm": result = parts.length > 1 ? fs.rm(parts[1]) : "ERR: missing target name"; break;
                case "write": result = parts.length > 2 ? fs.write(parts[1], parts[2]) : "ERR: usage: write [file] [content]"; break;
                case "read": result = parts.length > 1 ? fs.read(parts[1]) : "ERR: missing file name"; break;
                case "size": result = parts.length > 1 ? fs.size(parts[1]) : "ERR: missing file name"; break;
                case "find": result = parts.length > 1 ? fs.find(parts[1]) : "ERR: missing name to find"; break;
                case "print": result = parts.length > 1 ? fs.print(parts[1]) : "ERR: missing file name"; break;
                case "printjob": result = fs.printjob(); break;
                case "undo": result = fs.undo(); break;
                case "biggest": result = fs.biggest(); break;
                case "smallest": result = fs.smallest(); break;
                default: result = "ERR: unknown command";
            }
            terminalLog.appendText(result + "\n");
        } catch (Exception ex) {
            terminalLog.appendText("ERR: " + ex.getMessage() + "\n");
        }

        updateUI();
    }

    private void updateUI() {
        // 1. Up-to-date kardane label e "Kojayeem" (Samt e chap)
        currentPathLabel.setText("📍 PWD: " + fs.getCurrentPath());

        // 2. Update derakht e file ha
        TreeItem<String> rootItem = new TreeItem<>("/");
        rootItem.setExpanded(true);
        buildTree(fs.root, rootItem);
        directoryTree.setRoot(rootItem);

        // 3. Rang-amizi dynamic block haye ram (Requirement 2 - Har file yek rang)
        String[][] currentGrid = fs.storage.getGrid();
        for (int i = 0; i < 128; i++) {
            for (int j = 0; j < 128; j++) {
                String fileId = currentGrid[i][j];
                if (fileId != null) {
                    // Algorithm-e khallaghane baraye tabdil hash name file be rang haye vivid va ziba
                    int hash = fileId.hashCode();
                    int r = Math.abs((hash * 31) % 180) + 75;  // range 75-255 baraye dark nashodan
                    int g = Math.abs((hash * 73) % 180) + 75;
                    int b = Math.abs((hash * 139) % 180) + 75;
                    cellRectangles[i][j].setFill(Color.rgb(r, g, b));
                } else {
                    cellRectangles[i][j].setFill(Color.web("#393e46")); // Khakestari baraye block khali
                }
            }
        }
    }

    private void buildTree(Item currentItem, TreeItem<String> visualNode) {
        if (currentItem == null || !currentItem.isDir) return;

        NodeList.ListNode childNode = currentItem.children.getHead();
        while (childNode != null) {
            Item item = childNode.data;
            String displayName = item.name + (item.isDir ? " /" : " (" + item.size + "B)");
            TreeItem<String> childVisual = new TreeItem<>(displayName);
            childVisual.setExpanded(true);
            visualNode.getChildren().add(childVisual);

            if (item.isDir) {
                buildTree(item, childVisual);
            }
            childNode = childNode.next;
        }
    }
}