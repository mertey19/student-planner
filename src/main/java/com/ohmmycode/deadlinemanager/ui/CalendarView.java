package com.ohmmycode.deadlinemanager.ui;

import com.ohmmycode.deadlinemanager.app.ApplicationContext;
import com.ohmmycode.deadlinemanager.model.Deadline;
import com.ohmmycode.deadlinemanager.service.DeadlineService;
import com.ohmmycode.deadlinemanager.util.I18n;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class CalendarView extends VBox {

    private final DeadlineService deadlineService;
    private final Consumer<Deadline> onDeadlineSelected;

    private YearMonth currentMonth = YearMonth.now();
    private final Label monthLabel = new Label();
    private final GridPane calendarGrid = new GridPane();

    public CalendarView(ApplicationContext context, Consumer<Deadline> onDeadlineSelected) {
        this.deadlineService = context.getDeadlineService();
        this.onDeadlineSelected = onDeadlineSelected;

        getStyleClass().add("content-view");
        setSpacing(16);
        setPadding(new Insets(24));

        Label title = new Label(I18n.t("calendar.title"));
        title.getStyleClass().add("view-title");

        Button prev = new Button("◀");
        Button next = new Button("▶");
        Button today = new Button(I18n.t("btn.today"));
        prev.setOnAction(e -> { currentMonth = currentMonth.minusMonths(1); refresh(); });
        next.setOnAction(e -> { currentMonth = currentMonth.plusMonths(1); refresh(); });
        today.setOnAction(e -> { currentMonth = YearMonth.now(); refresh(); });

        monthLabel.getStyleClass().add("calendar-month-label");
        HBox nav = new HBox(12, prev, monthLabel, next, today);
        nav.setAlignment(Pos.CENTER_LEFT);

        calendarGrid.setHgap(6);
        calendarGrid.setVgap(6);
        calendarGrid.getStyleClass().add("calendar-grid");
        for (int i = 0; i < 7; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(100.0 / 7);
            calendarGrid.getColumnConstraints().add(col);
        }

        VBox.setVgrow(calendarGrid, Priority.ALWAYS);
        getChildren().addAll(title, nav, calendarGrid);
    }

    public void refresh() {
        String monthName = currentMonth.getMonth().getDisplayName(TextStyle.FULL, I18n.locale());
        monthName = monthName.isEmpty() ? monthName : Character.toUpperCase(monthName.charAt(0)) + monthName.substring(1);
        monthLabel.setText(monthName + " " + currentMonth.getYear());
        calendarGrid.getChildren().clear();

        for (int i = 0; i < 7; i++) {
            DayOfWeek dow = DayOfWeek.of(i + 1);
            Label header = new Label(dow.getDisplayName(TextStyle.SHORT, I18n.locale()));
            header.getStyleClass().add("calendar-header");
            header.setMaxWidth(Double.MAX_VALUE);
            header.setAlignment(Pos.CENTER);
            calendarGrid.add(header, i, 0);
        }

        LocalDate first = currentMonth.atDay(1);
        LocalDate last = currentMonth.atEndOfMonth();
        List<Deadline> monthDeadlines = deadlineService.findByDateRange(first, last);
        Map<LocalDate, List<Deadline>> byDate = monthDeadlines.stream()
                .collect(Collectors.groupingBy(Deadline::getDueDate));

        int startCol = first.getDayOfWeek().getValue() - 1;
        int row = 1;
        int col = startCol;
        LocalDate today = LocalDate.now();

        for (LocalDate date = first; !date.isAfter(last); date = date.plusDays(1)) {
            VBox cell = buildCell(date, byDate.getOrDefault(date, List.of()), today);
            calendarGrid.add(cell, col, row);
            col++;
            if (col > 6) {
                col = 0;
                row++;
            }
        }
    }

    private VBox buildCell(LocalDate date, List<Deadline> deadlines, LocalDate today) {
        VBox cell = new VBox(4);
        cell.getStyleClass().add("calendar-cell");
        cell.setPadding(new Insets(6));
        cell.setMinHeight(80);
        if (date.equals(today)) {
            cell.getStyleClass().add("calendar-today");
        }

        Label dayNum = new Label(String.valueOf(date.getDayOfMonth()));
        dayNum.getStyleClass().add("calendar-day-number");

        cell.getChildren().add(dayNum);
        for (Deadline d : deadlines.stream().limit(3).toList()) {
            Label item = new Label("• " + truncate(d.getTitle(), 18));
            item.getStyleClass().add("calendar-deadline-item");
            item.setOnMouseClicked(e -> onDeadlineSelected.accept(d));
            cell.getChildren().add(item);
        }
        if (deadlines.size() > 3) {
            cell.getChildren().add(new Label(I18n.t("calendar.more", deadlines.size() - 3)));
        }
        return cell;
    }

    private String truncate(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, max - 1) + "…";
    }
}
