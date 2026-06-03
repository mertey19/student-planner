package com.ohmmycode.deadlinemanager.ui.components;

import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.model.DeadlineComputedState;
import com.ohmmycode.deadlinemanager.util.DateTimeUtils;
import com.ohmmycode.deadlinemanager.util.I18n;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class DeadlineCard extends VBox {

    public DeadlineCard(Deadline deadline, DeadlineComputedState state, long daysRemaining) {
        getStyleClass().add("deadline-card");
        setSpacing(6);
        setPadding(new Insets(12));

        HBox header = new HBox(10);
        Label title = new Label(deadline.getTitle());
        title.getStyleClass().add("card-title");
        HBox.setHgrow(title, Priority.ALWAYS);
        header.getChildren().addAll(title, StatusBadge.create(state));

        Label meta = new Label(String.format("%s · %s · %s",
                DateTimeUtils.formatDate(deadline.getDueDate()),
                I18n.category(deadline.getCategory()),
                I18n.priority(deadline.getPriority())));
        meta.getStyleClass().add("card-meta");

        String daysText = switch (state) {
            case COMPLETED -> I18n.t("card.completed");
            case OVERDUE -> I18n.plural("days.overdue", Math.abs(daysRemaining));
            case DUE_TODAY -> I18n.t("card.dueToday");
            case DUE_SOON, UPCOMING -> I18n.plural("days.remaining", daysRemaining);
        };
        Label daysLabel = new Label(daysText);
        daysLabel.getStyleClass().add("card-days");

        getChildren().addAll(header, meta, daysLabel);
    }
}
