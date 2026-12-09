package com.indentia.backend.user;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    @Query("SELECT u FROM User u WHERE LOWER(u.email) IN :emails")
    List<User> findAllByEmailLowerIn(@Param("emails") Collection<String> emails);

    boolean existsByEmailIgnoreCase(String email);
}
