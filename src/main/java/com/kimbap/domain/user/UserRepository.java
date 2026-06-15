package com.kimbap.domain.user;

import java.util.Optional;

public interface UserRepository {
    void save(User user);

    Optional<User> findByLoginId(String loginId);

    boolean isEmpty();
}
