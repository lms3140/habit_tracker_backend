package com.me.habit.service;

import com.me.habit.dto.ResultRespDto;
import com.me.habit.dto.member.Login.LoginReqDto;
import com.me.habit.dto.member.Login.LoginRespDto;
import com.me.habit.dto.member.SignUp.SignUpReqDto;

import com.me.habit.entity.Member;
import com.me.habit.repository.MemberRepository;

import com.me.habit.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
@RequiredArgsConstructor
public class memberServiceImpl implements MemberService{
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public LoginRespDto login(LoginReqDto reqDto) {
        Optional<Member> member = memberRepository.findByUserId(reqDto.getUserId());
        if(member.isEmpty()){
            return new LoginRespDto(null,"failed");
        }
        boolean isMatch = passwordEncoder.matches(
                reqDto.getPassword(),
                member.get().getPassword()
        );

        if(isMatch){
            String token = jwtTokenProvider.createToken(member.get().getId());
            return new LoginRespDto(token,"success");
        } else {
            return new LoginRespDto(null,"failed");
        }
    }

    @Override
    public ResultRespDto<Void> signUp(SignUpReqDto reqDto) {
        if(memberRepository.existsByUserId(reqDto.getUserId())){
            return new ResultRespDto<>(null, "이미 존재하는 아이디입니다.");
        }

        String encodedPassword =
                passwordEncoder.encode(reqDto.getPassword());

        Member member = Member.builder()
                .userId(reqDto.getUserId())
                .nickname(reqDto.getNickName())
                .password(encodedPassword).build();

        memberRepository.save(member);
        return new ResultRespDto<>(null,"생성완료.");
    }

    public Member findById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Member not found"));
    }
}
