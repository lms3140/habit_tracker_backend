package com.me.habit.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Getter
@NoArgsConstructor
@Entity
@AllArgsConstructor
@Builder
@Table(name = "habit_day")
public class HabitDay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long habitDayId;

    @Column(name = "habit_id", nullable = false)
    private Long habitId;

    @Column(name="completed")
    private String completed;

    @Column(nullable = false)
    private int habitIndex;

    @Column(length = 255)
    private String habitComment;

    @Column(name = "place", nullable = false, length = 20)
    private String place;

    @Column(name = "difficulty", nullable = false, length = 20)
    private String difficulty;

    @Column(name = "habit_condition", nullable = false, length = 20)
    private String habitCondition;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;



    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HabitStatus status = HabitStatus.ACTIVE;


    /* ---------- 생성자 ---------- */
    public HabitDay(
            Long habitId,
            int habitIndex,
            String habitComment,
            String completed,
            String place,
            String difficulty,
            String habitCondition
    ) {
        this.habitId = habitId;
        this.habitIndex = habitIndex;
        this.habitComment = habitComment;
        this.completed = completed;

        // v1: 문자열 enum을 그대로 저장하되, NOT NULL 방어는 최소로
        this.place = require(place, "place");
        this.difficulty = require(difficulty, "difficulty");
        this.habitCondition = require(habitCondition, "habitCondition");
    }

    /* 도메인 메서드 */
    public void update(
            String habitComment,
            String completed,
            String place,
            String difficulty,
            String habitCondition
    ) {
        this.habitComment = habitComment;
        this.completed = completed;

        this.place = require(place, "place");
        this.difficulty = require(difficulty, "difficulty");
        this.habitCondition = require(habitCondition, "habitCondition");
    }

    @PrePersist
    public void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void delete() {
        this.status = HabitStatus.DELETED;
        this.deletedAt = LocalDateTime.now();
    }

    private static String require(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }
}

