package baas.customer.member.service;

import baas.customer.member.dto.MemberAuthRes;
import baas.customer.member.dto.MemberInfoRes;
import baas.customer.member.dto.MemberJoinRes;
import baas.customer.security.jwt.dto.CustomUserDetails;

public interface MemberService {

    MemberAuthRes getMemberAuthByCustomUserDetails(CustomUserDetails userDetails);
    MemberJoinRes join(MemberJoinReq ceoJoinReq);
    MemberInfoRes getMemberInfoById(Long id);

}
