package com.amberstudio.schedule;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    List<Schedule> findByStoreIdAndScheduleDateAndStatusNot(Long storeId, LocalDate date, String status);

    @Query("SELECT s FROM Schedule s WHERE s.storeId = :storeId " +
           "AND s.scheduleDate = :date " +
           "AND s.status <> 'CANCELLED' " +
           "AND s.startTime < :endTime " +
           "AND s.endTime > :startTime")
    List<Schedule> findConflicts(Long storeId, LocalDate date,
                                 LocalTime startTime, LocalTime endTime);

    List<Schedule> findByOrderId(Long orderId);

    List<Schedule> findByStoreIdAndScheduleDateBetweenAndStatusNot(
            Long storeId, LocalDate start, LocalDate end, String status);
}