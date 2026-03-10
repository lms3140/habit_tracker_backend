package com.me.habit.dto.member;


public record MeRespDto(
        Long id,
        String userId,
        String nickname,
        String role,
        String status
) {}