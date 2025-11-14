package com.hcs.appointmentService.repository;

import com.hcs.appointmentService.entity.Appointment;
import com.hcs.appointmentService.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for Appointment Entity
 */
@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    Optional<Appointment> findByAppointmentNumber(String appointmentNumber);

    List<Appointment> findByPatientId(UUID patientId);

    List<Appointment> findByDoctorId(UUID doctorId);

    List<Appointment> findByStatus(AppointmentStatus status);

    List<Appointment> findByPatientIdAndStatus(UUID patientId, AppointmentStatus status);

    List<Appointment> findByDoctorIdAndStatus(UUID doctorId, AppointmentStatus status);

    @Query("SELECT a FROM Appointment a WHERE a.patientId = :patientId AND a.appointmentDateTime BETWEEN :startDate AND :endDate")
    List<Appointment> findByPatientIdAndDateRange(@Param("patientId") UUID patientId,
                                                   @Param("startDate") LocalDateTime startDate,
                                                   @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a FROM Appointment a WHERE a.doctorId = :doctorId AND a.appointmentDateTime BETWEEN :startDate AND :endDate")
    List<Appointment> findByDoctorIdAndDateRange(@Param("doctorId") UUID doctorId,
                                                  @Param("startDate") LocalDateTime startDate,
                                                  @Param("endDate") LocalDateTime endDate);

    @Query("SELECT a FROM Appointment a WHERE a.appointmentDateTime BETWEEN :startDate AND :endDate AND a.status = :status")
    List<Appointment> findByDateRangeAndStatus(@Param("startDate") LocalDateTime startDate,
                                                @Param("endDate") LocalDateTime endDate,
                                                @Param("status") AppointmentStatus status);

    @Query("SELECT a FROM Appointment a WHERE a.doctorId = :doctorId AND a.appointmentDateTime BETWEEN :startTime AND :endTime AND a.status IN ('SCHEDULED', 'CONFIRMED')")
    List<Appointment> findConflictingAppointments(@Param("doctorId") UUID doctorId,
                                                   @Param("startTime") LocalDateTime startTime,
                                                   @Param("endTime") LocalDateTime endTime);

    @Query("SELECT a FROM Appointment a WHERE a.appointmentDateTime < :dateTime AND a.status IN ('SCHEDULED', 'CONFIRMED') AND a.reminderSent = false")
    List<Appointment> findAppointmentsForReminder(@Param("dateTime") LocalDateTime dateTime);

    @Query("SELECT a FROM Appointment a WHERE DATE(a.appointmentDateTime) = CURRENT_DATE AND a.status IN ('SCHEDULED', 'CONFIRMED')")
    List<Appointment> findTodayAppointments();

    @Query("SELECT a FROM Appointment a WHERE a.isEmergency = true AND a.status IN ('SCHEDULED', 'CONFIRMED')")
    List<Appointment> findEmergencyAppointments();

    boolean existsByAppointmentNumber(String appointmentNumber);
}

