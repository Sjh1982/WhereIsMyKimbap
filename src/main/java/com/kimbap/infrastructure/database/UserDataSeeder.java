package com.kimbap.infrastructure.database;

import com.kimbap.domain.user.User;
import com.kimbap.domain.user.UserRepository;

public class UserDataSeeder {
    private final UserRepository userRepository;

    public UserDataSeeder(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void seedDefaultUser() {
        if (!userRepository.isEmpty()) {
            return;
        }
        userRepository.save(new User(1L, "user1", "1234", "기본 사용자", 1L));
        System.out.println("👤 [User Seeder] 기본 사용자 생성 완료: user1 / 1234");
    }
}
