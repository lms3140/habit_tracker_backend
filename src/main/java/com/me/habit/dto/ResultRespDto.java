package com.me.habit.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.aspectj.apache.bcel.classfile.Code;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResultRespDto<T> {
    private T result;
    private String message;
}
