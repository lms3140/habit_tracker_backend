package com.me.habit.service;

import com.me.habit.dto.habit.HabitCreateDto;
import com.me.habit.dto.habit.HabitDto;
import com.me.habit.dto.habit.HabitUpdateDto;

import java.util.List;

public interface HabitService {
    public HabitDto getHabit(Long habitId,Long id);
    public List<HabitDto> getHabitList(Long memberId);
    public Long addHabit(Long memberId,HabitCreateDto habitCreateDto);
    public HabitDto updateHabit(Long memberId, HabitUpdateDto habitUpdateDto);
    public void removeHabit(Long memberId, Long habitId);
}
