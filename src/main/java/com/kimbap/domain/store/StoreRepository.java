package com.kimbap.domain.store;

import java.util.List;
import java.util.Optional;

public interface StoreRepository {
    // 점포 데이터를 저장소에 저장
    void save(Store store);

    // ID로 특정 점포 검색
    Optional<Store> findById(Long id);

    // 저장소에 있는 모든 점포 리스트 반환
    List<Store> findAll();
}
