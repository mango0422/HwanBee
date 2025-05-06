package baas.customer.member.service;


import baas.customer.member.dto.request.MemberJoinReqDto;
import baas.customer.member.dto.response.MemberAuthResDto;
import baas.customer.member.dto.response.MemberInfoResDto;
import baas.customer.member.dto.response.MemberJoinResDto;
import baas.customer.security.jwt.dto.CustomUserDetails;

public interface MemberService {

    MemberAuthResDto getMemberAuthByCustomUserDetails(CustomUserDetails userDetails);
    MemberJoinResDto join(MemberJoinReqDto memberJoinReqDto);
    MemberInfoResDto getMemberInfoById(Long id);

}
