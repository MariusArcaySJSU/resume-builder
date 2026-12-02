package App.Model.LatexCompiler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import App.AppPaths;

public class LatexCompiler {

    // Relative to the project root; pdflatex runs with the project root as its working directory
    private static final String resumeFolder = "resume/";
    private static final String outputFolder = resumeFolder + "output/";

    private static List<String> compilerCommand() {
        String osName = System.getProperty("os.name").toLowerCase();
        List<String> command = new ArrayList<>();

        if (osName.contains("win")) {
            command.add(AppPaths.resolve("tools/TinyTeX/bin/windows/pdflatex.exe").toString());
        } else if (osName.contains("mac")) {
            Path userTinyTex = Path.of(System.getProperty("user.home"), "Library", "TinyTeX",
                    "bin", "universal-darwin", "pdflatex");
            if (isUsableExecutable(userTinyTex)) {
                command.add(userTinyTex.toString());
                return command;
            }

            Path bundledPdflatex = AppPaths.resolve("tools/TinyTeX/bin/universal-darwin/pdflatex");
            if (isUsableExecutable(bundledPdflatex)) {
                command.add(bundledPdflatex.toString());
                return command;
            }

            Path bundledPdftex = AppPaths.resolve("tools/TinyTeX/bin/universal-darwin/pdftex");
            if (isUsableExecutable(bundledPdftex)) {
                command.add(bundledPdftex.toString());
                command.add("-fmt=pdflatex");
                return command;
            }
        } else {
            command.add(AppPaths.resolve("tools/TinyTeX/bin/x86_64-linux/pdflatex").toString());
        }

        if (!command.isEmpty() && isUsableExecutable(Path.of(command.get(0)))) {
            return command;
        }

        command.clear();
        command.add("pdflatex");
        return command;
    }

    private static boolean isUsableExecutable(Path path) {
        try {
            return Files.isExecutable(path) && Files.size(path) > 100;
        } catch (IOException exception) {
            return false;
        }
    }

    public String saveLatexFile(String sanitizedCandidateName, String latex) throws IOException {

        // Generates output folder if doesn't exists
        Files.createDirectories(AppPaths.resolve(outputFolder));

        Path latexFile = AppPaths.resolve(outputFolder + sanitizedCandidateName + ".tex");
        Files.writeString(latexFile, latex);
        System.out.println("Successfully saved Latex File: " + latexFile);

        return latexFile.toString();

    }

    /** Compiles resume/output/{name}.tex and returns the absolute path of the generated PDF. */
    public String compile(String sanitizedCandidateName) throws Exception {

        Path pdfFile = AppPaths.resolve(outputFolder + sanitizedCandidateName + ".pdf");

        // Remove the previous PDF so a failed compile can't be mistaken for a successful one
        try {
            Files.deleteIfExists(pdfFile);
        } catch (IOException e) {
            throw new Exception("Couldn't replace " + pdfFile.getFileName() + ". Is it open in another program?");
        }

        List<String> command = compilerCommand();
        command.add("-output-directory=" + outputFolder);
        command.add("-interaction=nonstopmode"); // don't stop and wait for input on errors
        command.add(outputFolder + sanitizedCandidateName + ".tex");

        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(AppPaths.ROOT.toFile());
        pb.redirectErrorStream(true);

        Process p;
        try {
            p = pb.start();
        } catch (IOException e) {
            throw new Exception("Couldn't run pdflatex. Make sure TinyTeX is installed.\n" + e.getMessage());
        }

        // Read and capture the console output text
        String logOutput;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            logOutput = reader.lines().collect(Collectors.joining("\n"));
        }

        p.waitFor(); // some errors still generate .pdf, so we don't use error code to determine the compile failed

        if (!Files.exists(pdfFile)) {
            System.out.println("Latex Compilation failed:\n" + logOutput);
            throw new Exception("LaTeX compilation failed:\n" + summarizeLog(logOutput));
        }

        System.out.println("Successfully compiled Latex File: " + pdfFile);

        return pdfFile.toString();

    }

    // Pulls the error lines (starting with "!") out of the pdflatex log, or its last lines if there are none
    private static String summarizeLog(String log) {
        List<String> lines = log.lines().collect(Collectors.toList());
        StringBuilder errors = new StringBuilder();

        for (int i = 0; i < lines.size(); ++i) {
            if (lines.get(i).startsWith("!")) {
                errors.append(lines.get(i)).append('\n');
                if (i + 1 < lines.size()) errors.append(lines.get(i + 1)).append('\n');
            }
        }

        if (errors.length() == 0) {
            return String.join("\n", lines.subList(Math.max(0, lines.size() - 15), lines.size()));
        }

        return errors.toString().strip();
    }

}
