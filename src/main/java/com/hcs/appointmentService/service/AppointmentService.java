package com.hcs.appointmentService.service;

import com.hcs.appointmentService.dto.AppointmentBookingDto;
import com.hcs.appointmentService.dto.AppointmentResponseDto;
import com.hcs.appointmentService.dto.AppointmentUpdateDto;
import com.hcs.appointmentService.entity.AppointmentStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service Interface for Appointment operations
 */
public interface AppointmentService {

    AppointmentResponseDto bookAppointment(AppointmentBookingDto bookingDto);

    AppointmentResponseDto getAppointmentById(UUID appointmentId);

    AppointmentResponseDto getAppointmentByNumber(String appointmentNumber);

    List<AppointmentResponseDto> getAllAppointments();

    List<AppointmentResponseDto> getAppointmentsByPatient(UUID patientId);

    List<AppointmentResponseDto> getAppointmentsByDoctor(UUID doctorId);

    List<AppointmentResponseDto> getAppointmentsByStatus(AppointmentStatus status);

    List<AppointmentResponseDto> getAppointmentsByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    List<AppointmentResponseDto> getTodayAppointments();

    List<AppointmentResponseDto> getUpcomingAppointments(UUID patientId);

    List<AppointmentResponseDto> getDoctorUpcomingAppointments(UUID doctorId);

    List<AppointmentResponseDto> getEmergencyAppointments();

    AppointmentResponseDto updateAppointment(UUID appointmentId, AppointmentUpdateDto updateDto);

    AppointmentResponseDto rescheduleAppointment(UUID appointmentId, LocalDateTime newDateTime);

    void confirmAppointment(UUID appointmentId);

    void checkInAppointment(UUID appointmentId);

    void startAppointment(UUID appointmentId);

    void completeAppointment(UUID appointmentId);

    void cancelAppointment(UUID appointmentId, String reason, String cancelledBy);

    void markNoShow(UUID appointmentId);

    void updatePaymentStatus(UUID appointmentId, String status, String paymentMethod, String transactionId);

    boolean checkDoctorAvailability(UUID doctorId, LocalDateTime startTime, LocalDateTime endTime);

    List<LocalDateTime> getAvailableSlots(UUID doctorId, LocalDateTime date);

    void deleteAppointment(UUID appointmentId);
}

