package App.View;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Optional;

import App.Model.ChatGptService.ChatGptService;
import App.Model.Manifesto.Manifesto;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.geometry.Pos;

public class ToolBarFX extends ToolBar {

    public final ScrollPane manifestoScrollPane;

    public final MenuItem newItem = new MenuItem("New");
    public final Menu openItem = new Menu("Open...");
    public final MenuItem saveItem = new MenuItem("Save");
    public final MenuItem exitItem = new MenuItem("Exit");

    public final MenuItem setApiKeyItem = new MenuItem("Edit API Key");
    private final Runnable showGenerateTab;

    // Used to detect unsaved changes and to avoid silently overwriting other manifestos
    private String savedJSON;
    private String currentFileName;

    public ToolBarFX(ScrollPane manifestoScrollPane, Runnable showGenerateTab) throws Exception {

        this.manifestoScrollPane = manifestoScrollPane;
        this.showGenerateTab = showGenerateTab;

        MenuButton fileButton = new MenuButton("File");
        MenuButton editButton = new MenuButton("Edit");

        fileButton.setOnShowing(event -> {
            try {
                updateOpenMenu();
            } catch (Exception e) {
                System.out.println("Error updating open menu: " + e.getMessage());
                e.printStackTrace();
            }
        });
        newItem.setOnAction(event -> createNewManifesto());
        saveItem.setOnAction(event -> saveManifesto(true));
        exitItem.setOnAction(event -> {
            if (confirmDiscardChanges()) Platform.exit();
        });

        fileButton.getItems().addAll(
            newItem,
            openItem,
            saveItem,
            new SeparatorMenuItem(),
            exitItem
        );

        setApiKeyItem.setOnAction(event -> setApiKeyPrompt());

        editButton.getItems().addAll(
            setApiKeyItem
        );

        this.getItems().addAll(
            fileButton,
            editButton
        );
        getStyleClass().add("app-toolbar");

        markClean(null);
    }

    public void setApiKeyPrompt() {

        String currentApiKey = ChatGptService.getApiKey();

        TextInputDialog dialog = new TextInputDialog(currentApiKey == null ? "" : currentApiKey);
        dialog.setTitle("API Configuration");
        dialog.setHeaderText("Enter ChatGPT API Key. You can find your API key at https://platform.openai.com/account/api-keys");
        dialog.setContentText("API Key:");
        dialog.getEditor().setPromptText("sk-...");

        // Show the dialog and wait for the user's response
        Optional<String> result = dialog.showAndWait();

        result.ifPresent(apiKey -> {
            if (!apiKey.isBlank()) {
                try {
                    ChatGptService.saveApiKey(apiKey);
                    System.out.println("Saved new API Key");
                } catch (Exception e) {
                    e.printStackTrace();
                    createAlert("Couldn't save API key", e.getMessage());
                }
            }
        });

    }

    public void createNewManifesto() {
        if (!confirmDiscardChanges()) return;

        ManifestoTabFX manifestoTab = new ManifestoTabFX();
        manifestoTab.setOnContinue(showGenerateTab);
        setManifestoContent(manifestoTab);
        markClean(null);
        System.out.println("Created new manifesto");
    }

    /**
     * Saves the current manifesto to resume/manifestos/{name}.json.
     * Asks before replacing a different manifesto with the same name. Returns true if it was saved.
     */
    public boolean saveManifesto(boolean showConfirmation) {

        try {
            Manifesto manifesto = getCurrentManifestoTab().generateManifesto();
            String fileName = manifesto.getFileName();

            if (!fileName.isBlank() && !fileName.equals(currentFileName) && Files.exists(manifesto.getFilePath())) {
                boolean overwrite = confirm("Replace " + fileName + ".json?",
                    "A different manifesto with this name already exists. Do you want to replace it?");
                if (!overwrite) return false;
            }

            String path = manifesto.saveManifestoFile();
            savedJSON = manifesto.getJSON();
            currentFileName = fileName;

            if (showConfirmation) createInfo("Manifesto saved", "Saved to " + path);
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            createAlert("Error saving manifesto", e.getMessage());
            return false;
        }

    }

    /** If there are unsaved changes, asks to save them. Returns false if the user cancelled. */
    public boolean confirmDiscardChanges() {

        if (Objects.equals(currentJSON(), savedJSON)) return true;

        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.YES);
        ButtonType discard = new ButtonType("Don't Save", ButtonBar.ButtonData.NO);
        ButtonType cancel = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert alert = new Alert(AlertType.CONFIRMATION, "Your changes will be lost if you don't save them.", save, discard, cancel);
        alert.setTitle("Unsaved changes");
        alert.setHeaderText("Save changes to this manifesto?");

        ButtonType choice = alert.showAndWait().orElse(cancel);
        if (choice == save) return saveManifesto(false);
        return choice == discard;

    }

    public static void createAlert(String header, String content) {
        showAlert(AlertType.ERROR, "Error", header, content);
    }

    public static void createInfo(String header, String content) {
        showAlert(AlertType.INFORMATION, "Resume Builder", header, content);
    }

    private static boolean confirm(String header, String content) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Confirm");
        alert.setHeaderText(header);
        alert.setContentText(content);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private static void showAlert(AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE); // don't cut off long messages
        alert.showAndWait();
    }

    private void updateOpenMenu() throws Exception {

        openItem.getItems().clear();

        ArrayList<String> manifestos = Manifesto.listAllManifestoFiles();

        for (String s : manifestos) {

            MenuItem fileButton = new MenuItem(s);
            fileButton.setMnemonicParsing(false);

            fileButton.setOnAction(event -> {

                if (!confirmDiscardChanges()) return;

                try {
                    int dotIndex = s.lastIndexOf('.');
                    String fileNameWithoutExtension = s.substring(0, dotIndex);
                    Manifesto manifesto = new Manifesto( fileNameWithoutExtension );
                    ManifestoTabFX manifestoTab = new ManifestoTabFX(manifesto);
                    manifestoTab.setOnContinue(showGenerateTab);
                    setManifestoContent(manifestoTab);
                    markClean(fileNameWithoutExtension);
                    System.out.println("Successfully opened manifesto");

                } catch (Exception e) {
                    e.printStackTrace();
                    createAlert("Error opening " + s, e.getMessage());
                }

            });

            openItem.getItems().add( fileButton );
        }

    }

    public ManifestoTabFX getCurrentManifestoTab() {
        StackPane content = (StackPane) manifestoScrollPane.getContent();
        return (ManifestoTabFX) content.getChildren().get(0);
    }

    private void setManifestoContent(ManifestoTabFX manifestoTab) {
        StackPane content = new StackPane(manifestoTab);
        content.setAlignment(Pos.TOP_CENTER);
        manifestoScrollPane.setContent(content);
    }

    private void markClean(String fileName) {
        savedJSON = currentJSON();
        currentFileName = fileName;
    }

    private String currentJSON() {
        try {
            return getCurrentManifestoTab().generateManifesto().getJSON();
        } catch (Exception e) {
            return null;
        }
    }

}
