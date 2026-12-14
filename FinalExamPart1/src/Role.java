package src;

public class Role {

    private int id;
    private String name;
    private String description;
    private int accessLevel;          // 1 = lowest (guest), 10 = highest (admin)
    private boolean canManageCourses;

    public Role(String name, String description, int accessLevel, boolean canManageCourses) {
        this.name = name;
        this.description = description;
        this.accessLevel = accessLevel;
        this.canManageCourses = canManageCourses;
    }

    public Role(int id, String name, String description, int accessLevel, boolean canManageCourses) {
        this(name, description, accessLevel, canManageCourses);
        this.id = id;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getAccessLevel() { return accessLevel; }
    public void setAccessLevel(int accessLevel) { this.accessLevel = accessLevel; }

    public boolean isCanManageCourses() { return canManageCourses; }
    public void setCanManageCourses(boolean canManageCourses) { this.canManageCourses = canManageCourses; }

    @Override
    public String toString() {
        return String.format("#%-3d %-20s level=%-2d manage courses=%-5s %s",
                id, name, accessLevel, canManageCourses, description == null ? "" : description);
    }
}
