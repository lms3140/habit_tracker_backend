package com.me.habit.service;

import com.me.habit.dto.habitDay.HabitDaySaveDto;
import com.me.habit.dto.habitDay.HabitDayDto;
import com.me.habit.dto.habitDay.HabitDayUpdateDto;

import java.util.List;

public interface HabitDayService {
    public List<HabitDayDto> getHabitDayList(Long memberId,Long habitId) ;
    public HabitDayDto saveHabitDay(Long memberId, HabitDaySaveDto habitDaySaveDto);
    public HabitDayDto updateHabitDay(Long memberId, HabitDaySaveDto habitDaySaveDto);
    public void removeHabitDay(Long memberId, Long habitDayId);
}
