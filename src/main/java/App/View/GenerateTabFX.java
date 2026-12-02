package App.View;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class GenerateTabFX extends VBox {

    private final VBox generatePane;
    private final TextArea jobDescription;
    private final CheckBox openWhenDone;
    private final Button generateTailoredResumeButton;
    private final Button generateRawResumeButton;
    private final Button returnButton;
    private final ProgressIndicator progressIndicator;
    private final Label statusLabel;
    private boolean busy = false;

    public GenerateTabFX() {

        super(50);

        Label jobDescriptionLabel = new Label("Job Description:");
        jobDescription = new TextArea();
        jobDescription.setWrapText(true);
        jobDescription.setPrefRowCount(12);

        openWhenDone = new CheckBox("Open when done");
        generateRawResumeButton = new Button("Generate Raw Resume");
        generateTailoredResumeButton = new Button("Generate Tailored Resume");
        returnButton = new Button("Return to Manifesto");

        openWhenDone.setSelected(true);

        progressIndicator = new ProgressIndicator();
        progressIndicator.setPrefSize(18, 18);
        progressIndicator.setVisible(false);
        progressIndicator.managedProperty().bind(progressIndicator.visibleProperty());
        statusLabel = new Label();
        statusLabel.setWrapText(true);
        HBox statusBox = new HBox(10, progressIndicator, statusLabel);
        statusBox.setAlignment(Pos.CENTER_LEFT);

        generatePane = new VBox(15, jobDescriptionLabel, jobDescription, openWhenDone,
            new HBox(10, generateTailoredResumeButton, generateRawResumeButton), statusBox);
        generatePane.getStyleClass().add("generate-panel");

        // Disables tailor button when description is empty
        jobDescription.textProperty().addListener((observable, oldValue, newValue) -> updateButtons());
        updateButtons();

        this.setPadding(new Insets(50));
        this.getStyleClass().add("generate-page");
        generateTailoredResumeButton.getStyleClass().add("primary-action");
        returnButton.getStyleClass().add("secondary-action");
        Label pageTitle = new Label("Generate your resume");
        pageTitle.getStyleClass().add("page-title");
        this.getChildren().addAll(
            pageTitle,
            generatePane,
            returnButton
        );

    }

    /** Shows a spinner and disables the generate buttons while a resume is being generated. */
    public void setBusy(boolean busy, String status) {
        this.busy = busy;
        progressIndicator.setVisible(busy);
        statusLabel.setText(status == null ? "" : status);
        updateButtons();
    }

    private void updateButtons() {
        String description = jobDescription.getText();
        generateRawResumeButton.setDisable(busy);
        generateTailoredResumeButton.setDisable(busy || description == null || description.isBlank());
    }

    public Boolean getOpenWhenDone() {
        return openWhenDone.isSelected();
    }

    public void setOnGenerateRawResume(EventHandler<ActionEvent> handler) {
        generateRawResumeButton.setOnAction(handler);
    }

    public void setOnGenerateTailoredResume(EventHandler<ActionEvent> handler) {
        generateTailoredResumeButton.setOnAction(handler);
    }

    public String getJobDescription() {
        return jobDescription.getText();
    }

    public void setOnReturn(Runnable action) {
        returnButton.setOnAction(event -> action.run());
    }

}
