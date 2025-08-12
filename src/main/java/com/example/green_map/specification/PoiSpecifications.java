package com.example.green_map.specification;

import com.example.green_map.DTOs.PoiFilterDTO;
import com.example.green_map.entity.PointOfInterest;
import org.springframework.data.jpa.domain.Specification;

public class PoiSpecifications {

    public static Specification<PointOfInterest> filter(PoiFilterDTO filter) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();

            if (filter.getName() != null && !filter.getName().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("name")), "%" + filter.getName().toLowerCase() + "%"));
            }

            if (filter.getCategory() != null && !filter.getCategory().isBlank()) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("category"), filter.getCategory()));
            }

            if (filter.getSubCategory() != null && !filter.getSubCategory().isBlank()) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("subCategory"), filter.getSubCategory()));
            }

            if (filter.getDescription() != null && !filter.getDescription().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("description")), "%" + filter.getDescription().toLowerCase() + "%"));
            }

            if (filter.getAddress() != null && !filter.getAddress().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("address")), "%" + filter.getAddress().toLowerCase() + "%"));
            }

            if (filter.getUrl() != null && !filter.getUrl().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("url")), "%" + filter.getUrl().toLowerCase() + "%"));
            }

            if (filter.getEmail() != null && !filter.getEmail().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("email")), "%" + filter.getEmail().toLowerCase() + "%"));
            }

            if (filter.getPhoneNumber() != null && !filter.getPhoneNumber().isBlank()) {
                String normalizedPhone = normalizePhone(filter.getPhoneNumber());
                predicates = cb.and(predicates,
                        cb.like(cb.function("regexp_replace", String.class,
                                        root.get("phoneNumber"),
                                        cb.literal("[^0-9]"),
                                        cb.literal(""),
                                        cb.literal("g")),
                                "%" + normalizedPhone + "%"
                        )
                );
            }

            if (filter.getLongitude() != null && filter.getLongitude() != 0.0) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("longitude"), filter.getLongitude()));
            }

            if (filter.getLatitude() != null && filter.getLatitude() != 0.0) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("latitude"), filter.getLatitude()));
            }

            if (filter.getOpeningHours() != null && !filter.getOpeningHours().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("openingHours")), "%" + filter.getOpeningHours().toLowerCase() + "%"));
            }

            return predicates;
        };
    }

    private static String normalizePhone(String phone) {
        return phone.replaceAll("[^0-9]", "");
    }
}

