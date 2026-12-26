package com.sodak.platform.domain.repository;

import com.sodak.platform.domain.entity.Role;
import com.sodak.platform.domain.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmail(String email);

    @Query("SELECT u FROM User u WHERE u.email = :email AND u.deletedAt IS NULL")
    Optional<User> findActiveByEmail(@Param("email") String email);

    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.roleName = :roleName AND u.deletedAt IS NULL")
    List<User> findByRoleName(@Param("roleName") Role.RoleName roleName);

    Page<User> findByAccountStatus(User.AccountStatus accountStatus, Pageable pageable);

    Page<User> findByAccountStatusAndDeletedAtIsNull(User.AccountStatus accountStatus, Pageable pageable);

    Page<User> findByDeletedAtIsNull(Pageable pageable);

    Page<User> findByRolesContaining(Role role, Pageable pageable);
}