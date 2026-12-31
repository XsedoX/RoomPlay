package com.xsedox.roomplay_backend.infrastructure.persistance.users;

import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.xsedox.roomplay_backend.application.contracts.UserRepository;
import com.xsedox.roomplay_backend.domain.rooms.user_roles.UserRole;
import com.xsedox.roomplay_backend.domain.users.User;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * UserConcreteRepository
 */
@Repository
public class UserConcreteRepository implements UserRepository {
  private final UserJpaRepository userJpaRepository;

  public UserConcreteRepository(UserJpaRepository userJpaRepository) {
    this.userJpaRepository = userJpaRepository;
  }

  @Override
  @Transactional
  public User save(User entity) {
    return userJpaRepository.save(entity);
  }

  @Override
  @Transactional
  public void delete(User entity) {
    userJpaRepository.delete(entity);
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<User> findById(UserId id) {
    return userJpaRepository.findById(id);
  }

  @Override
  @Transactional(readOnly = true)
  public UserRole findUserRoleById(UserId userId) {
    var userRoleOpt = userJpaRepository.findUserRoleById(userId);
    if (userRoleOpt.isEmpty()) {
      return UserRole.INITIATED;
    }
    return userRoleOpt.get();
  }
}
