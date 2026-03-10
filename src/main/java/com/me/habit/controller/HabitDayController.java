package com.me.habit.controller;

import com.me.habit.dto.habitDay.*;
import com.me.habit.security.UserPrincipal;
import com.me.habit.service.HabitDayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/habit-day")
@RequiredArgsConstructor
public class HabitDayController {

    private final HabitDayService habitDayService;

    @PostMapping("/save")
    public ResponseEntity<HabitDayDto> saveHabitDay(@AuthenticationPrincipal UserPrincipal principal,
                                            @RequestBody HabitDaySaveDto habitDaySaveDto){
        if(habitDaySaveDto.getHabitDayId() == null){
            HabitDayDto habitDay = habitDayService.saveHabitDay(principal.id(), habitDaySaveDto);
            return ResponseEntity.status(200).body(habitDay);
        } else {
            HabitDayDto habitDay = habitDayService.updateHabitDay(principal.id(), habitDaySaveDto);
            return ResponseEntity.status(200).body(habitDay);
        }

    }

    @GetMapping("/{habitId}")
    public List<HabitDayDto> getHabitDay(@AuthenticationPrincipal UserPrincipal principal,
                                         @PathVariable Long habitId){
        return habitDayService.getHabitDayList(principal.id(), habitId);
    }

    @PostMapping("/update")
    public ResponseEntity<?> updateHabitDay(@AuthenticationPrincipal UserPrincipal principal, @RequestBody HabitDayUpdateDto dto){
//        HabitDayDto habitDayDto = habitDayService.updateHabitDay(principal.id(), dto);
//        return ResponseEntity.ok(habitDayDto);
        return null;
    }

    @PostMapping("/remove")
    public ResponseEntity<?> removeHabitDay(@AuthenticationPrincipal UserPrincipal principal, @RequestBody HabitDayRemoveDto dto){
        habitDayService.removeHabitDay(principal.id(), dto.getHabitDayId());
        return ResponseEntity.noContent().build();
    }

}
