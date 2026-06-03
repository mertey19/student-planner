package com.ohmmycode.deadlinemanager.ui.components;

import com.ohmmycode.deadlinemanager.model.DeadlineComputedState;
import com.ohmmycode.deadlinemanager.util.I18n;
import javafx.scene.control.Label;

public final class StatusBadge {

    private StatusBadge() {
    }

    public static Label create(DeadlineComputedState state) {
        Label badge = new Label(I18n.state(state));
        badge.getStyleClass().add("status-badge");
        switch (state) {
            case COMPLETED -> badge.getStyleClass().add("badge-completed");
            case DUE_TODAY -> badge.getStyleClass().add("badge-due-today");
            case DUE_SOON -> badge.getStyleClass().add("badge-due-soon");
            case OVERDUE -> badge.getStyleClass().add("badge-overdue");
            case UPCOMING -> badge.getStyleClass().add("badge-upcoming");
        }
        return badge;
    }
}
