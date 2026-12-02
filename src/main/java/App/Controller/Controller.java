package App.Controller;

import java.nio.file.Path;
import java.util.concurrent.Callable;

import App.Model.Manifesto.Manifesto;
import App.Model.Resume.Resume;
import App.View.GenerateTabFX;
import App.View.ToolBarFX;
import javafx.application.HostServices;
import javafx.concurrent.Task;

public class Controller {

    private final ToolBarFX toolBar;
    private final GenerateTabFX generateTab;
    private final HostServices hostServices;

    public Controller(ToolBarFX toolBar, GenerateTabFX generateTab, HostServices hostServices) {
        this.toolBar = toolBar;
        this.generateTab = generateTab;
        this.hostServices = hostServices;

        generateTab.setOnGenerateRawResume(event -> generateRawResume());
        generateTab.setOnGenerateTailoredResume(event -> generateTailoredResume());
    }

    public void generateRawResume() {

        Resume resume;

        try {
            resume = toolBar.getCurrentManifestoTab().generateManifesto().generateResume();
        } catch (Exception e) {
            showError("Error reading manifesto", e);
            return;
        }

        if (!checkValid(resume)) return;

        toolBar.saveManifesto(false);
        runInBackground("Compiling resume...", resume::compile);

    }

    public void generateTailoredResume() {

        Manifesto manifesto;

        try {
            manifesto = toolBar.getCurrentManifestoTab().generateManifesto();
            // Check the manifesto is complete before spending a ChatGPT request on it
            if (!checkValid(manifesto.generateResume())) return;
        } catch (Exception e) {
            showError("Error reading manifesto", e);
            return;
        }

        String jobDescription = generateTab.getJobDescription();

        runInBackground("Tailoring resume with ChatGPT...", () -> {
            Resume resume = manifesto.generateTailoredResume(jobDescription);

            if (!resume.isValid()) {
                throw new Exception("ChatGPT's tailored resume is missing required fields in:\n"
                    + String.join("\n", resume.getInvalid()) + "\n\nTry generating again.");
            }

            return resume.compile();
        });

    }

    private boolean checkValid(Resume resume) {

        if (resume.isValid()) return true;

        ToolBarFX.createAlert("Manifesto incomplete!",
            "Please continue filling out the following before generating:\n" + String.join("\n", resume.getInvalid()));
        return false;

    }

    // Runs the job (which returns the PDF path) off the UI thread so the window stays responsive
    private void runInBackground(String status, Callable<String> job) {

        boolean openWhenDone = generateTab.getOpenWhenDone();

        Task<String> task = new Task<>() {
            @Override
            protected String call() throws Exception {
                return job.call();
            }
        };

        task.setOnSucceeded(event -> {
            String pdfPath = task.getValue();
            generateTab.setBusy(false, "Saved to " + pdfPath);
            if (openWhenDone) hostServices.showDocument(Path.of(pdfPath).toUri().toString());
        });

        task.setOnFailed(event -> {
            generateTab.setBusy(false, null);
            showError("Error generating resume", task.getException());
        });

        generateTab.setBusy(true, status);

        Thread thread = new Thread(task, "resume-generator");
        thread.setDaemon(true);
        thread.start();

    }

    private static void showError(String header, Throwable e) {
        e.printStackTrace();
        String message = (e.getMessage() == null) ? e.getClass().getSimpleName() : e.getMessage();
        ToolBarFX.createAlert(header, message);
    }

}
