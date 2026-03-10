package com.me.habit.controller;


import com.me.habit.dto.habit.HabitCreateDto;
import com.me.habit.dto.habit.HabitDto;
import com.me.habit.dto.ResultRespDto;
import com.me.habit.dto.habit.HabitRemoveDto;
import com.me.habit.dto.habit.HabitUpdateDto;
import com.me.habit.entity.Habit;
import com.me.habit.security.UserPrincipal;
import com.me.habit.service.HabitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/habit")
@RequiredArgsConstructor
public class HabitController {
    private final HabitService habitService;

    @GetMapping("/get-one")
    public  ResponseEntity<HabitDto> getHabit(@AuthenticationPrincipal UserPrincipal principal, @RequestParam Long habitId){
        return ResponseEntity.ok(habitService.getHabit(habitId,principal.id()));
    }

    @GetMapping("/list")
    public ResponseEntity<List<HabitDto>> getList(@AuthenticationPrincipal UserPrincipal principal){
        List<HabitDto> habitDtoList = habitService.getHabitList(principal.id());
        return ResponseEntity.ok(habitDtoList);
    }

    @PostMapping("/add")
    public ResponseEntity<ResultRespDto<Long>> addHabit(@AuthenticationPrincipal UserPrincipal principal,
                                                        @RequestBody HabitCreateDto dto){
        Long resultId = habitService.addHabit(principal.id(), dto);

        ResultRespDto<Long> resultRespDto = new ResultRespDto<>(resultId,"생성 성공");
        return ResponseEntity.status(201).body(resultRespDto);
    }

    @PostMapping("/update")
    public ResponseEntity<?> updateHabit(@AuthenticationPrincipal UserPrincipal principal,
                                         @RequestBody HabitUpdateDto dto){
        HabitDto habit = habitService.updateHabit(principal.id(),dto);
        return ResponseEntity.status(200).body(habit);
    }

    @PostMapping("/remove")
    public ResponseEntity<?> removeHabit(@AuthenticationPrincipal UserPrincipal principal,
                                      @RequestBody HabitRemoveDto removeDto){
        habitService.removeHabit(principal.id(), removeDto.getHabitId());
        return ResponseEntity.noContent().build();
    }
}
