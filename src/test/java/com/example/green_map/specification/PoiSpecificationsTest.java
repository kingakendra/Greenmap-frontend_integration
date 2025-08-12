package com.example.green_map.specification;


import com.example.green_map.DTOs.PoiFilterDTO;
import com.example.green_map.entity.PointOfInterest;
import jakarta.persistence.criteria.*;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PoiSpecificationsTest {

    @Test
    public void testFilter_withNullFields_shouldReturnNonNullSpecification() {
        // Given
        PoiFilterDTO filter = new PoiFilterDTO();

        // When
        Specification<PointOfInterest> spec = PoiSpecifications.filter(filter);

        // Then
        assertNotNull(spec);


        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        CriteriaQuery<PointOfInterest> query = mock(CriteriaQuery.class);
        Root<PointOfInterest> root = mock(Root.class);


        when(cb.conjunction()).thenReturn(mock(jakarta.persistence.criteria.Predicate.class));
        when(cb.and(any(), any())).thenReturn(mock(jakarta.persistence.criteria.Predicate.class));
        when(cb.like(any(), anyString())).thenReturn(mock(jakarta.persistence.criteria.Predicate.class));
        when(cb.equal(any(), any())).thenReturn(mock(jakarta.persistence.criteria.Predicate.class));
        when(root.get(anyString())).thenReturn(mock(jakarta.persistence.criteria.Path.class));


        assertDoesNotThrow(() -> {
            var predicate = spec.toPredicate(root, query, cb);
            assertNotNull(predicate);
        });
    }

    @Test
    public void testFilter_withSomeFieldsSet_shouldReturnNonNullSpecification() {
        // Given
        PoiFilterDTO filter = new PoiFilterDTO();
        filter.setName("testName");
        filter.setCategory("testCategory");
        filter.setLatitude(10.0);
        filter.setLongitude(20.0);

        // When
        Specification<PointOfInterest> spec = PoiSpecifications.filter(filter);

        // Then
        assertNotNull(spec);

        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        CriteriaQuery<PointOfInterest> query = mock(CriteriaQuery.class);
        Root<PointOfInterest> root = mock(Root.class);

        when(cb.conjunction()).thenReturn(mock(jakarta.persistence.criteria.Predicate.class));
        when(cb.and(any(), any())).thenReturn(mock(jakarta.persistence.criteria.Predicate.class));
        when(cb.like(any(), anyString())).thenReturn(mock(jakarta.persistence.criteria.Predicate.class));
        when(cb.equal(any(), any())).thenReturn(mock(jakarta.persistence.criteria.Predicate.class));
        when(root.get(anyString())).thenReturn(mock(jakarta.persistence.criteria.Path.class));

        assertDoesNotThrow(() -> {
            var predicate = spec.toPredicate(root, query, cb);
            assertNotNull(predicate);
        });
    }

    @Test
    public void testFilter_withOnlyPhoneNumber_shouldNormalize() {
        // Given
        PoiFilterDTO filter = new PoiFilterDTO();
        filter.setPhoneNumber(" +(321)-555 0001 ");

        Specification<PointOfInterest> spec = PoiSpecifications.filter(filter);

        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        CriteriaQuery<PointOfInterest> query = mock(CriteriaQuery.class);
        Root<PointOfInterest> root = mock(Root.class);

        Predicate conjunction = mock(Predicate.class);
        Predicate phonePredicate = mock(Predicate.class);

        Path phonePath = mock(Path.class);
        Expression<String> regex = mock(Expression.class);
        Expression<String> empty = mock(Expression.class);
        Expression<String> g = mock(Expression.class);
        Expression<String> replacedExpr = mock(Expression.class);

        // When
        when(cb.conjunction()).thenReturn(conjunction);
        when(root.get(eq("phoneNumber"))).thenReturn(phonePath);
        when(cb.literal("[^0-9]")).thenReturn(regex);
        when(cb.literal("")).thenReturn(empty);
        when(cb.literal("g")).thenReturn(g);

        when(cb.function(eq("regexp_replace"), eq(String.class),
                eq(phonePath), eq(regex), eq(empty), eq(g))).thenReturn(replacedExpr);

        when(cb.like(eq(replacedExpr), eq("%3215550001%"))).thenReturn(phonePredicate);
        when(cb.and(conjunction, phonePredicate)).thenReturn(phonePredicate);

        Predicate result = spec.toPredicate(root, query, cb);

        // Then
        assertNotNull(result);
        verify(cb).like(replacedExpr, "%3215550001%");
    }


    @Test
    public void testFilter_withAllFieldsSet_shouldReturnNonNullSpecification() {
        // Given
        PoiFilterDTO filter = new PoiFilterDTO();
        filter.setName("testName");
        filter.setCategory("testCategory");
        filter.setLatitude(10.0);
        filter.setLongitude(20.0);
        filter.setPhoneNumber("1234567890");

        // When
        Specification<PointOfInterest> spec = PoiSpecifications.filter(filter);

        // Then
        assertNotNull(spec);

        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        CriteriaQuery<PointOfInterest> query = mock(CriteriaQuery.class);
        Root<PointOfInterest> root = mock(Root.class);

        when(cb.conjunction()).thenReturn(mock(Predicate.class));
        when(cb.and(any(), any())).thenReturn(mock(Predicate.class));
        when(cb.like(any(), anyString())).thenReturn(mock(Predicate.class));
        when(cb.equal(any(), any())).thenReturn(mock(Predicate.class));
        when(root.get(anyString())).thenReturn(mock(Path.class));

        assertDoesNotThrow(() -> {
            Predicate predicate = spec.toPredicate(root, query, cb);
            assertNotNull(predicate);
        });


    }
}



