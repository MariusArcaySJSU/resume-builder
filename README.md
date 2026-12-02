# Resume Builder

A JavaFX app for entering your resume details once and generating a LaTeX/PDF resume from them, with an optional version tailored to a job description using the OpenAI API.

## Requirements

- JDK 24 or newer (JavaFX 26 will not run on JDK 17 or 21)
- Maven 3.9 or newer
- LaTeX for PDF output
  - Windows uses the bundled TinyTeX in `tools/`
  - macOS uses TinyTeX from `~/Library/TinyTeX` if installed, otherwise the bundled copy
  - Linux needs TeX Live installed so `pdflatex` is on the PATH
- An OpenAI API key, only for tailored resumes

## Run

From the project root:

```
mvn clean compile
mvn exec:java -Dexec.mainClass=App.Launcher
```

Always run from the project root, since file paths are relative to it.

## API key

Create a `.env` file in the project root containing `OPENAI_API_KEY=your-key`, or enter the key when the app asks (also under Edit > Edit API Key). Click Cancel to skip it and use raw resumes only.

## Output

PDFs are saved to `resume/output/`. Saved resumes are stored as JSON in `resume/manifestos/`.

## Tests

```
mvn test
```
