package com.apa.backend.member.repository.specification;

import com.apa.backend.member.entity.Member;
import com.apa.backend.member.enums.MemberStatus;
import com.apa.backend.member.enums.Scheme;
import org.springframework.data.jpa.domain.Specification;

/**
 * Composable predicates powering the members list endpoint (search + filters).
 * Each returns an always-true conjunction when its argument is absent, so they
 * compose safely via Specification.allOf(...) (which rejects null elements).
 */
public final class MemberSpecifications {

    private MemberSpecifications() {
    }

    /** Case-insensitive contains across fullName and memberNumber. */
    public static Specification<Member> search(String q) {
        return (root, query, cb) -> {
            if (q == null || q.isBlank()) return cb.conjunction();
            String like = "%" + q.trim().toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("fullName")), like),
                    cb.like(cb.lower(root.get("memberNumber")), like));
        };
    }

    public static Specification<Member> hasScheme(Scheme scheme) {
        return (root, query, cb) -> scheme == null ? cb.conjunction() : cb.equal(root.get("scheme"), scheme);
    }

    public static Specification<Member> hasStatus(MemberStatus status) {
        return (root, query, cb) -> status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }
}
