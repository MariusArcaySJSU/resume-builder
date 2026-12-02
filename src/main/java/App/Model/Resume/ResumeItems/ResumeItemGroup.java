package App.Model.Resume.ResumeItems;

import java.util.ArrayList;

public abstract class ResumeItemGroup extends ResumeItem {

    protected String groupName;             // section title on the resume
    protected String jsonKey;               // defaults to groupName in snake_case
    protected boolean smallText = false;    // mainly used in TechnicalSkillsGroup
    public ArrayList<ResumeItem> items;

    public String getGroupName() {
        return groupName;
    }

    @Override
    public boolean isValid() {

        for (ResumeItem item : items) {
            if (!item.isValid()) return false;
        }

        return true;

    }

    @Override
    public String toLatex() {

        // An empty section would be an empty list, which LaTeX rejects
        if (items.isEmpty()) return "";

        String itemsAppendedLatex = "";
        for (int i = 0; i < items.size(); ++i) {
            String itemLatex = items.get(i).toLatex();
            if (smallText) itemLatex += (i < items.size() - 1) ? " \\\\\n" : "\n";
            itemsAppendedLatex += indentText(2, itemLatex);
        }

        String latex;

        if (smallText) {

            latex =
                "\\section{" + groupName + "}\n" + //
                indentText(1, "\\begin{itemize}[leftmargin=0.15in, label={}]\n") + //
                indentText(2, "\\small{\\item{\n") + //
                indentText(3, itemsAppendedLatex) + "\n" + //
                indentText(2, "}}\n") + //;
                indentText(1, "\\end{itemize}\n");

        } else {

            latex =
                "\\section{" + groupName + "}\n" + //
                indentText(1, "\\resumeSubHeadingListStart\n") + //
                indentText(2, itemsAppendedLatex) + "\n" + //
                indentText(1, "\\resumeSubHeadingListEnd\n");

        }

        return latex;

    }

    @Override
    public String toJSON() {

        String itemsAppendedJSON = "";
        for (ResumeItem item : items) {
            itemsAppendedJSON += item.toJSON() + ",\n";
        }

        if (!itemsAppendedJSON.isBlank()) {
            itemsAppendedJSON = itemsAppendedJSON.substring(0, itemsAppendedJSON.length() - 2) + "\n";
        }

        String key = (jsonKey != null) ? jsonKey : groupName.toLowerCase().replace(" ", "_");

        String JSON =
                "\"" + key + "\": [\n" + //
                indentText(1, itemsAppendedJSON) + "\n" + //
                "]";

        return JSON;
    }

}
