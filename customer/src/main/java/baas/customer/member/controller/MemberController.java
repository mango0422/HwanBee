package baas.customer.member.controller;

import baas.customer.member.dto.request.MemberJoinReqDto;
import baas.customer.member.dto.response.MemberInfoResDto;
import baas.customer.member.dto.response.MemberJoinResDto;
import baas.customer.member.service.MemberService;
import baas.customer.security.jwt.dto.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("api/customer/v1")
@RequiredArgsConstructor
public class MemberController {

     private final MemberService memberService;



    @PostMapping("/join")
    public ResponseEntity<MemberJoinResDto> join(@RequestBody MemberJoinReqDto memberJoinReqDto) {
        log.info("join request: {}", memberJoinReqDto);
        MemberJoinResDto memberJoinResDto = memberService.join(memberJoinReqDto);
        return ResponseEntity.ok(memberJoinResDto);
    }


    @PreAuthorize("isAuthenticated()")
    @GetMapping("/member/info")
    public ResponseEntity<MemberInfoResDto> getMemberInfo(@AuthenticationPrincipal CustomUserDetails customUserDetails) {
        log.info("getMemberInfo request: {}", customUserDetails);
        MemberInfoResDto memberInfoResDto = memberService.getMemberInfoById(customUserDetails.getId());
        return ResponseEntity.ok(memberInfoResDto);
    }



}
