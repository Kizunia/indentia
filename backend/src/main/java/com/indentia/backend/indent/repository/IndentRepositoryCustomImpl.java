package com.indentia.backend.indent.repository;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

import org.springframework.data.jpa.domain.Specification;

import com.indentia.backend.indent.entity.Indent;

class IndentRepositoryCustomImpl implements IndentRepositoryCustom {

    private final EntityManager entityManager;

    IndentRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public List<Long> findIdsNewestFirst(Specification<Indent> spec) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<Indent> root = query.from(Indent.class);
        query.select(root.<Long>get("id"));
        var predicate = spec.toPredicate(root, query, cb);
        if (predicate != null) {
            query.where(predicate);
        }
        query.orderBy(cb.desc(root.get("indentDate")), cb.desc(root.get("id")));
        return entityManager.createQuery(query).getResultList();
    }

    @Override
    public List<String> findDistinctCreators(Specification<Indent> spec) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<String> query = cb.createQuery(String.class);
        Root<Indent> root = query.from(Indent.class);
        query.select(root.<String>get("createdBy")).distinct(true);
        var predicate = spec.toPredicate(root, query, cb);
        if (predicate != null) {
            query.where(predicate);
        }
        query.orderBy(cb.asc(root.get("createdBy")));
        return entityManager.createQuery(query).getResultList();
    }
}
