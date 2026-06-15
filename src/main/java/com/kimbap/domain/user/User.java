package com.kimbap.domain.user;

public class User {
    private final Long id;          // 유저 고유 ID
    private final String loginId;   // 로그인 아이디
    private final String password;  // 비밀번호
    private final String name;      // 사용자 이름
    private final Long roleId;      // 소속 권한 ID

    public User(Long id, String loginId, String password, String name, Long roleId) {
        this.id = id;
        this.loginId = loginId;
        this.password = password;
        this.name = name;
        this.roleId = roleId;
    }

    // 데이터 조회를 위한 Getter 메서드들
    public Long getId() { return id; }
    public String getLoginId() { return loginId; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public Long getRoleId() { return roleId; }

    @Override
    public String toString() {
        return "User{id=" + id + ", loginId='" + loginId + "', name='" + name + "', roleId=" + roleId + "}";
    }
}
