package baas.customer.member.service;

import baas.common.error.BaseErrorException;
import baas.common.error.GlobalErrorCode;
import baas.customer.member.domain.KycStatus;
import baas.customer.member.domain.LegalType;
import baas.customer.member.domain.Member;
import baas.customer.member.dto.request.MemberJoinReqDto;
import baas.customer.member.dto.response.MemberAuthResDto;
import baas.customer.member.dto.response.MemberInfoResDto;
import baas.customer.member.dto.response.MemberJoinResDto;
import baas.customer.member.exception.MemberErrorCode;
import baas.customer.member.exception.MemberErrorException;
import baas.customer.member.repository.MemberRepository;
import baas.customer.security.jwt.dto.CustomUserDetails;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService{

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public MemberAuthResDto getMemberAuthByCustomUserDetails(CustomUserDetails userDetails) {
        // 1) UserDetails 에 담긴 id 로 Member 조회
        Member member = memberRepository.findById(userDetails.getId())
                .orElseThrow(() -> new BaseErrorException(MemberErrorCode.MEMBER_NOT_FOUND));


        // 3) DTO 생성 및 반환
        return MemberAuthResDto.of(
                member.getId(),
                member.getName(),
                member.getEmail()
        );
    }



    @Override
    public MemberJoinResDto join(MemberJoinReqDto req) {
        // 0) 이메일 중복 체크
        if (memberRepository.existsByEmail(req.email())) {
            throw new MemberErrorException(MemberErrorCode.MEMBER_ALREADY_EXISTS);
        }

        // 1) 엔티티 조립
        Member member = Member.builder()
                .name(req.name())
                .email(req.email())
                .phoneNumber(req.phoneNumber())
                .address(req.address())
                .password(passwordEncoder.encode(req.password()))
                .riskScore(0L)
                .legalType(LegalType.INDIVIDUAL)
                .kycStatus(KycStatus.PENDING)
                .build();

        // 2) 저장
        Member saved = memberRepository.save(member);

        // 3) DTO 변환 및 반환
        return MemberJoinResDto.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public MemberInfoResDto getMemberInfoById(Long id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new BaseErrorException(MemberErrorCode.MEMBER_NOT_FOUND));

        return MemberInfoResDto.from(member);
    }
}
