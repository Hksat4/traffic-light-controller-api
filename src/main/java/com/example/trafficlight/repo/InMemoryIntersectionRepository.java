package com.example.trafficlight.repo;

import com.example.trafficlight.domain.Intersection;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryIntersectionRepository implements IntersectionRepository {

    private final ConcurrentHashMap<String, Intersection> store = new ConcurrentHashMap<>();

    @Override
    public Intersection save(Intersection intersection) {
        store.put(intersection.id(), intersection);
        return intersection;
    }

    @Override
    public Optional<Intersection> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Intersection> findAll() {
        return new ArrayList<>(store.values());
    }
}
