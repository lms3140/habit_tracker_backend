package com.me.habit.controller;

import com.me.habit.dto.ResultRespDto;
import com.me.habit.dto.member.Login.LoginReqDto;
import com.me.habit.dto.member.Login.LoginRespDto;
import com.me.habit.dto.member.MeRespDto;
import com.me.habit.dto.member.MemberDto;
import com.me.habit.dto.member.SignUp.SignUpReqDto;
import com.me.habit.entity.Member;
import com.me.habit.security.UserPrincipal;
import com.me.habit.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class MemberController {
    private final MemberService memberService;

    @PostMapping("/sign-up")
    public ResponseEntity registerMember(@RequestBody MemberDto dto){
        SignUpReqDto signUpReqDto = SignUpReqDto.builder()
                .userId(dto.getUserId())
                .nickName(dto.getNickname())
                .password(dto.getPassword())
                .build();
        ResultRespDto resp = memberService.signUp(signUpReqDto);

        return ResponseEntity.status(201).body(resp);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginRespDto> login(@RequestBody LoginReqDto loginReqDto){
        return ResponseEntity.ok(memberService.login(loginReqDto));
    }

    @GetMapping("/me")
    public ResponseEntity<MeRespDto> me(@AuthenticationPrincipal UserPrincipal principal) {
        // principal이 null이면(인증 안 됨) 보통 Security가 401로 막아줘야 정상입니다.
        System.out.println(principal.id());
        Member member = memberService.findById(principal.id());

        MeRespDto resp = new MeRespDto(
                member.getId(),
                member.getUserId(),
                member.getNickname(),
                member.getRole(),
                member.getStatus()
        );

        return ResponseEntity.ok(resp);
    }
}
