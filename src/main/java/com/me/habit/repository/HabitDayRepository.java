package com.me.habit.repository;

import com.me.habit.entity.HabitDay;
import com.me.habit.entity.HabitStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HabitDayRepository extends JpaRepository<HabitDay,Long> {
    public List<HabitDay> findByHabitId(Long habitId);
    List<HabitDay> findByHabitIdAndStatus(Long habitId, HabitStatus status);
    Optional<HabitDay> findByHabitDayIdAndHabitId(Long habitDayId, Long habitId);
}
