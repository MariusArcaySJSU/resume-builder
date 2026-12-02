package App.View;

import java.time.LocalDate;
import java.util.ArrayList;

import App.Model.Resume.ResumeItems.Project;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class ProjectFX extends VBox {

    private final TextField titleField;
    private final TextField technologiesField;
    private final TextArea descriptionArea;
    private final DatePicker startDatePicker;
    private final DatePicker endDatePicker;
    private final CheckBox displayDate;

    public ProjectFX(Project project) {
        this();
        fill(project);
    }

    public ProjectFX() {
        super(10);

        Label titleLabel = new Label("Title:");
        titleField = new TextField();
        titleField.setPromptText("Resume Builder");

        Label technologiesLabel = new Label("Technologies used (comma separated):");
        technologiesField = new TextField();
        technologiesField.setPromptText("Java, VSCode, Maven...");

        Label descriptionLabel = new Label("Description (one bullet point per line):");
        descriptionArea = new TextArea();
        descriptionArea.setWrapText(true);
        descriptionArea.setPrefRowCount(8);

        Label startDateLabel = new Label("Start Date:");
        startDatePicker = new DatePicker();
        startDatePicker.setPromptText("MM/DD/YYYY");

        Label endDateLabel = new Label("End Date:");
        endDatePicker = new DatePicker();
        endDatePicker.setPromptText("MM/DD/YYYY");
        DateRangeFX.enforce(startDatePicker, endDatePicker);

        displayDate = new CheckBox("Display Date");
        displayDate.setSelected(true);

        displayDate.selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
            startDatePicker.setDisable(!isNowSelected);
            endDatePicker.setDisable(!isNowSelected);
        });

        this.getChildren().addAll(
                titleLabel, titleField,
                technologiesLabel, technologiesField,
                descriptionLabel, descriptionArea,
                startDateLabel, startDatePicker,
                endDateLabel, endDatePicker,
                displayDate
        );
    }

    public void fill(Project project) {

        if (project == null) return;

        titleField.setText(project.title);

        technologiesField.setText(FieldText.joinComma(project.technologies));
        descriptionArea.setText(FieldText.joinLines(project.description));

        startDatePicker.setValue(project.startDate);
        endDatePicker.setValue(project.endDate);
        displayDate.setSelected(project.displayDate);

    }

    public Project getProject() {
        return new Project(getTitle(), getTechnologies(), getDescription(), getStartDate(), getEndDate(), getDisplayDate());

    }

    public String getTitle() {
        return titleField.getText();
    }

    public ArrayList<String> getTechnologies() {
        return FieldText.commaList(technologiesField.getText());
    }

    public ArrayList<String> getDescription() {
        return FieldText.lines(descriptionArea.getText());
    }

    public LocalDate getStartDate() {
        return startDatePicker.getValue();
    }

    public LocalDate getEndDate() {
        return endDatePicker.getValue();
    }

    public Boolean getDisplayDate() {
        return displayDate.isSelected();
    }
}
