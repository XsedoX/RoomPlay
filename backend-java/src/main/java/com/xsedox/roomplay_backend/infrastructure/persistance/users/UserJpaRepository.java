package com.xsedox.roomplay_backend.infrastructure.persistance.users;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.xsedox.roomplay_backend.domain.rooms.user_roles.UserRole;
import com.xsedox.roomplay_backend.domain.users.User;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * JpaUserRepository
 */
public interface UserJpaRepository extends JpaRepository<User, UserId> {
  @Query("""
      select u.userRole
      from Room r
      join r.members u
      where u.userId = :userId
      """)
  Optional<UserRole> findUserRoleById(@Param("userId") UserId userId);
}
