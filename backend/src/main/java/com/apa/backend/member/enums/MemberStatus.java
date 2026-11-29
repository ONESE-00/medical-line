package com.apa.backend.member.enums;

/** Lifecycle status of a member's cover. A pre-auth may only be created for ACTIVE. */
public enum MemberStatus {
    ACTIVE,
    SUSPENDED,
    LAPSED
}
