/*
package com.example.xmljsonconverterfx;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class XmlJsonConverterFX extends Application {

    private TextArea inputArea;
    private TextArea outputArea;

    private ConverterWithoutAPI localConverter;
    private ConverterWithAPI apiConverter;

    private CheckBox useApiCheckBox;

    // URL de ton API Spring Boot
    private final String apiBaseUrl = "http://localhost:8080/api/convert";

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("XML ↔ JSON Converter");

        // Initialisation des convertisseurs
        localConverter = new ConverterWithoutAPI();
        apiConverter = new ConverterWithAPI(apiBaseUrl);

        // Layout
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(10));
        grid.setHgap(10);
        grid.setVgap(10);

        // Zones de texte
        inputArea = new TextArea();
        inputArea.setPromptText("Enter XML or JSON here");
        inputArea.setPrefHeight(200);

        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setPrefHeight(200);

        // Checkbox
        useApiCheckBox = new CheckBox("Use Spring Boot API");

        // Boutons
        Button xmlToJsonBtn = new Button("Convert XML → JSON");
        xmlToJsonBtn.setOnAction(e -> {
            if (useApiCheckBox.isSelected()) {
                convertViaApiXmlToJson();
            } else {
                convertLocalXmlToJson();
            }
        });

        Button jsonToXmlBtn = new Button("Convert JSON → XML");
        jsonToXmlBtn.setOnAction(e -> {
            if (useApiCheckBox.isSelected()) {
                convertViaApiJsonToXml();
            } else {
                convertLocalJsonToXml();
            }
        });

        // Placement
        grid.add(new Label("Input:"), 0, 0);
        grid.add(inputArea, 0, 1, 2, 1);
        grid.add(useApiCheckBox, 0, 2);
        grid.add(xmlToJsonBtn, 0, 3);
        grid.add(jsonToXmlBtn, 1, 3);
        grid.add(new Label("Output:"), 0, 4);
        grid.add(outputArea, 0, 5, 2, 1);

        Scene scene = new Scene(grid, 700, 550);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // =========================
    // LOCAL
    // =========================
    private void convertLocalXmlToJson() {
        try {
            outputArea.setText(localConverter.xmlToJson(inputArea.getText()));
        } catch (Exception e) {
            outputArea.setText("Erreur locale XML→JSON :\n" + e.getMessage());
        }
    }

    private void convertLocalJsonToXml() {
        try {
            outputArea.setText(localConverter.jsonToXml(inputArea.getText()));
        } catch (Exception e) {
            outputArea.setText("Erreur locale JSON→XML :\n" + e.getMessage());
        }
    }

    // =========================
    // API
    // =========================
    private void convertViaApiXmlToJson() {
        try {
            outputArea.setText(apiConverter.xmlToJson(inputArea.getText()));
        } catch (Exception e) {
            outputArea.setText("Erreur API XML→JSON :\n" + e.getMessage());
        }
    }

    private void convertViaApiJsonToXml() {
        try {
            outputArea.setText(apiConverter.jsonToXml(inputArea.getText()));
        } catch (Exception e) {
            outputArea.setText("Erreur API JSON→XML :\n" + e.getMessage());
        }
    }
}

*/





/*

package com.example.xmljsonconverterfx;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;

public class XmlJsonConverterFX extends Application {

    private TextArea inputArea;
    private TextArea outputArea;

    private ConverterWithoutAPI localConverter;
    private ConverterWithAPI apiConverter;

    private final String apiBaseUrl = "http://localhost:8080/api/convert";

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("XML ↔ JSON Converter");

        localConverter = new ConverterWithoutAPI();
        apiConverter = new ConverterWithAPI(apiBaseUrl);

        // ===== Input & Output Zones =====
        inputArea = new TextArea();
        inputArea.setPromptText("Enter XML or JSON here");
        inputArea.setPrefSize(450, 500);

        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setPrefSize(450, 500);

        VBox inputBox = new VBox(5, new Label("Input"), inputArea);
        VBox outputBox = new VBox(5, new Label("Output"), outputArea);

        HBox mainBox = new HBox(10, inputBox, outputBox);
        mainBox.setPadding(new Insets(10));

        // ===== Buttons =====
        Button openFileBtn = new Button("Open File");
        openFileBtn.setOnAction(e -> importFile(primaryStage));

        Button clearBtn = new Button("Clear");
        clearBtn.setOnAction(e -> {
            inputArea.clear();
            outputArea.clear();
        });

        Button downloadBtn = new Button("Download Output");
        downloadBtn.setOnAction(e -> saveOutput(primaryStage));

        Button localBtn = new Button("Convert Without API");
        localBtn.setOnAction(e -> convertLocal());

        Button apiBtn = new Button("Convert With API");
        apiBtn.setOnAction(e -> convertViaApi());

        HBox buttonBox = new HBox(10, openFileBtn, clearBtn, downloadBtn, localBtn, apiBtn);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(10));

        VBox root = new VBox(10, mainBox, buttonBox);

        Scene scene = new Scene(root, 950, 550);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // ===== Methods =====
    private void importFile(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select XML or JSON File");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("XML files", "*.xml"),
                new FileChooser.ExtensionFilter("JSON files", "*.json")
        );

        File selectedFile = fileChooser.showOpenDialog(stage);
        if (selectedFile != null) {
            try {
                String content = Files.readString(selectedFile.toPath());
                inputArea.setText(content);
            } catch (Exception e) {
                outputArea.setText("Erreur lors de l'import du fichier :\n" + e.getMessage());
            }
        }
    }

    private void saveOutput(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Output");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("XML files", "*.xml"),
                new FileChooser.ExtensionFilter("JSON files", "*.json")
        );
        File file = fileChooser.showSaveDialog(stage);
        if (file != null) {
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(outputArea.getText());
            } catch (Exception e) {
                outputArea.setText("Erreur lors de la sauvegarde :\n" + e.getMessage());
            }
        }
    }

    private void convertLocal() {
        String input = inputArea.getText();
        try {
            if (input.trim().startsWith("<")) { // XML → JSON
                outputArea.setText(localConverter.xmlToJson(input));
            } else { // JSON → XML
                outputArea.setText(localConverter.jsonToXml(input));
            }
        } catch (Exception e) {
            outputArea.setText("Erreur locale :\n" + e.getMessage());
        }
    }

    private void convertViaApi() {
        String input = inputArea.getText();
        try {
            if (input.trim().startsWith("<")) { // XML → JSON
                outputArea.setText(apiConverter.xmlToJson(input));
            } else { // JSON → XML
                outputArea.setText(apiConverter.jsonToXml(input));
            }
        } catch (Exception e) {
            outputArea.setText("Erreur API :\n" + e.getMessage());
        }
    }
}

*/
package com.example.xmljsonconverterfx;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.nio.file.Files;

public class XmlJsonConverterFX extends Application {

    private TextArea inputArea;
    private TextArea outputArea;

    private ConverterWithoutAPI localConverter;
    private ConverterWithAPI apiConverter;

    private CheckBox withApiCheck;
    private CheckBox withoutApiCheck;

    private final String apiBaseUrl = "http://localhost:8080/api/convert";

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {

        stage.setTitle("XML ↔ JSON Converter");

        localConverter = new ConverterWithoutAPI();
        apiConverter = new ConverterWithAPI(apiBaseUrl);

        
        Button xmlToJsonBtn = new Button("XML → JSON");
        Button jsonToXmlBtn = new Button("JSON → XML");

        withApiCheck = new CheckBox("With API");
        withoutApiCheck = new CheckBox("Without API");
        withoutApiCheck.setSelected(true);

        // Un seul choix possible
        withApiCheck.setOnAction(e -> withoutApiCheck.setSelected(!withApiCheck.isSelected()));
        withoutApiCheck.setOnAction(e -> withApiCheck.setSelected(!withoutApiCheck.isSelected()));

        xmlToJsonBtn.setOnAction(e -> convertXmlToJson());
        jsonToXmlBtn.setOnAction(e -> convertJsonToXml());

        HBox topLeftBox = new HBox(10,
                xmlToJsonBtn,
                jsonToXmlBtn,
                withApiCheck,
                withoutApiCheck
        );
        topLeftBox.setAlignment(Pos.CENTER_LEFT);
        topLeftBox.setPadding(new Insets(10));

        inputArea = new TextArea();
        inputArea.setPromptText("Enter XML or JSON here...");
        inputArea.setPrefSize(450, 500);

        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setPrefSize(450, 500);

        VBox inputBox = new VBox(5, new Label("Input"), inputArea);
        VBox outputBox = new VBox(5, new Label("Output"), outputArea);

        HBox centerBox = new HBox(10, inputBox, outputBox);
        centerBox.setPadding(new Insets(10));

        /* =========================
           BOTTOM BUTTONS
        ========================= */
        Button openBtn = new Button("Open File");
        Button clearBtn = new Button("Clear");
        Button downloadBtn = new Button("Download Output");

        openBtn.setOnAction(e -> importFile(stage));
        clearBtn.setOnAction(e -> {
            inputArea.clear();
            outputArea.clear();
        });
        downloadBtn.setOnAction(e -> saveOutput(stage));

        HBox bottomBox = new HBox(10, openBtn, clearBtn, downloadBtn);
        bottomBox.setAlignment(Pos.CENTER);
        bottomBox.setPadding(new Insets(10));

       
        BorderPane root = new BorderPane();
        root.setTop(topLeftBox);
        root.setCenter(centerBox);
        root.setBottom(bottomBox);

        Scene scene = new Scene(root, 950, 600);
        stage.setScene(scene);
        stage.show();
    }

    private void convertXmlToJson() {
        try {
            String input = inputArea.getText();
            if (withApiCheck.isSelected()) {
                outputArea.setText(apiConverter.xmlToJson(input));
            } else {
                outputArea.setText(localConverter.xmlToJson(input));
            }
        } catch (Exception e) {
            outputArea.setText("Erreur XML → JSON :\n" + e.getMessage());
        }
    }

    private void convertJsonToXml() {
        try {
            String input = inputArea.getText();
            if (withApiCheck.isSelected()) {
                outputArea.setText(apiConverter.jsonToXml(input));
            } else {
                outputArea.setText(localConverter.jsonToXml(input));
            }
        } catch (Exception e) {
            outputArea.setText("Erreur JSON → XML :\n" + e.getMessage());
        }
    }

 
    private void importFile(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Open XML or JSON File");
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("XML Files", "*.xml"),
                new FileChooser.ExtensionFilter("JSON Files", "*.json")
        );

        File file = chooser.showOpenDialog(stage);
        if (file != null) {
            try {
                inputArea.setText(Files.readString(file.toPath()));
            } catch (Exception e) {
                outputArea.setText("Erreur import fichier :\n" + e.getMessage());
            }
        }
    }

    private void saveOutput(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Output");
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("XML File", "*.xml"),
                new FileChooser.ExtensionFilter("JSON File", "*.json")
        );

        File file = chooser.showSaveDialog(stage);
        if (file != null) {
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(outputArea.getText());
            } catch (Exception e) {
                outputArea.setText("Erreur sauvegarde :\n" + e.getMessage());
            }
        }
    }
}
