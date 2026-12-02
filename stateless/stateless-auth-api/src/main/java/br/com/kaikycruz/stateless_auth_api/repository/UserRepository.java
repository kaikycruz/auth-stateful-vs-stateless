package br.com.kaikycruz.stateless_auth_api.repository;

import br.com.kaikycruz.stateless_auth_api.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByUsername(String username);
}
