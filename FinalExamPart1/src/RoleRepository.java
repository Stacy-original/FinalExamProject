package src;

import java.util.List;
import java.util.Optional;

public interface RoleRepository {

    List<Role> findAll();

    Optional<Role> findById(int id);

    Role create(Role role);

    void update(Role role);

    void deleteById(int id);
}
