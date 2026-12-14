package src;

import java.util.List;
import java.util.Optional;

// Business logic for roles. It works with any RoleRepository, so switching databases needs no change here.
public class RoleService {

    private final RoleRepository repository;

    public RoleService(RoleRepository repository) {
        this.repository = repository;
    }

    public List<Role> getAllRoles() {
        return repository.findAll();
    }

    public Optional<Role> getRole(int id) {
        return repository.findById(id);
    }

    public Role createRole(Role role) {
        validate(role);
        return repository.create(role);
    }

    public void updateRole(Role role) {
        validate(role);
        repository.update(role);
    }

    public void deleteRole(int id) {
        repository.deleteById(id);
    }

    private void validate(Role role) {
        if (role.getName().isBlank()) {
            throw new IllegalArgumentException("Role name can't be empty");
        }
        if (role.getName().length() > 50) {
            throw new IllegalArgumentException("Role name is too long (max 50 characters)");
        }
        if (role.getAccessLevel() < 1 || role.getAccessLevel() > 10) {
            throw new IllegalArgumentException("Access level must be from 1 to 10");
        }
    }
}
