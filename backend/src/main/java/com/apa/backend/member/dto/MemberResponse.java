package com.apa.backend.member.dto;

import com.apa.backend.member.entity.Member;
import com.apa.backend.member.enums.MemberStatus;
import com.apa.backend.member.enums.Scheme;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Read model for a member; remainingBenefit is the derived limit − used. */
public record MemberResponse(
        UUID id,
        String memberNumber,
        String fullName,
        Scheme scheme,
        BigDecimal annualBenefitLimit,
        BigDecimal benefitUsed,
        BigDecimal remainingBenefit,
        MemberStatus status,
        Instant createdAt,
        Instant updatedAt
) {
    public static MemberResponse from(Member m) {
        return new MemberResponse(
                m.getId(),
                m.getMemberNumber(),
                m.getFullName(),
                m.getScheme(),
                m.getAnnualBenefitLimit(),
                m.getBenefitUsed(),
                m.getRemainingBenefit(),
                m.getStatus(),
                m.getCreatedAt(),
                m.getUpdatedAt());
    }
}
