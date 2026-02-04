package com.example.trafficlight.repo;

import com.example.trafficlight.domain.Intersection;

import java.util.List;
import java.util.Optional;

public interface IntersectionRepository {
    Intersection save(Intersection intersection);
    Optional<Intersection> findById(String id);
    List<Intersection> findAll();
}
