package com.apa.backend.member.entity;

import com.apa.backend.common.BaseEntity;
import com.apa.backend.member.enums.MemberStatus;
import com.apa.backend.member.enums.Scheme;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * An insured member with an annual medical benefit limit. benefitUsed is
 * maintained by the system as pre-auths are approved/cancelled and must never
 * exceed annualBenefitLimit. remainingBenefit is derived, not stored.
 *
 * The @Version field guards the benefit bookkeeping against lost updates when
 * two approvals race for the same remaining benefit.
 */
@Entity
@Table(name = "members")
@Getter
@Setter
public class Member extends BaseEntity {

    @Column(nullable = false, unique = true, updatable = false)
    private String memberNumber;

    @Column(nullable = false)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Scheme scheme;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal annualBenefitLimit;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal benefitUsed = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MemberStatus status;

    @Version
    private Long version;

    /** Derived, read-only: how much of the annual limit is still available. */
    public BigDecimal getRemainingBenefit() {
        return annualBenefitLimit.subtract(benefitUsed);
    }
}
