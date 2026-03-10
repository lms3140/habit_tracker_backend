package com.me.habit.service;

import com.me.habit.dto.habit.HabitCreateDto;
import com.me.habit.dto.habit.HabitDto;
import com.me.habit.dto.habit.HabitUpdateDto;
import com.me.habit.entity.Habit;
import com.me.habit.entity.HabitStatus;
import com.me.habit.repository.HabitRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.antlr.v4.runtime.misc.NotNull;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;


@Service
@RequiredArgsConstructor
public class HabitServiceImpl implements HabitService {
    private final HabitRepository habitRepository;


    @Override
    public HabitDto getHabit(Long habitId,Long id) {
        Habit habit = habitRepository.findById(habitId).orElseThrow(()->new EntityNotFoundException("하빗 못찾음"));
        if(!habit.isOwner(id)) throw new EntityNotFoundException("habit not found.");

        return new HabitDto(habit);
    }

    @Override
    public List<HabitDto> getHabitList(Long memberId) {

        List<Habit> habitList =
                habitRepository.findByMemberIdAndStatus(memberId, HabitStatus.ACTIVE);

        if (habitList.isEmpty()) {
            return List.of();
        }

        List<Long> habitIds = habitList.stream()
                .map(Habit::getHabitId)
                .toList();

        List<Object[]> countResults =
                habitRepository.countCheckedByHabitIds(habitIds,HabitStatus.ACTIVE);

        Map<Long, Integer> countMap = new HashMap<>();
        for (Object[] row : countResults) {
            Long habitId = (Long) row[0];
            Long count = (Long) row[1];
            countMap.put(habitId, count.intValue());
        }

        return habitList.stream()
                .map(h -> new HabitDto(
                        h,
                        countMap.getOrDefault(h.getHabitId(), 0)
                ))
                .toList();
    }

    @Override
    public Long addHabit(Long memberId,HabitCreateDto habitCreateDto) {
        Habit habit = new Habit(memberId,habitCreateDto.getHabitTitle());
        return habitRepository.save(habit).getHabitId();
    }

    @Override
    @Transactional
    public HabitDto updateHabit(Long memberId, HabitUpdateDto habitUpdateDto) {
        Habit habit = habitRepository.findById(habitUpdateDto.getHabitId())
                .orElseThrow(()->new EntityNotFoundException("해당 없음"));
        if(!habit.isOwner(memberId)){
            throw new AccessDeniedException("권한없음");
        }
        habit.update(habitUpdateDto);
        return new HabitDto(habit);
    }

    @Override
    @Transactional
    public void removeHabit(Long memberId, Long habitId) {
        Habit habit = habitRepository.findById(habitId)
                .orElseThrow(()->new EntityNotFoundException("해당 없음"));

        if(!habit.isOwner(memberId)){
            throw new AccessDeniedException("권한없음");
        }
        habit.delete();
    }


}
