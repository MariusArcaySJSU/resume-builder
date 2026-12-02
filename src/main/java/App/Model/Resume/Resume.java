package App.Model.Resume;

import java.io.IOException;
import java.nio.file.Files;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Locale;

import App.AppPaths;
import App.Model.LatexCompiler.LatexCompiler;
import App.Model.Resume.ResumeItems.EducationGroup;
import App.Model.Resume.ResumeItems.ExperienceGroup;
import App.Model.Resume.ResumeItems.Header;
import App.Model.Resume.ResumeItems.ProjectGroup;
import App.Model.Resume.ResumeItems.ResumeItem;
import App.Model.Resume.ResumeItems.ResumeItemGroup;
import App.Model.Resume.ResumeItems.TechnicalSkillsGroup;

public class Resume {

    private final ArrayList<ResumeItem> items = new ArrayList<>();

    private final Header header;
    private final EducationGroup educationGroup;
    private final ExperienceGroup experienceGroup;
    private final ProjectGroup projectGroup;
    private final TechnicalSkillsGroup technicalSkillsGroup;

    private final LatexCompiler latexCompiler = new LatexCompiler();
    private final String preambleFile = "resume/resources/jakes_resume_preamble.tex";
    private final String preambleLatex;

    public Resume(
        Header header,
        EducationGroup educationGroup,
        ExperienceGroup experienceGroup,
        ProjectGroup projectGroup,
        TechnicalSkillsGroup technicalSkillsGroup)
    throws IOException {

        preambleLatex = Files.readString(AppPaths.resolve(preambleFile));

        items.add(header);
        items.add(educationGroup);
        items.add(experienceGroup);
        items.add(projectGroup);
        items.add(technicalSkillsGroup);

        this.header = header;
        this.educationGroup = educationGroup;
        this.experienceGroup = experienceGroup;
        this.projectGroup = projectGroup;
        this.technicalSkillsGroup = technicalSkillsGroup;

    }

    public ArrayList<String> getInvalid() {

        ArrayList<String> invalid = new ArrayList<>();

        for (ResumeItem item : items) {
            if (!item.isValid()) {
                invalid.add(item instanceof ResumeItemGroup ? ((ResumeItemGroup) item).getGroupName() : "Personal Information");
            }
        }

        return invalid;

    }

    public boolean isValid() {

        for (ResumeItem item : items) {
            if (!item.isValid()) {
                return false;
            }
        }

        return true;

    }

    public String compile() throws Exception {

        String bodyLatex = "";

        for (ResumeItem item : items) {
            bodyLatex += item.toLatex() + "\n";
        }

        String latex = preambleLatex + "\n\\begin{document}\n" + bodyLatex + "\\end{document}\n";

        latexCompiler.saveLatexFile(getSanitizedCandidateName(), latex);
        return latexCompiler.compile(getSanitizedCandidateName());

    }

    public ArrayList<ResumeItem> getItems() {
        return new ArrayList<>(items);
    }

    public Header getHeader() {
        return header;
    }

    public EducationGroup getEducationGroup() {
        return educationGroup;
    }

    public ExperienceGroup getExperienceGroup() {
        return experienceGroup;
    }

    public ProjectGroup getProjectGroup() {
        return projectGroup;
    }

    public TechnicalSkillsGroup getTechnicalSkillsGroup() {
        return technicalSkillsGroup;
    }

    public String getSanitizedCandidateName() {
        return sanitizeFileName(header.name);
    }

    /** "José O'Brien" -> "jose_o_brien". Only a-z, 0-9 and underscores, so it's safe for file paths and pdflatex. */
    public static String sanitizeFileName(String name) {
        String ascii = Normalizer.normalize(name, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String sanitized = ascii.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");

        // Names with no latin letters (e.g. 李雷) still need a usable file name
        if (sanitized.isEmpty() && !name.isBlank()) sanitized = "resume";

        return sanitized;
    }

}
