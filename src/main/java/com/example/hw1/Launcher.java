package com.example.hw1;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class Launcher extends Application {

    @Override
    public void start(Stage stage) {

        // ====== Part 1: "Transport machine" controls ======
        TextField tf1 = new TextField();
        tf1.setPromptText("text field 1 (source)");

        ComboBox<String> combo = new ComboBox<>();
        combo.getItems().addAll("Uppercase", "Lowercase", "Add ⭐", "Wrap [ ]");
        combo.getSelectionModel().selectFirst();

        CheckBox cbTrim = new CheckBox("Trim spaces");
        CheckBox cbMirror = new CheckBox("Mirror text");

        ToggleGroup modeGroup = new ToggleGroup();
        RadioButton rbLabel = new RadioButton("Send to Label");
        RadioButton rbArea = new RadioButton("Send to TextArea");
        rbLabel.setToggleGroup(modeGroup);
        rbArea.setToggleGroup(modeGroup);
        rbLabel.setSelected(true);

        Label transportLabel = new Label("label output");
        transportLabel.setMinHeight(28);
        transportLabel.setStyle("-fx-background-color: white; -fx-border-color: #cccccc; -fx-padding: 6;");

        TextArea area = new TextArea();
        area.setPromptText("text area (log / transport station)");
        area.setPrefRowCount(7);
        area.setWrapText(true);

        TextField tf3 = new TextField();
        tf3.setPromptText("text field 3 (final)");

        Button btnRun = new Button("Run transport");
        Button btnCopyBack = new Button("Copy back to TF1");
        Button btnClear = new Button("Clear");

        // "Enter on tf3 copies to label" (like diagram idea)
        tf3.setOnAction(e -> transportLabel.setText(tf3.getText()));

        // Main transport action
        btnRun.setOnAction(e -> {
            String value = tf1.getText();

            if (cbTrim.isSelected()) value = value.trim();
            value = applyComboTransform(value, combo.getValue());
            if (cbMirror.isSelected()) value = new StringBuilder(value).reverse().toString();

            if (rbLabel.isSelected()) {
                transportLabel.setText(value);
                area.appendText("→ label: " + value + "\n");
            } else {
                area.appendText("→ area: " + value + "\n");
            }

            // final step always sends to tf3
            tf3.setText(value);
        });

        btnCopyBack.setOnAction(e -> tf1.setText(tf3.getText()));

        btnClear.setOnAction(e -> {
            tf1.clear();
            tf3.clear();
            area.clear();
            transportLabel.setText("label output");
        });

        // Also allow pressing Enter in TF1 to run transport
        tf1.setOnAction(e -> btnRun.fire());

        // ====== Part 2: Layouts + styling ======

        // --- GridPane (form-like panel) ---
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(12));
        form.setAlignment(Pos.TOP_LEFT);
        form.setBackground(new Background(new BackgroundFill(
                Color.rgb(245, 248, 255), new CornerRadii(10), Insets.EMPTY
        )));
        form.setBorder(new Border(new BorderStroke(
                Color.LIGHTGRAY, BorderStrokeStyle.SOLID, new CornerRadii(10), BorderWidths.DEFAULT
        )));

        int r = 0;
        form.add(new Label("Input:"), 0, r);
        form.add(tf1, 1, r);

        r++;
        form.add(new Label("Mode:"), 0, r);
        form.add(combo, 1, r);

        r++;
        HBox checks = new HBox(12, cbTrim, cbMirror);
        checks.setAlignment(Pos.CENTER_LEFT); // alignment demo
        form.add(new Label("Options:"), 0, r);
        form.add(checks, 1, r);

        r++;
        HBox radios = new HBox(12, rbLabel, rbArea);
        radios.setAlignment(Pos.CENTER_LEFT);
        form.add(new Label("Target:"), 0, r);
        form.add(radios, 1, r);

        r++;
        form.add(new Label("Label:"), 0, r);
        form.add(transportLabel, 1, r);

        // --- HBox (buttons bar) ---
        HBox buttons = new HBox(10, btnRun, btnCopyBack, btnClear);
        buttons.setPadding(new Insets(10));
        buttons.setAlignment(Pos.CENTER); // alignment demo
        buttons.setBackground(new Background(new BackgroundFill(
                Color.rgb(255, 250, 240), new CornerRadii(10), Insets.EMPTY
        )));
        buttons.setBorder(new Border(new BorderStroke(
                Color.LIGHTGRAY, BorderStrokeStyle.SOLID, new CornerRadii(10), BorderWidths.DEFAULT
        )));

        // --- VBox (right panel with TextArea + TF3) ---
        VBox rightPanel = new VBox(10,
                new Label("Transport log (TextArea):"),
                area,
                new Label("Final field (TF3):"),
                tf3
        );
        rightPanel.setPadding(new Insets(12));
        rightPanel.setAlignment(Pos.TOP_CENTER);
        rightPanel.setBackground(new Background(new BackgroundFill(
                Color.rgb(240, 255, 245), new CornerRadii(10), Insets.EMPTY
        )));
        rightPanel.setBorder(new Border(new BorderStroke(
                Color.LIGHTGRAY, BorderStrokeStyle.SOLID, new CornerRadii(10), BorderWidths.DEFAULT
        )));
        VBox.setVgrow(area, Priority.ALWAYS);

        // --- Pane for shapes (drawing board) ---
        Pane artPane = new Pane();
        artPane.setPrefHeight(260);
        artPane.setBackground(new Background(new BackgroundFill(
                Color.rgb(30, 30, 35), new CornerRadii(10), Insets.EMPTY
        )));
        artPane.setBorder(new Border(new BorderStroke(
                Color.rgb(80,80,90), BorderStrokeStyle.SOLID, new CornerRadii(10), new BorderWidths(1.5)
        )));
        artPane.setPadding(new Insets(10));

        // Shapes required: Circle, Rectangle, Ellipse, Line, Polyline, Text
        Circle c = new Circle(90, 80, 45);
        c.setFill(Color.DEEPSKYBLUE);
        c.setOpacity(0.75);
        c.setStroke(Color.WHITE);
        c.setStrokeWidth(3);
        c.setStrokeLineCap(StrokeLineCap.ROUND);

        Rectangle rect = new Rectangle(170, 35, 140, 90);
        rect.setArcWidth(16);
        rect.setArcHeight(16);
        rect.setFill(Color.ORANGE);
        rect.setOpacity(0.65);
        rect.setStroke(Color.BLACK);
        rect.setStrokeWidth(2);
        rect.getStrokeDashArray().setAll(8.0, 6.0);

        Ellipse ell = new Ellipse(390, 80, 65, 40);
        ell.setFill(Color.LIMEGREEN);
        ell.setOpacity(0.55);
        ell.setStroke(Color.WHITE);
        ell.setStrokeWidth(2);
        ell.setStrokeLineJoin(StrokeLineJoin.BEVEL);

        Line line = new Line(40, 170, 470, 170);
        line.setStroke(Color.HOTPINK);
        line.setStrokeWidth(4);
        line.setStrokeLineCap(StrokeLineCap.BUTT);
        line.getStrokeDashArray().setAll(14.0, 8.0);

        Polyline pl = new Polyline(
                60.0, 210.0,
                120.0, 230.0,
                180.0, 205.0,
                240.0, 235.0,
                300.0, 210.0,
                360.0, 240.0,
                420.0, 215.0
        );
        pl.setStroke(Color.AQUA);
        pl.setStrokeWidth(3);
        pl.setStrokeLineJoin(StrokeLineJoin.ROUND);
        pl.setStrokeLineCap(StrokeLineCap.ROUND);
        pl.getStrokeDashArray().setAll(6.0, 6.0);
        pl.setOpacity(0.9);

        javafx.scene.text.Text t = new javafx.scene.text.Text(20, 25, "AUK Transport Lab (Shapes + Layouts)");
        t.setFill(Color.WHITE);
        t.setFont(Font.font(16));

        artPane.getChildren().addAll(c, rect, ell, line, pl, t);

        // --- Decomposition (hierarchy) ---
        // left column: VBox -> (GridPane + HBox buttons)
        VBox leftColumn = new VBox(10, form, buttons);
        leftColumn.setAlignment(Pos.TOP_CENTER);

        // main content row: HBox -> (leftColumn + rightPanel)
        HBox mainRow = new HBox(12, leftColumn, rightPanel);
        mainRow.setPadding(new Insets(12));
        mainRow.setAlignment(Pos.TOP_CENTER); // alignment variant

        // root VBox: title + mainRow + artPane
        Label title = new Label("Crazy JavaFX HelloWorld: Transport Machine");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        title.setPadding(new Insets(6, 0, 0, 6));

        VBox root = new VBox(12, title, mainRow, artPane);
        root.setPadding(new Insets(10));
        root.setBackground(new Background(new BackgroundFill(
                Color.rgb(250, 250, 252), CornerRadii.EMPTY, Insets.EMPTY
        )));

        // Scene
        Scene scene = new Scene(root, 980, 720);
        stage.setTitle("HW1 - Crazy JavaFX HelloWorld (Part 1 + Part 2)");
        stage.setScene(scene);
        stage.show();
    }

    private String applyComboTransform(String s, String mode) {
        if (s == null) s = "";
        return switch (mode) {
            case "Uppercase" -> s.toUpperCase();
            case "Lowercase" -> s.toLowerCase();
            case "Add ⭐" -> s + " ⭐";
            case "Wrap [ ]" -> "[" + s + "]";
            default -> s;
        };
    }

    public static void main(String[] args) {
        launch(args);
    }
}
