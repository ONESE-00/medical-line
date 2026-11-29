package com.apa.backend.config;

import com.apa.backend.member.entity.Member;
import com.apa.backend.member.enums.MemberStatus;
import com.apa.backend.member.enums.Scheme;
import com.apa.backend.member.repository.MemberRepository;
import com.apa.backend.preauth.entity.PreAuthorization;
import com.apa.backend.preauth.enums.PreAuthStatus;
import com.apa.backend.preauth.repository.PreAuthorizationRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Seeds realistic demo data on first run (guarded by member count == 0):
 * members across all schemes with differing used/remaining and statuses
 * (incl. SUSPENDED/LAPSED to exercise the ACTIVE-only create guard) and
 * pre-auths spanning every lifecycle state. benefitUsed is kept consistent
 * with the APPROVED/UTILISED pre-auths' approved amounts.
 */
@Configuration
public class DataSeeder {

    private static final String PROVIDER = "Nairobi Women's Hospital";

    @Bean
    CommandLineRunner seed(MemberRepository memberRepository, PreAuthorizationRepository preAuthRepository) {
        return args -> {
            if (memberRepository.count() > 0) return;

            // --- members (benefitUsed accumulated below from seeded pre-auths) ---
            Member john = member("John Mwangi", Scheme.INDIVIDUAL, 500_000, MemberStatus.ACTIVE);
            Member grace = member("Grace Achieng", Scheme.CORPORATE, 1_000_000, MemberStatus.ACTIVE);
            Member peter = member("Peter Otieno", Scheme.SME, 750_000, MemberStatus.ACTIVE);
            Member mary = member("Mary Wanjiru", Scheme.INDIVIDUAL, 300_000, MemberStatus.ACTIVE);
            Member david = member("David Kiprop", Scheme.CORPORATE, 2_000_000, MemberStatus.ACTIVE);
            Member sarah = member("Sarah Njeri", Scheme.SME, 600_000, MemberStatus.ACTIVE);
            Member james = member("James Mutua", Scheme.INDIVIDUAL, 400_000, MemberStatus.SUSPENDED);
            Member lucy = member("Lucy Wambui", Scheme.CORPORATE, 1_500_000, MemberStatus.ACTIVE);
            Member brian = member("Brian Omondi", Scheme.SME, 900_000, MemberStatus.LAPSED);
            Member esther = member("Esther Chebet", Scheme.INDIVIDUAL, 350_000, MemberStatus.ACTIVE);
            Member daniel = member("Daniel Kamau", Scheme.CORPORATE, 1_200_000, MemberStatus.ACTIVE);
            Member faith = member("Faith Moraa", Scheme.SME, 800_000, MemberStatus.SUSPENDED);

            List<Member> members = List.of(
                    john, grace, peter, mary, david, sarah, james, lucy, brian, esther, daniel, faith);
            AtomicInteger mseq = new AtomicInteger(1);
            members.forEach(m -> m.setMemberNumber(String.format("MBR-%05d", mseq.getAndIncrement())));

            // --- pre-authorizations (every lifecycle state represented) ---
            int year = LocalDate.now().getYear();
            AtomicInteger pseq = new AtomicInteger(1);
            List<PreAuthorization> preAuths = new ArrayList<>();

            preAuths.add(pa(pseq, year, john, "CARD-001", "Coronary angiography diagnostic procedure",
                    "Unstable angina", 80_000, 5, PreAuthStatus.PENDING, null, null));
            preAuths.add(pa(pseq, year, john, "ORTH-010", "Knee arthroscopy with meniscal repair",
                    "Meniscus tear, right knee", 150_000, 22, PreAuthStatus.UTILISED, 120_000L, null));

            preAuths.add(pa(pseq, year, grace, "MATN-004", "Elective caesarean section delivery",
                    "Breech presentation at term", 350_000, 14, PreAuthStatus.APPROVED, 300_000L, null));
            preAuths.add(pa(pseq, year, grace, "GAST-007", "Upper gastrointestinal endoscopy",
                    "Chronic epigastric pain", 180_000, 30, PreAuthStatus.UTILISED, 150_000L, null));
            preAuths.add(pa(pseq, year, grace, "DERM-002", "Excision of benign skin lesion",
                    "Sebaceous cyst on back", 60_000, 9, PreAuthStatus.CANCELLED, null, null));

            preAuths.add(pa(pseq, year, peter, "GYN-011", "Laparoscopic ovarian cystectomy",
                    "Ovarian cyst, left adnexa", 200_000, 3, PreAuthStatus.PENDING, null, null));
            preAuths.add(pa(pseq, year, peter, "NEUR-020", "MRI brain with contrast study",
                    "Recurrent migraines with aura", 500_000, 18, PreAuthStatus.DECLINED, null,
                    "Imaging not clinically justified at this stage; conservative management advised"));

            preAuths.add(pa(pseq, year, mary, "ORTH-015", "Total hip replacement surgery",
                    "Severe osteoarthritis, left hip", 280_000, 11, PreAuthStatus.APPROVED, 250_000L, null));

            preAuths.add(pa(pseq, year, david, "CARD-030", "Coronary artery bypass graft",
                    "Triple vessel coronary disease", 550_000, 27, PreAuthStatus.UTILISED, 500_000L, null));
            preAuths.add(pa(pseq, year, david, "ONC-005", "Chemotherapy cycle administration",
                    "Stage II colorectal carcinoma", 300_000, 2, PreAuthStatus.PENDING, null, null));

            preAuths.add(pa(pseq, year, sarah, "ENT-008", "Tonsillectomy and adenoidectomy",
                    "Recurrent chronic tonsillitis", 100_000, 16, PreAuthStatus.CANCELLED, null, null));
            preAuths.add(pa(pseq, year, sarah, "OPHT-012", "Phacoemulsification cataract surgery",
                    "Cataract, right eye", 250_000, 6, PreAuthStatus.PENDING, null, null));

            preAuths.add(pa(pseq, year, lucy, "UROL-009", "Transurethral resection of prostate",
                    "Benign prostatic hyperplasia", 450_000, 20, PreAuthStatus.APPROVED, 400_000L, null));
            preAuths.add(pa(pseq, year, lucy, "RAD-003", "CT scan of the abdomen and pelvis",
                    "Persistent abdominal pain investigation", 120_000, 1, PreAuthStatus.PENDING, null, null));

            preAuths.add(pa(pseq, year, esther, "MATN-001", "Normal vaginal delivery with care",
                    "Full term pregnancy, primigravida", 350_000, 24, PreAuthStatus.UTILISED, 330_000L, null));

            preAuths.add(pa(pseq, year, daniel, "ORTH-022", "Spinal decompression laminectomy",
                    "Lumbar spinal stenosis L4-L5", 600_000, 8, PreAuthStatus.PENDING, null, null));
            preAuths.add(pa(pseq, year, daniel, "GAST-014", "Colonoscopy with polypectomy",
                    "Screening with positive FOBT", 200_000, 33, PreAuthStatus.DECLINED, null,
                    "Member has not completed the required pre-procedure assessment"));

            memberRepository.saveAll(members);
            preAuthRepository.saveAll(preAuths);
        };
    }

    private Member member(String fullName, Scheme scheme, long limit, MemberStatus status) {
        Member m = new Member();
        m.setFullName(fullName);
        m.setScheme(scheme);
        m.setAnnualBenefitLimit(BigDecimal.valueOf(limit));
        m.setBenefitUsed(BigDecimal.ZERO);
        m.setStatus(status);
        return m;
    }

    /**
     * Build a pre-auth. For APPROVED/UTILISED, the approved amount is consumed
     * from the member's benefit (keeping benefitUsed consistent with the data).
     */
    private PreAuthorization pa(AtomicInteger seq, int year, Member member, String code, String description,
                                String diagnosis, long requested, int daysAgo, PreAuthStatus status,
                                Long approved, String declineReason) {
        PreAuthorization p = new PreAuthorization();
        p.setPreAuthRef(String.format("PA-%d-%05d", year, seq.getAndIncrement()));
        p.setMember(member);
        p.setProviderName(PROVIDER);
        p.setProcedureCode(code);
        p.setProcedureDescription(description);
        p.setDiagnosis(diagnosis);
        p.setRequestedAmount(BigDecimal.valueOf(requested));
        p.setRequestDate(LocalDate.now().minusDays(daysAgo));
        p.setStatus(status);
        if (approved != null) {
            p.setApprovedAmount(BigDecimal.valueOf(approved));
        }
        p.setDeclineReason(declineReason);

        if ((status == PreAuthStatus.APPROVED || status == PreAuthStatus.UTILISED) && approved != null) {
            member.setBenefitUsed(member.getBenefitUsed().add(BigDecimal.valueOf(approved)));
        }
        return p;
    }
}
