package com.kimbap.domain.user;

public class Role {
    private final Long id;          // 권한 고유 ID
    private final String roleName;  // 권한 이름 (예: "CUSTOMER", "OWNER", "ADMIN")

    public Role(Long id, String roleName) {
        this.id = id;
        this.roleName = roleName;
    }

    public Long getId() { return id; }
    public String getRoleName() { return roleName; }

    @Override
    public String toString() {
        return "Role{id=" + id + ", roleName'" + roleName + "'}";
    }
}
