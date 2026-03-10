package com.me.habit.service;

import com.me.habit.dto.habitDay.HabitDaySaveDto;
import com.me.habit.dto.habitDay.HabitDayDto;
import com.me.habit.dto.habitDay.HabitDayUpdateDto;
import com.me.habit.entity.Habit;
import com.me.habit.entity.HabitDay;
import com.me.habit.entity.HabitStatus;
import com.me.habit.repository.HabitDayRepository;
import com.me.habit.repository.HabitRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class HabitDayServiceImpl implements HabitDayService{

    private final HabitDayRepository habitDayRepository;
    private final HabitRepository habitRepository;

    @Override
    public List<HabitDayDto> getHabitDayList(Long memberId,Long habitId) {
        Habit habit = habitRepository.findById(habitId).orElseThrow(()->new EntityNotFoundException("habit not found."));
        if(!habit.isOwner(memberId)){
            throw new AccessDeniedException("not owner");
        }
        return habitDayRepository.findByHabitIdAndStatus(habitId, HabitStatus.ACTIVE).stream().map(HabitDayDto::new).toList();
    }

    @Override
    public HabitDayDto saveHabitDay(Long memberId, HabitDaySaveDto dto) {
        Habit habit = habitRepository.findById(dto.getHabitId()).orElseThrow(()->new EntityNotFoundException("habit not found."));
        if(!habit.isOwner(memberId)) {
            throw new AccessDeniedException("not owner");
        }

        HabitDay habitDay = new HabitDay(
                dto.getHabitId(),
                dto.getHabitIndex(),
                dto.getHabitComment(),
                dto.getCompleted(),
                dto.getHabitPlace(),
                dto.getHabitDifficulty(),
                dto.getHabitCondition()
        );
        HabitDay createdHabit = habitDayRepository.save(habitDay);
        return new HabitDayDto(createdHabit);
    }

    @Override
    @Transactional
    public HabitDayDto updateHabitDay(Long memberId, HabitDaySaveDto dto) {
        Habit habit = habitRepository.findById(dto.getHabitId())
                .orElseThrow(() -> new EntityNotFoundException("habit not found."));

        if (!habit.isOwner(memberId)) {
            throw new AccessDeniedException("not owner");
        }

        HabitDay habitDay = habitDayRepository
                .findByHabitDayIdAndHabitId(dto.getHabitDayId(), dto.getHabitId())
                .orElseThrow(() -> new EntityNotFoundException("habitDay not found."));

        habitDay.update(
                dto.getHabitComment(),
                dto.getCompleted(),
                dto.getHabitPlace(),
                dto.getHabitDifficulty(),
                dto.getHabitCondition()
        );

        return new HabitDayDto(habitDay);
    }

    @Override
    @Transactional
    public void removeHabitDay(Long memberId, Long habitDayId) {
        HabitDay habitDay = habitDayRepository.findById(habitDayId).orElseThrow(()->new EntityNotFoundException("habitDay not found"));
        Habit habit = habitRepository.findById(habitDay.getHabitId()).orElseThrow(()->new EntityNotFoundException("habit not found"));

        if(!habit.isOwner(memberId)){
            throw new AccessDeniedException("not owner");
        }
        habitDay.delete();
    }
}
