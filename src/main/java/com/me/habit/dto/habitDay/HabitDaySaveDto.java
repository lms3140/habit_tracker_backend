package com.me.habit.dto.habitDay;

import lombok.Data;

@Data
public class HabitDaySaveDto {
    private Long habitId;
    private Long habitDayId;
    private String completed;
    private int habitIndex;
    private String habitComment;
    private String habitPlace;
    private String habitDifficulty;
    private String habitCondition;
}
