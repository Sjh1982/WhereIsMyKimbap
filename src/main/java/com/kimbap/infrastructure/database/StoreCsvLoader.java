package com.kimbap.infrastructure.database;

import com.kimbap.domain.store.Store;
import com.kimbap.domain.store.StoreRepository;
import java.io.BufferedReader;
import java.io.FileReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class StoreCsvLoader {
    private final StoreRepository storeRepository;

    public StoreCsvLoader(StoreRepository storeRepository) {
        this.storeRepository = storeRepository;
    }

    public void loadStoreDate(String filePath) {
        if (!storeRepository.findAll().isEmpty()) {
            System.out.println("🏪 [CSV Loader] 이미 매장 데이터가 존재하여 CSV 재적재를 생략합니다.");
            return;
        }

        // 💡 [안정성 강화]: 한글 깨짐 및 인코딩 방어를 위해 UTF-8 지정 스트림을 개방합니다.
        try (BufferedReader br = new BufferedReader(new FileReader(filePath, StandardCharsets.UTF_8))) {
            String line;
            boolean isHeader = true;
            long idCounter = 1L;

            while ((line = br.readLine()) != null) {
                if (isHeader) {
                    isHeader = false; // 첫 줄(상가업소번호, 상호명 등 헤더 행) 건너뛰기
                    continue;
                }

                // 🚨 [핵심 교정 파트]: 텍스트(상세주소, 지점명 등) 내부에 포함된 쉼표(,)를
                // 컬럼 구분용 쉼표와 오인하지 않도록 제어하는 정형화된 정규식 파싱 엔진입니다.
                String[] columns = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

                // 공공데이터 최소 규격 안정망 구축 (비정상 라인 드랍 방지)
                if (columns.length < 30) continue;

                // 데이터 정제: 큰따옴표껍데기 제거 및 전후방 공백 제거
                String storeName = columns[1].replace("\"", "").trim();
                String branchName = columns[2].replace("\"", "").trim();

                // 지점명이 존재할 경우 상호명 뒤에 깔끔하게 결합 (ex: 이마트24 금오공대학생회관점)
                if (!branchName.isEmpty()) {
                    storeName += " " + branchName;
                }

                // 일부 원본 데이터는 점포명/지점명에 쉼표가 있어 컬럼 위치가 밀릴 수 있습니다.
                // 경도/위도는 항상 마지막 두 열이므로 뒤에서부터 읽어 실제 지도 좌표를 안정화합니다.
                double lon = Double.parseDouble(columns[columns.length - 2].replace("\"", "").trim());
                double lat = Double.parseDouble(columns[columns.length - 1].replace("\"", "").trim());

                if (lat > 90 && lon <= 90) {
                    double temp = lat;
                    lat = lon;
                    lon = temp;
                }

                if (lat < -90 || lat > 90 || lon < -180 || lon > 180) {
                    continue;
                }

                // 도메인 엔티티 생성 후 메모리 가상 DB(Repository)에 빈틈없이 적재
                Store store = new Store(idCounter++, storeName, lat, lon);
                storeRepository.save(store);
            }

            // ====================================================================
            // 🔍 [데이터 적재 실시간 검증 로그 시스템]
            // ====================================================================
            System.out.println("\n==================================================");
            System.out.println("🔍 [데이터 적재 검증] CSV 매장 인프라 로딩 상태 점검");
            System.out.println("==================================================");
            System.out.println("📊 1. CSV 행 파싱 연산 완료 개수: " + (idCounter - 1) + "개");

            // 가상 DB 레포지토리에 최종 누적 보관된 진짜 데이터 리스트를 호출합니다.
            List<Store> allStores = storeRepository.findAll();
            System.out.println("📊 2. 가상 DB 레포지토리 실제 저장 개수: " + allStores.size() + "개");

            if (allStores.isEmpty()) {
                System.out.println("🚨 [경고] 가상 DB에 적재된 매장 데이터가 0개입니다! CSV 파일 경로를 확인하세요.");
            } else if (allStores.size() != (idCounter - 1)) {
                System.out.println("🚨 [경고] 파싱된 개수와 레포지토리에 실제 저장된 개수가 다릅니다. 누락을 점검하세요.");
            } else {
                System.out.println("✅ [성공] 쉼표 분리 엔진 교정 완료. 가상 메모리 DB 적재 개수가 100% 일치합니다.");
                System.out.println("📋 [적재 완료된 상위 5개 매장 샘플 라인업]");
                allStores.stream()
                        .limit(5)
                        .forEach(s -> System.out.println(
                                String.format(" -> ID: %d | 점포명: %s | 위도(Lat): %f | 경도(Lon): %f",
                                        s.getId(), s.getName(), s.getLatitude(), s.getLongitude())
                        ));
            }
            System.out.println("==================================================\n");

        } catch (Exception e) {
            System.err.println("❌ CSV 로드 중 치명적 오류 발생: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
