package com.me.habit.dto.habit;


import com.me.habit.entity.Habit;
import lombok.Data;

import java.sql.Date;
import java.time.LocalDateTime;

@Data
public class HabitDto {
    private Long habitId;
    private String habitTitle;
    private LocalDateTime createdAt;
    private int doneCount;

    public HabitDto(Habit habit){
        this.habitId = habit.getHabitId();
        this.habitTitle = habit.getHabitTitle();
        this.createdAt = habit.getCreatedAt();
        this.doneCount = 0;
    }

    public HabitDto(Habit habit, int doneCount){
        this(habit);
        this.doneCount = doneCount;
    }
}
