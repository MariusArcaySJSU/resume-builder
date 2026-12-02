package App.Model.Resume.ResumeItems;

import java.util.ArrayList;

public class ProjectGroup extends ResumeItemGroup {
    
    public ProjectGroup(ArrayList<Project> projectList) {
        super.groupName = "Projects";
        super.jsonKey = "project"; // kept for compatibility with existing manifestos
        super.items = new ArrayList<>(projectList);
    }
}
