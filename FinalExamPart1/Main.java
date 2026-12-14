import src.*;

import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

public class Main {

    private static final Properties env = new Properties();
    private static RoleRepository postgres;
    private static RoleRepository mongo;
    private static RoleService service;
    private static String dbName;

    public static void main(String[] args) throws IOException {
        try (FileReader reader = new FileReader(".env")) {
            env.load(reader);
        }

        if (args.length > 0) {
            connect(args[0].equalsIgnoreCase("mongo"));
        } else {
            chooseDatabase();
        }

        System.out.println("Welcome to LMS Roles!");
        mainMenu();
    }

    private static void mainMenu() {
        while (true) {
            System.out.println("\n=== Main Menu (" + dbName + ") ===");
            System.out.println("1. List roles");
            System.out.println("2. Find role by ID");
            System.out.println("3. Add role");
            System.out.println("4. Update role");
            System.out.println("5. Delete role");
            System.out.println("6. Switch database");
            System.out.println("0. Exit");

            int choice = Helper.readInt("Choose: ", 0, 6);
            if (choice == 0) {
                System.out.println("Exiting...");
                return;
            }

            // a database or validation error should not close the program
            try {
                switch (choice) {
                    case 1 -> listRoles();
                    case 2 -> findRole();
                    case 3 -> createRole();
                    case 4 -> updateRole();
                    case 5 -> deleteRole();
                    case 6 -> chooseDatabase();
                }
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void chooseDatabase() {
        System.out.println("\n1. PostgreSQL");
        System.out.println("2. MongoDB");
        connect(Helper.readInt("Database: ", 1, 2) == 2);
    }

    // each repository is created the first time it is chosen and reused after that
    private static void connect(boolean useMongo) {
        if (useMongo && mongo == null) {
            mongo = new MongoRoleRepository(
                    env.getProperty("MONGO_URI"),
                    env.getProperty("MONGO_DB"));
        }
        if (!useMongo && postgres == null) {
            postgres = new PostgresRoleRepository(
                    env.getProperty("POSTGRES_URL"),
                    env.getProperty("POSTGRES_USER"),
                    env.getProperty("POSTGRES_PASSWORD"));
        }

        service = new RoleService(useMongo ? mongo : postgres);
        dbName = useMongo ? "MongoDB" : "PostgreSQL";
        System.out.println("Using " + dbName);
    }

    private static void listRoles() {
        List<Role> roles = service.getAllRoles();
        if (roles.isEmpty()) {
            System.out.println("No roles found.");
            return;
        }

        System.out.println("\n=== Roles ===");
        roles.forEach(System.out::println);
    }

    private static void findRole() {
        int id = Helper.readInt("Role ID: ", 1, Integer.MAX_VALUE);
        Optional<Role> role = service.getRole(id);

        if (role.isPresent()) {
            System.out.println(role.get());
        } else {
            System.out.println("Role not found.");
        }
    }

    private static void createRole() {
        String name = Helper.readText("Name: ");
        String description = Helper.readOptional("Description: ");
        int level = Helper.readInt("Access level (1-10): ", 1, 10);
        boolean canManage = Helper.readYesNo("Can manage courses? (y/n): ");

        Role role = service.createRole(new Role(name, description, level, canManage));
        System.out.println("Role added. ID: " + role.getId());
    }

    private static void updateRole() {
        int id = Helper.readInt("Role ID: ", 1, Integer.MAX_VALUE);
        Optional<Role> found = service.getRole(id);

        if (found.isEmpty()) {
            System.out.println("Role not found.");
            return;
        }

        Role role = found.get();
        System.out.println(role);
        System.out.println("Press Enter to keep the current value.");

        String name = Helper.readOptional("Name [" + role.getName() + "]: ");
        if (!name.isEmpty()) {
            role.setName(name);
        }

        String description = Helper.readOptional("Description [" + role.getDescription() + "]: ");
        if (!description.isEmpty()) {
            role.setDescription(description);
        }

        int level = role.getAccessLevel();
        role.setAccessLevel(Helper.readInt("Access level (1-10) [" + level + "]: ", 1, 10, level));

        boolean canManage = role.isCanManageCourses();
        String current = canManage ? "y" : "n";
        role.setCanManageCourses(Helper.readYesNo("Can manage courses? (y/n) [" + current + "]: ", canManage));

        service.updateRole(role);
        System.out.println("Role updated:");
        System.out.println(role);
    }

    private static void deleteRole() {
        int id = Helper.readInt("Role ID: ", 1, Integer.MAX_VALUE);
        Optional<Role> role = service.getRole(id);

        if (role.isEmpty()) {
            System.out.println("Role not found.");
            return;
        }

        System.out.println(role.get());
        if (!Helper.readYesNo("Delete this role? (y/n): ")) {
            System.out.println("Cancelled.");
            return;
        }

        service.deleteRole(id);
        System.out.println("Role deleted.");
    }
}
