package com.me.habit.dto.habit;

import lombok.Data;

@Data
public class HabitUpdateDto {
    private Long habitId;
    private String habitTitle;
}
