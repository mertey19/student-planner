package com.ohmmycode.deadlinemanager.util;

import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.net.URL;
import java.util.Objects;

/** Loads the application window icon from classpath resources. */
public final class AppIcon {

    private static final String ICON_PATH = "/icon/app-icon.png";

    private AppIcon() {
    }

    public static Image load() {
        URL url = Objects.requireNonNull(
                AppIcon.class.getResource(ICON_PATH),
                "Missing resource: " + ICON_PATH);
        return new Image(url.toExternalForm(), true);
    }

    public static void applyTo(Stage stage) {
        stage.getIcons().add(load());
    }
}
