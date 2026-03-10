package com.me.habit.entity;

import com.me.habit.dto.habit.HabitUpdateDto;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "habit")
@Builder
@AllArgsConstructor
public class Habit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long habitId;

    @Column(nullable = false, length = 255)
    private String habitTitle;

    @Column(name = "member_id", nullable = false)
    private Long memberId;

    // ACTIVE, INACTIVE, DELETED
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private HabitStatus status = HabitStatus.ACTIVE;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    /* ---------- 생성자 ---------- */

    public Habit(Long memberId, String habitTitle) {
        this.memberId = memberId;
        this.habitTitle = habitTitle;
    }

    public boolean isOwner(Long memberId){
        return this.memberId.equals(memberId);
    }

    public void update(HabitUpdateDto habitUpdateDto){
        this.habitTitle = habitUpdateDto.getHabitTitle();
    }

    public void delete(){
        this.status = HabitStatus.DELETED;
        this.deletedAt = LocalDateTime.now();
    }

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }


}
