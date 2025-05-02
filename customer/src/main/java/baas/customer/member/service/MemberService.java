package baas.customer.member.service;

import baas.customer.member.dto.MemberAuthResDto;
import baas.customer.member.dto.MemberInfoResDto;
import baas.customer.member.dto.MemberJoinResDto;
import baas.customer.security.jwt.dto.CustomUserDetails;

public interface MemberService {

    MemberAuthResDto getMemberAuthByCustomUserDetails(CustomUserDetails userDetails);
    MemberJoinResDto join(MemberJoinReq ceoJoinReq);
    MemberInfoResDto getMemberInfoById(Long id);

}
