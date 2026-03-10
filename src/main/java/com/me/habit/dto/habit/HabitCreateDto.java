package com.me.habit.dto.habit;

import com.me.habit.entity.Habit;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HabitCreateDto {
    private String habitTitle;

    public HabitCreateDto(Habit habit){
        this.habitTitle = habit.getHabitTitle();
    }
}
