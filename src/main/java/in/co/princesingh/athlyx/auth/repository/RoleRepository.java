package in.co.princesingh.athlyx.auth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import in.co.princesingh.athlyx.auth.models.Role;

public interface RoleRepository extends JpaRepository<Role,Long> {
	Optional<Role> findByName(String name);
}
