package com.axog.crm.repository;

import com.axog.crm.entity.Contractor;
import com.axog.crm.enums.ContractorStatus;
import com.axog.crm.enums.PackagePlan;
import com.axog.crm.util.AddressSanitizer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Criteria API implementation matching contractors across both primary {@code district}
 * and comma-separated {@code serviceDistricts}.
 */
public class ContractorRepositoryImpl implements ContractorRepositoryCustom {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Page<Contractor> findWithFilters(
            String search, String district, ContractorStatus status,
            ContractorStatus paramActive, ContractorStatus paramExpired,
            String work, Boolean hasInterested, LocalDateTime fromDate, LocalDateTime toDate,
            boolean allDistricts, List<String> districts, Pageable pageable) {
        return findWithFilters(search, null, district, status, paramActive, paramExpired,
                work, hasInterested, fromDate, toDate, allDistricts, districts, pageable);
    }

    @Override
    public Page<Contractor> findWithFilters(
            String search, String state, String district, ContractorStatus status,
            ContractorStatus paramActive, ContractorStatus paramExpired,
            String work, Boolean hasInterested, LocalDateTime fromDate, LocalDateTime toDate,
            boolean allDistricts, List<String> districts, Pageable pageable) {

        CriteriaBuilder cb = em.getCriteriaBuilder();

        CriteriaQuery<Contractor> cq = cb.createQuery(Contractor.class);
        Root<Contractor> root = cq.from(Contractor.class);
        List<Predicate> predicates = buildFilterPredicates(
                root, cb, search, state, district, status, paramActive, paramExpired,
                work, hasInterested, fromDate, toDate, allDistricts, districts);
        cq.where(predicates.toArray(new Predicate[0]));

        List<Order> orders = new ArrayList<>();
        if (status == ContractorStatus.ACTIVE || status == ContractorStatus.LAZY_PROFILE) {
            orders.add(cb.asc(cb.coalesce(root.get("isLazy"), false)));
        }
        if (pageable != null && pageable.getSort().isSorted()) {
            for (Sort.Order o : pageable.getSort()) {
                if ("isLazy".equals(o.getProperty())) continue;
                Path<?> prop = root.get(o.getProperty());
                orders.add(o.isAscending() ? cb.asc(prop) : cb.desc(prop));
            }
        } else {
            orders.add(cb.desc(root.get("createdAt")));
        }
        cq.orderBy(orders);

        TypedQuery<Contractor> query = em.createQuery(cq);
        if (pageable != null && pageable.isPaged()) {
            query.setFirstResult((int) pageable.getOffset());
            query.setMaxResults(pageable.getPageSize());
        }
        List<Contractor> content = query.getResultList();

        if (pageable == null || pageable.isUnpaged()) {
            return new PageImpl<>(content);
        }

        CriteriaQuery<Long> countCq = cb.createQuery(Long.class);
        Root<Contractor> countRoot = countCq.from(Contractor.class);
        List<Predicate> countPreds = buildFilterPredicates(
                countRoot, cb, search, state, district, status, paramActive, paramExpired,
                work, hasInterested, fromDate, toDate, allDistricts, districts);
        countCq.select(cb.count(countRoot)).where(countPreds.toArray(new Predicate[0]));
        long total = em.createQuery(countCq).getSingleResult();

        return new PageImpl<>(content, pageable, total);
    }

    @Override
    public long countByFilters(
            ContractorStatus status, ContractorStatus paramActive, ContractorStatus paramExpired,
            boolean allDistricts, List<String> districts) {

        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Contractor> root = cq.from(Contractor.class);

        List<Predicate> preds = new ArrayList<>();
        if (status != null) {
            preds.add(buildStatusPredicate(root, cb, status, paramActive, paramExpired));
        }
        if (!allDistricts) {
            preds.add(buildDistrictScopePredicate(root, cb, districts));
        }
        cq.select(cb.count(root)).where(preds.toArray(new Predicate[0]));
        return em.createQuery(cq).getSingleResult();
    }

    @Override
    public long countTodayByStatus(ContractorStatus status, boolean allDistricts, List<String> districts) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Contractor> root = cq.from(Contractor.class);

        List<Predicate> preds = new ArrayList<>();
        preds.add(cb.equal(root.get("status"), status));
        preds.add(cb.greaterThanOrEqualTo(root.get("createdAt"), LocalDate.now().atStartOfDay()));
        if (!allDistricts) {
            preds.add(buildDistrictScopePredicate(root, cb, districts));
        }
        cq.select(cb.count(root)).where(preds.toArray(new Predicate[0]));
        return em.createQuery(cq).getSingleResult();
    }

    @Override
    public Page<Contractor> findUnpaidWithFilters(
            String search, String state, String district, String work, Boolean hasInterested,
            LocalDateTime fromDate, LocalDateTime toDate,
            boolean allDistricts, List<String> districts, Pageable pageable) {

        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Contractor> cq = cb.createQuery(Contractor.class);
        Root<Contractor> root = cq.from(Contractor.class);

        List<Predicate> preds = buildFilterPredicates(
                root, cb, search, state, district, null,
                ContractorStatus.ACTIVE, ContractorStatus.SUBSCRIPTION_EXPIRED,
                work, hasInterested, fromDate, toDate, allDistricts, districts);
        preds.add(buildUnpaidPredicate(root, cb));
        cq.where(preds.toArray(new Predicate[0]));

        List<Order> orders = new ArrayList<>();
        orders.add(cb.asc(cb.coalesce(root.get("isLazy"), false)));
        orders.add(cb.desc(root.get("createdAt")));
        cq.orderBy(orders);

        TypedQuery<Contractor> query = em.createQuery(cq);
        if (pageable != null && pageable.isPaged()) {
            query.setFirstResult((int) pageable.getOffset());
            query.setMaxResults(pageable.getPageSize());
        }
        List<Contractor> content = query.getResultList();
        if (pageable == null || pageable.isUnpaged()) {
            return new PageImpl<>(content);
        }

        CriteriaQuery<Long> countCq = cb.createQuery(Long.class);
        Root<Contractor> countRoot = countCq.from(Contractor.class);
        List<Predicate> countPreds = buildFilterPredicates(
                countRoot, cb, search, state, district, null,
                ContractorStatus.ACTIVE, ContractorStatus.SUBSCRIPTION_EXPIRED,
                work, hasInterested, fromDate, toDate, allDistricts, districts);
        countPreds.add(buildUnpaidPredicate(countRoot, cb));
        countCq.select(cb.count(countRoot)).where(countPreds.toArray(new Predicate[0]));
        long total = em.createQuery(countCq).getSingleResult();

        return new PageImpl<>(content, pageable, total);
    }

    @Override
    public long countUnpaid(boolean allDistricts, List<String> districts) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<Contractor> root = cq.from(Contractor.class);

        List<Predicate> preds = new ArrayList<>();
        preds.add(buildUnpaidPredicate(root, cb));
        if (!allDistricts) {
            preds.add(buildDistrictScopePredicate(root, cb, districts));
        }
        cq.select(cb.count(root)).where(preds.toArray(new Predicate[0]));
        return em.createQuery(cq).getSingleResult();
    }

    private Predicate buildUnpaidPredicate(Root<Contractor> root, CriteriaBuilder cb) {
        return cb.and(
                cb.or(
                        cb.equal(root.get("status"), ContractorStatus.ACTIVE),
                        cb.equal(root.get("status"), ContractorStatus.LAZY_PROFILE)
                ),
                cb.or(
                        cb.isTrue(root.get("leadsOnHold")),
                        cb.and(
                                cb.isNull(root.get("subscriptionExpiry")),
                                cb.or(
                                        cb.isNull(root.get("packagePlan")),
                                        cb.notEqual(root.get("packagePlan"), PackagePlan.FREE_5YEAR)
                                )
                        )
                )
        );
    }

    private List<Predicate> buildFilterPredicates(
            Root<Contractor> root, CriteriaBuilder cb,
            String search, String state, String district, ContractorStatus status,
            ContractorStatus paramActive, ContractorStatus paramExpired,
            String work, Boolean hasInterested, LocalDateTime fromDate, LocalDateTime toDate,
            boolean allDistricts, List<String> districts) {

        List<Predicate> preds = new ArrayList<>();

        if (search != null && !search.trim().isEmpty()) {
            String sl = "%" + search.trim().toLowerCase() + "%";
            String rawLike = "%" + search.trim() + "%";
            preds.add(cb.or(
                    cb.like(cb.lower(cb.coalesce(root.get("contractorName"), "")), sl),
                    cb.like(cb.coalesce(root.get("mobile"), ""), rawLike),
                    cb.like(cb.lower(cb.coalesce(root.get("firmName"), "")), sl)
            ));
        }

        if (state != null && !state.trim().isEmpty()) {
            String stLower = "%" + state.trim().toLowerCase() + "%";
            preds.add(cb.like(cb.lower(cb.coalesce(root.get("state"), "")), stLower));
        }

        if (district != null && !district.trim().isEmpty()) {
            String dl = "%" + district.trim().toLowerCase() + "%";
            String clean = AddressSanitizer.cleanDistrictName(district.trim());
            Predicate likeRaw = cb.or(
                    cb.like(cb.lower(cb.coalesce(root.get("district"), "")), dl),
                    cb.like(cb.lower(cb.coalesce(root.get("serviceDistricts"), "")), dl)
            );
            if (clean != null && !clean.trim().isEmpty() && !clean.trim().equalsIgnoreCase(district.trim())) {
                String cleanLike = "%" + clean.trim().toLowerCase() + "%";
                preds.add(cb.or(
                        likeRaw,
                        cb.like(cb.lower(cb.coalesce(root.get("district"), "")), cleanLike),
                        cb.like(cb.lower(cb.coalesce(root.get("serviceDistricts"), "")), cleanLike)
                ));
            } else {
                preds.add(likeRaw);
            }
        }

        if (status != null) {
            preds.add(buildStatusPredicate(root, cb, status, paramActive, paramExpired));
        }

        if (work != null && !work.trim().isEmpty()) {
            String wl = "%" + work.trim().toLowerCase() + "%";
            preds.add(cb.like(cb.lower(cb.coalesce(root.get("workCategories"), "")), wl));
        }

        if (hasInterested != null) {
            if (hasInterested) {
                preds.add(cb.greaterThan(root.get("totalInterestedLeads"), 0));
            } else {
                preds.add(cb.equal(root.get("totalInterestedLeads"), 0));
            }
        }

        if (fromDate != null) {
            preds.add(cb.greaterThanOrEqualTo(root.get("createdAt"), fromDate));
        }
        if (toDate != null) {
            preds.add(cb.lessThanOrEqualTo(root.get("createdAt"), toDate));
        }

        if (!allDistricts) {
            preds.add(buildDistrictScopePredicate(root, cb, districts));
        }

        return preds;
    }

    private Predicate buildStatusPredicate(
            Root<Contractor> root, CriteriaBuilder cb,
            ContractorStatus status, ContractorStatus paramActive, ContractorStatus paramExpired) {

        LocalDate today = LocalDate.now();
        if (status == paramActive) {
            return cb.and(
                    cb.equal(root.get("status"), status),
                    cb.or(
                            cb.greaterThanOrEqualTo(root.get("subscriptionExpiry"), today),
                            cb.equal(root.get("packagePlan"), PackagePlan.FREE_5YEAR),
                            cb.isNull(root.get("subscriptionExpiry"))
                    )
            );
        }
        if (status == ContractorStatus.LAZY_PROFILE) {
            return cb.or(
                    cb.equal(root.get("status"), ContractorStatus.LAZY_PROFILE),
                    cb.isTrue(root.get("isLazy"))
            );
        }
        if (status == paramExpired) {
            return cb.or(
                    cb.equal(root.get("status"), status),
                    cb.and(
                            cb.equal(root.get("status"), paramActive),
                            cb.isNotNull(root.get("subscriptionExpiry")),
                            cb.lessThan(root.get("subscriptionExpiry"), today),
                            cb.or(
                                    cb.isNull(root.get("packagePlan")),
                                    cb.notEqual(root.get("packagePlan"), PackagePlan.FREE_5YEAR)
                            )
                    )
            );
        }
        return cb.equal(root.get("status"), status);
    }

    private Predicate buildDistrictScopePredicate(
            Root<Contractor> root, CriteriaBuilder cb, List<String> districts) {

        List<String> tokens = AddressSanitizer.expandLowerDistrictTokens(districts);
        if (tokens.isEmpty()) {
            return cb.disjunction();
        }

        Expression<String> primaryDistLower = cb.lower(cb.trim(cb.coalesce(root.get("district"), "")));
        Expression<String> serviceDistLower = cb.lower(cb.coalesce(root.get("serviceDistricts"), ""));

        List<Predicate> ors = new ArrayList<>();
        for (String token : tokens) {
            ors.add(cb.equal(primaryDistLower, token));
            ors.add(cb.equal(cb.trim(serviceDistLower), token));
            ors.add(cb.like(serviceDistLower, token + ",%"));
            ors.add(cb.like(serviceDistLower, token + " ,%"));
            ors.add(cb.like(serviceDistLower, "%," + token + ",%"));
            ors.add(cb.like(serviceDistLower, "%," + token + " ,%"));
            ors.add(cb.like(serviceDistLower, "%," + token));
            ors.add(cb.like(serviceDistLower, "%, " + token + ",%"));
            ors.add(cb.like(serviceDistLower, "%, " + token));
        }
        return cb.or(ors.toArray(new Predicate[0]));
    }
}
