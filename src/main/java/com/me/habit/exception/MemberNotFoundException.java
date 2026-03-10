package com.me.habit.exception;

public class MemberNotFoundException extends RuntimeException{
    public MemberNotFoundException(){
        super("찾을 유저가 없습니다.");
    }
}
