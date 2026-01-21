package com.openspace.manager.repository;

import com.openspace.manager.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT b FROM Booking b WHERE b.desk.id = :deskId AND " +
           "((b.startTime < :endTime) AND (b.endTime > :startTime))")
    List<Booking> findOverlappingBookings(@Param("deskId") Long deskId,
                                          @Param("startTime") LocalDateTime startTime,
                                          @Param("endTime") LocalDateTime endTime);

    List<Booking> findByUserId(Long userId);

    @org.springframework.data.jpa.repository.Query("SELECT b FROM Booking b WHERE b.status = :status AND b.createdAt < :threshold")
    List<Booking> findExpiredPendingBookings(@Param("status") com.openspace.manager.model.Booking.BookingStatus status, 
                                             @Param("threshold") LocalDateTime threshold);
}
