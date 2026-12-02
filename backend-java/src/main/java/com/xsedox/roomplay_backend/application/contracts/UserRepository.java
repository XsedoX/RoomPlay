package com.xsedox.roomplay_backend.application.contracts;

import com.xsedox.roomplay_backend.application.contracts.base.AbstractRepository;
import com.xsedox.roomplay_backend.domain.rooms.user_roles.UserRole;
import com.xsedox.roomplay_backend.domain.users.User;
import com.xsedox.roomplay_backend.domain.users.UserId;

/**
 * UserRepository
 */
public interface UserRepository extends AbstractRepository<User, UserId> {
  UserRole findUserRoleById(UserId userId);
}
