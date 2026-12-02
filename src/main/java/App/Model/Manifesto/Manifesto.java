package App.Model.Manifesto;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.Stream;

import com.fasterxml.jackson.core.JsonProcessingException;

import App.AppPaths;
import App.Model.ChatGptService.ChatGptService;
import App.Model.Resume.Resume;
import App.Model.Resume.ResumeItems.ResumeItem;
import App.Model.Resume.ResumeParser;

public class Manifesto {

    private final String fileName;
    private final String JSON;

    private static final ResumeParser resumeParser = new ResumeParser();

    private static final ChatGptService gpt = new ChatGptService();
    private static final String manifestoFolder = "resume/manifestos/";
    private static final String tailorManifesto_SystemPromptFile = "resume/resources/tailor_manifesto_system_prompt.txt";

    /** Loads resume/manifestos/{fileName}.json */
    public Manifesto(String fileName) throws Exception {

        this.fileName = fileName;
        JSON = Files.readString(getFilePath());

    }

    public Manifesto(Resume resume) {

        fileName = resume.getSanitizedCandidateName();

        ArrayList<ResumeItem> items = resume.getItems();

        String bodyJSON = "";
        for (ResumeItem item : items) {
            bodyJSON += item.toJSON() + ",\n";
        }

        if (!bodyJSON.isBlank()) {
            bodyJSON = bodyJSON.substring(0, bodyJSON.length() - 2) + "\n";
        }

        JSON = "{\n" + ResumeItem.indentText(1, bodyJSON) + "}";

    }

    public String getJSON() {
        return JSON;
    }

    public String getFileName() {
        return fileName;
    }

    public Path getFilePath() {
        return AppPaths.resolve(manifestoFolder + fileName + ".json");
    }

    public String saveManifestoFile() throws Exception {

        if (fileName.isBlank()) throw new Exception("Enter your full name first. It's used as the file name.");

        Path manifestoFile = getFilePath();
        Files.createDirectories(manifestoFile.getParent());
        Files.writeString(manifestoFile, JSON);
        System.out.println("Successfully generated manifesto File: " + manifestoFile);

        return manifestoFile.toString();

    }


    public Resume generateResume() throws Exception {

        return resumeParser.generateResume(JSON);

    }

    public Resume generateTailoredResume(String jobDescription) throws Exception {

        String tailoredJSON = tailorManifesto(jobDescription);

        try {
            return resumeParser.generateResume(tailoredJSON);
        } catch (JsonProcessingException e) {
            System.out.println("Invalid JSON from ChatGPT:\n" + tailoredJSON);
            throw new Exception("ChatGPT's response wasn't valid resume JSON. Try generating again.");
        }

    }

    private String tailorManifesto(String jobDescription) throws Exception {

        String userMessage = "TARGETED JOB DESCRIPTION:\n" + jobDescription + "\nRESUME MANIFESTO:\n" + JSON;
        String result = gpt.sendPrompt(getSystemPrompt(tailorManifesto_SystemPromptFile), userMessage).strip();

        // Strip a ```json ... ``` code block if ChatGPT added one anyway
        if (result.startsWith("```")) {
            result = result.replaceFirst("^```[A-Za-z]*\\s*", "").replaceFirst("\\s*```$", "");
        }

        return result;
    }

    private String getSystemPrompt(String systemPromptFile) throws IOException {

        Path systemPromptPath = AppPaths.resolve(systemPromptFile);
        String systemPrompt = Files.readString(systemPromptPath);
        System.out.println("Successfully read manifesto system prompt: " + systemPromptPath);

        return systemPrompt;

    }

    public static ArrayList<String> listAllManifestoFiles() throws Exception {

        ArrayList<String> manifestos = new ArrayList<>();
        Path folder = AppPaths.resolve(manifestoFolder);

        if (!Files.isDirectory(folder)) return manifestos;

        try (Stream<Path> files = Files.list(folder)) {
            files.filter(file -> Files.isRegularFile(file) && file.getFileName().toString().toLowerCase().endsWith(".json"))
                .forEach(file -> manifestos.add(file.getFileName().toString()));
        }

        Collections.sort(manifestos);
        return manifestos;

    }

}
