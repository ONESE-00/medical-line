package com.apa.backend.preauth.entity;

import com.apa.backend.common.BaseEntity;
import com.apa.backend.member.entity.Member;
import com.apa.backend.preauth.enums.PreAuthStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A provider's request to pre-authorize a planned procedure for a member.
 * approvedAmount is set only on APPROVED; declineReason only on DECLINED.
 * Benefit consumption lives on the Member (see the service) — not duplicated here.
 */
@Entity
@Table(name = "pre_authorizations")
@Getter
@Setter
public class PreAuthorization extends BaseEntity {

    @Column(nullable = false, unique = true, updatable = false)
    private String preAuthRef;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(nullable = false)
    private String providerName;

    @Column(nullable = false)
    private String procedureCode;

    @Column(nullable = false, length = 1000)
    private String procedureDescription;

    @Column(nullable = false)
    private String diagnosis;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal requestedAmount;

    @Column(nullable = false)
    private LocalDate requestDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PreAuthStatus status = PreAuthStatus.PENDING;

    @Column(precision = 15, scale = 2)
    private BigDecimal approvedAmount;

    @Column(length = 1000)
    private String declineReason;
}
