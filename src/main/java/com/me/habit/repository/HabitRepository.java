package com.me.habit.repository;

import com.me.habit.entity.Habit;
import com.me.habit.entity.HabitStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface HabitRepository extends JpaRepository<Habit,Long> {
    List<Habit> findAllByMemberId(Long memberId);
    List<Habit> findByMemberIdAndStatus(Long memberId, HabitStatus status);
    @Query("""
    SELECT hd.habitId, COUNT(hd)
    FROM HabitDay hd
    WHERE hd.habitId IN :habitIds
      AND hd.status = :status
    GROUP BY hd.habitId
    """)
    List<Object[]> countCheckedByHabitIds(
            @Param("habitIds") List<Long> habitIds,
            @Param("status") HabitStatus status
    );
}
