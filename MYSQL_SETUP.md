# MySQL 실행 안내

1. MySQL에 DB와 계정을 준비합니다.

```sql
CREATE DATABASE kimbap_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'kimbap_user'@'localhost' IDENTIFIED BY '원하는_비밀번호';
GRANT ALL PRIVILEGES ON kimbap_db.* TO 'kimbap_user'@'localhost';
FLUSH PRIVILEGES;
```

2. `src/main/resources/db.properties`의 비밀번호를 실제 값으로 바꿉니다.

```properties
db.url=jdbc:mysql://localhost:3306/kimbap_db?serverTimezone=Asia/Seoul&characterEncoding=UTF-8
db.user=kimbap_user
db.password=원하는_비밀번호
```

3. 앱을 실행합니다. 시작 시 `schema.sql`을 읽어 필요한 테이블을 자동 생성하고, CSV 매장 데이터와 상품/재고 시더를 MySQL에 적재합니다.

```bash
mvn exec:java -Dexec.mainClass=com.kimbap.Main
```

4. MySQL 연결이 실패하면 콘솔에 `db.url`, `db.user`, MySQL 원인 메시지가 함께 출력됩니다. 비밀번호, 권한, DB 이름, MySQL 서버 실행 여부를 먼저 확인하세요.
