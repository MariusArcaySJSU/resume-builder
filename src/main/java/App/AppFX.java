package App;

import App.Controller.Controller;
import App.Model.ChatGptService.ChatGptService;
import App.View.GenerateTabFX;
import App.View.ManifestoTabFX;
import App.View.ToolBarFX;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AppFX extends Application {

    private ToolBarFX toolBar;
    private GenerateTabFX generateTab;
    private Controller controller;

    private ScrollPane manifestoScrollPane;

    @Override
    public void start(Stage stage) throws Exception {

        // Creates tabPane and all the tabs within
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        ManifestoTabFX manifestoTab = new ManifestoTabFX();
        generateTab = new GenerateTabFX();


        // Creates toolBar
        manifestoScrollPane = createTab(tabPane, manifestoTab, "Manifesto");
        createTab(tabPane, generateTab, "Generate");
        Runnable showGenerateTab = () -> tabPane.getSelectionModel().select(1);
        Runnable showManifestoTab = () -> tabPane.getSelectionModel().select(0);
        manifestoTab.setOnContinue(showGenerateTab);
        generateTab.setOnReturn(showManifestoTab);
        toolBar = new ToolBarFX(manifestoScrollPane, showGenerateTab);

        if (ChatGptService.getApiKey() == null) {
            System.out.println("No API key found, prompting user for one");
            toolBar.setApiKeyPrompt();
        }

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");
        root.setTop(toolBar);
        root.setCenter(tabPane);
        Scene scene = new Scene(root, 700, 700);
        String stylesheet = getClass().getResource("/app.css").toExternalForm();
        scene.getStylesheets().add(stylesheet);

        // Creates controller that handles interactions
        controller = new Controller(toolBar, generateTab, getHostServices());

        // Ask about unsaved changes before closing the window
        stage.setOnCloseRequest(event -> {
            if (!toolBar.confirmDiscardChanges()) event.consume();
        });

        stage.setTitle("Resume Builder");
        stage.setScene(scene);
        stage.show();

    }

    private ScrollPane createTab(TabPane tabPane, VBox tabBox, String title) {
        StackPane content = new StackPane(tabBox);
        content.setAlignment(javafx.geometry.Pos.TOP_CENTER);
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        Tab tab = new Tab(title);
        tab.setContent(scrollPane);

        tabPane.getTabs().add(tab);
        return scrollPane;
    }

}
