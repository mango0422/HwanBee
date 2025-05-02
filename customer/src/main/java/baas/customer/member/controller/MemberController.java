package baas.customer.member.controller;

import baas.customer.member.dto.request.MemberJoinReqDto;
import baas.customer.member.dto.response.MemberInfoResDto;
import baas.customer.member.dto.response.MemberJoinResDto;
import baas.customer.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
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


    @GetMapping("/member/{id}")
    public ResponseEntity<MemberInfoResDto> getMemberInfo(@PathVariable Long id) {
        log.info("getMemberInfo request: {}", id);
        MemberInfoResDto memberInfoResDto = memberService.getMemberInfoById(id);
        return ResponseEntity.ok(memberInfoResDto);
    }



}
