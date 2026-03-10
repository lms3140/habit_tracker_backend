package com.me.habit.service;

import com.me.habit.dto.ResultRespDto;
import com.me.habit.dto.member.Login.LoginReqDto;
import com.me.habit.dto.member.Login.LoginRespDto;
import com.me.habit.dto.member.SignUp.SignUpReqDto;
import com.me.habit.entity.Member;

public interface MemberService {
    public LoginRespDto login(LoginReqDto reqDto);
    public ResultRespDto signUp(SignUpReqDto reqDto);
    Member findById(Long id);
}
