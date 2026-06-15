package com.kimbap.infrastructure.database;

import java.util.List;

public class ConvenienceProductCatalog {
    public record ProductSpec(String name, int price, boolean rare) {
    }

    public List<ProductSpec> normalProducts() {
        return List.of(
                new ProductSpec("정통 참치김밥", 3200, false),
                new ProductSpec("매콤 불고기김밥", 3500, false),
                new ProductSpec("치즈 삼각김밥", 1700, false),
                new ProductSpec("제육 도시락", 5200, false),
                new ProductSpec("햄치즈 샌드위치", 3600, false),
                new ProductSpec("컵라면 소컵", 1400, false),
                new ProductSpec("컵라면 큰컵", 1900, false),
                new ProductSpec("감자칩 오리지널", 1700, false),
                new ProductSpec("초코바", 1200, false),
                new ProductSpec("민트 젤리", 1500, false),
                new ProductSpec("생수 500ml", 900, false),
                new ProductSpec("탄산수 레몬", 1300, false),
                new ProductSpec("아메리카노 캔커피", 1500, false),
                new ProductSpec("바나나우유", 1800, false),
                new ProductSpec("이온음료", 2000, false),
                new ProductSpec("두유", 1600, false),
                new ProductSpec("핫팩", 1000, false),
                new ProductSpec("휴대용 물티슈", 1200, false),
                new ProductSpec("여행용 칫솔세트", 2500, false),
                new ProductSpec("치약", 3500, false),
                new ProductSpec("마스크 5매입", 3000, false),
                new ProductSpec("밴드", 2500, false),
                new ProductSpec("소독 티슈", 2200, false),
                new ProductSpec("종량제 봉투 10L", 500, false),
                new ProductSpec("우산", 6500, false),
                new ProductSpec("건전지 AA 2입", 3200, false),
                new ProductSpec("C타입 충전 케이블", 5900, false),
                new ProductSpec("이어폰", 9900, false),
                new ProductSpec("보조배터리 5000mAh", 14900, false),
                new ProductSpec("USB 메모리 32GB", 8900, false),
                new ProductSpec("볼펜 3입", 1800, false),
                new ProductSpec("형광펜", 1200, false),
                new ProductSpec("미니 노트", 2000, false),
                new ProductSpec("A4 파일", 1500, false),
                new ProductSpec("택배 박스 소형", 1200, false),
                new ProductSpec("테이프", 1800, false),
                new ProductSpec("섬유탈취제", 5500, false),
                new ProductSpec("휴대용 세제", 2500, false),
                new ProductSpec("면도기", 4500, false),
                new ProductSpec("렌즈 세척액", 6500, false),
                new ProductSpec("스타킹", 3500, false),
                new ProductSpec("양말", 2900, false),
                new ProductSpec("반려동물 간식", 3200, false),
                new ProductSpec("고양이 캔", 2500, false),
                new ProductSpec("커피 필터", 2800, false),
                new ProductSpec("종이컵", 2000, false),
                new ProductSpec("일회용 숟가락", 1000, false),
                new ProductSpec("샐러드", 4500, false),
                new ProductSpec("삶은 달걀 2입", 1900, false),
                new ProductSpec("프로틴 음료", 2900, false)
        );
    }

    public List<ProductSpec> rareProducts() {
        return List.of(
                new ProductSpec("두바이 초콜릿", 6500, true),
                new ProductSpec("마라 로제 컵라면", 2800, true),
                new ProductSpec("트러플 감자칩", 3200, true),
                new ProductSpec("제로 하이볼향 음료", 2500, true),
                new ProductSpec("수박 식혜", 2200, true),
                new ProductSpec("한정판 캐릭터 키링", 7900, true),
                new ProductSpec("랜덤 포토카드 팩", 5900, true),
                new ProductSpec("미니 블루투스 스피커", 19900, true),
                new ProductSpec("급속 충전 어댑터", 12900, true),
                new ProductSpec("여행용 멀티 어댑터", 15900, true),
                new ProductSpec("프리미엄 숙취해소제", 5000, true),
                new ProductSpec("콜라겐 젤리", 2800, true),
                new ProductSpec("비건 단백질바", 3300, true),
                new ProductSpec("무설탕 아이스크림", 3500, true),
                new ProductSpec("향수 공병", 3900, true),
                new ProductSpec("휴대용 얼룩 제거펜", 4200, true),
                new ProductSpec("초소형 손전등", 6900, true),
                new ProductSpec("방수 파우치", 4900, true),
                new ProductSpec("캐리어 네임택", 3900, true),
                new ProductSpec("반려동물 배변봉투", 3500, true)
        );
    }
}
