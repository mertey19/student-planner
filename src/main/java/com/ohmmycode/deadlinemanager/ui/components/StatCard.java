package com.ohmmycode.deadlinemanager.ui.components;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class StatCard extends VBox {

    public StatCard(String label, String value, String styleClass) {
        getStyleClass().addAll("stat-card", styleClass);
        setSpacing(4);
        setPadding(new Insets(16));

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("stat-value");

        Label titleLabel = new Label(label);
        titleLabel.getStyleClass().add("stat-label");

        getChildren().addAll(valueLabel, titleLabel);
    }
}
