package com.apa.backend.preauth.repository.specification;

import com.apa.backend.member.enums.Scheme;
import com.apa.backend.preauth.entity.PreAuthorization;
import com.apa.backend.preauth.enums.PreAuthStatus;
import org.springframework.data.jpa.domain.Specification;

/**
 * Composable predicates for the pre-authorizations list endpoint. Each returns
 * an always-true conjunction when its argument is absent, so they compose safely
 * via Specification.allOf(...) (which rejects null elements).
 *
 * Member fields are reached via the implicit join on the (required) member
 * association, so no explicit Join is needed and no duplicate joins are created.
 */
public final class PreAuthorizationSpecifications {

    private PreAuthorizationSpecifications() {
    }

    /** Case-insensitive contains across preAuthRef, providerName, member name & number. */
    public static Specification<PreAuthorization> search(String q) {
        return (root, query, cb) -> {
            if (q == null || q.isBlank()) return cb.conjunction();
            String like = "%" + q.trim().toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("preAuthRef")), like),
                    cb.like(cb.lower(root.get("providerName")), like),
                    cb.like(cb.lower(root.get("member").get("fullName")), like),
                    cb.like(cb.lower(root.get("member").get("memberNumber")), like));
        };
    }

    public static Specification<PreAuthorization> hasStatus(PreAuthStatus status) {
        return (root, query, cb) -> status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    public static Specification<PreAuthorization> hasScheme(Scheme scheme) {
        return (root, query, cb) -> scheme == null
                ? cb.conjunction()
                : cb.equal(root.get("member").get("scheme"), scheme);
    }
}
