package com.kimbap.domain.store;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class MemoryStoreRepository implements StoreRepository {
    // 가상 데이터베이스 저장 공간
    private static final Map<Long, Store> database = new ConcurrentHashMap<>();

    @Override
    public void save(Store store) {
        database.put(store.getId(), store);
    }

    @Override
    public Optional<Store> findById(Long id) {
        // 지정된 값이 null이 아니면 해당 값을 설명하는 객체를 반환, 그렇지 않으면 빈 객체를 반환
        return Optional.ofNullable(database.get(id));
    }

    @Override
    public List<Store> findAll() {
        return new ArrayList<>(database.values());
    }
}
