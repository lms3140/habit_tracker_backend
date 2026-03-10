package com.me.habit.dto.habitDay;

import com.me.habit.entity.HabitDay;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HabitDayDto {

    private Long habitDayId;
    private String completed;
    private int habitIndex;
    private String habitComment;

    private String habitPlace;
    private String habitDifficulty;
    private String habitCondition;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public HabitDayDto(HabitDay habitDay) {
        this.habitDayId = habitDay.getHabitDayId();
        this.completed = habitDay.getCompleted();
        this.habitIndex = habitDay.getHabitIndex();
        this.habitComment = habitDay.getHabitComment();

        this.habitPlace = habitDay.getPlace();
        this.habitDifficulty = habitDay.getDifficulty();
        this.habitCondition = habitDay.getHabitCondition();

        this.createdAt = habitDay.getCreatedAt();
        this.updatedAt = habitDay.getUpdatedAt();
    }
}