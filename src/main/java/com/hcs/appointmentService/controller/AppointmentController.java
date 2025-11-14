package com.hcs.appointmentService.controller;

import com.hcs.appointmentService.dto.AppointmentBookingDto;
import com.hcs.appointmentService.dto.AppointmentResponseDto;
import com.hcs.appointmentService.dto.AppointmentUpdateDto;
import com.hcs.appointmentService.entity.AppointmentStatus;
import com.hcs.appointmentService.kafka.NotificationProducer;
import com.hcs.appointmentService.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * REST Controller for Appointment operations
 */
@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
@Slf4j
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final NotificationProducer notificationProducer;

    /**
     * Book a new appointment
     */
    @PostMapping("/book")
    public ResponseEntity<Map<String, Object>> bookAppointment(
            @Valid @RequestBody AppointmentBookingDto bookingDto) {
        log.info("Appointment booking request for patient: {} with doctor: {}",
                 bookingDto.getPatientId(), bookingDto.getDoctorId());

        AppointmentResponseDto appointment = appointmentService.bookAppointment(bookingDto);

        // Send notification event to patient
        try {
            Map<String, Object> notificationEvent = new HashMap<>();
            notificationEvent.put("userId", appointment.getPatientId());
            notificationEvent.put("type", "APPOINTMENT_CREATED");
            notificationEvent.put("channel", "BOTH");
            notificationEvent.put("subject", "Appointment Confirmed - " + appointment.getAppointmentNumber());
            notificationEvent.put("message", "Your appointment has been successfully booked!");
            notificationEvent.put("recipientEmail", appointment.getPatient().getEmail());
            notificationEvent.put("recipientName", appointment.getPatient().getFirstName() + " " + appointment.getPatient().getLastName());
            notificationEvent.put("templateData", Map.of(
                "appointmentId", appointment.getAppointmentNumber(),
                "doctorName", appointment.getDoctor().getFirstName() + " " + appointment.getDoctor().getLastName(),
                "specialization", appointment.getDoctor().getSpecialization() != null ? appointment.getDoctor().getSpecialization() : "General",
                "appointmentDate", appointment.getAppointmentDateTime().toString(),
                "appointmentTime", appointment.getAppointmentDateTime().toString(),
                "reason", appointment.getReasonForVisit() != null ? appointment.getReasonForVisit() : "Consultation"
            ));

            notificationProducer.sendNotification("appointment-events", notificationEvent);
        } catch (Exception e) {
            log.error("Failed to send appointment notification", e);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Appointment booked successfully");
        response.put("data", appointment);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get appointment by ID
     */
    @GetMapping("/{appointmentId}")
    public ResponseEntity<Map<String, Object>> getAppointmentById(@PathVariable UUID appointmentId) {
        log.info("Get appointment by ID: {}", appointmentId);

        AppointmentResponseDto appointment = appointmentService.getAppointmentById(appointmentId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", appointment);

        return ResponseEntity.ok(response);
    }

    /**
     * Get appointment by number
     */
    @GetMapping("/number/{appointmentNumber}")
    public ResponseEntity<Map<String, Object>> getAppointmentByNumber(@PathVariable String appointmentNumber) {
        log.info("Get appointment by number: {}", appointmentNumber);

        AppointmentResponseDto appointment = appointmentService.getAppointmentByNumber(appointmentNumber);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", appointment);

        return ResponseEntity.ok(response);
    }

    /**
     * Get all appointments
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllAppointments() {
        log.info("Get all appointments");

        List<AppointmentResponseDto> appointments = appointmentService.getAllAppointments();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", appointments);
        response.put("count", appointments.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get appointments by patient
     */
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<Map<String, Object>> getAppointmentsByPatient(@PathVariable UUID patientId) {
        log.info("Get appointments for patient: {}", patientId);

        List<AppointmentResponseDto> appointments = appointmentService.getAppointmentsByPatient(patientId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", appointments);
        response.put("count", appointments.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get appointments by doctor
     */
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<Map<String, Object>> getAppointmentsByDoctor(@PathVariable UUID doctorId) {
        log.info("Get appointments for doctor: {}", doctorId);

        List<AppointmentResponseDto> appointments = appointmentService.getAppointmentsByDoctor(doctorId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", appointments);
        response.put("count", appointments.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get appointments by status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<Map<String, Object>> getAppointmentsByStatus(@PathVariable AppointmentStatus status) {
        log.info("Get appointments by status: {}", status);

        List<AppointmentResponseDto> appointments = appointmentService.getAppointmentsByStatus(status);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", appointments);
        response.put("count", appointments.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get today's appointments
     */
    @GetMapping("/today")
    public ResponseEntity<Map<String, Object>> getTodayAppointments() {
        log.info("Get today's appointments");

        List<AppointmentResponseDto> appointments = appointmentService.getTodayAppointments();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", appointments);
        response.put("count", appointments.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get upcoming appointments for patient
     */
    @GetMapping("/patient/{patientId}/upcoming")
    public ResponseEntity<Map<String, Object>> getUpcomingAppointments(@PathVariable UUID patientId) {
        log.info("Get upcoming appointments for patient: {}", patientId);

        List<AppointmentResponseDto> appointments = appointmentService.getUpcomingAppointments(patientId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", appointments);
        response.put("count", appointments.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get upcoming appointments for doctor
     */
    @GetMapping("/doctor/{doctorId}/upcoming")
    public ResponseEntity<Map<String, Object>> getDoctorUpcomingAppointments(@PathVariable UUID doctorId) {
        log.info("Get upcoming appointments for doctor: {}", doctorId);

        List<AppointmentResponseDto> appointments = appointmentService.getDoctorUpcomingAppointments(doctorId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", appointments);
        response.put("count", appointments.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get emergency appointments
     */
    @GetMapping("/emergency")
    public ResponseEntity<Map<String, Object>> getEmergencyAppointments() {
        log.info("Get emergency appointments");

        List<AppointmentResponseDto> appointments = appointmentService.getEmergencyAppointments();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", appointments);
        response.put("count", appointments.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Get available slots for doctor
     */
    @GetMapping("/doctor/{doctorId}/available-slots")
    public ResponseEntity<Map<String, Object>> getAvailableSlots(
            @PathVariable UUID doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        log.info("Get available slots for doctor {} on {}", doctorId, date);

        List<LocalDateTime> slots = appointmentService.getAvailableSlots(doctorId, date);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", slots);
        response.put("count", slots.size());

        return ResponseEntity.ok(response);
    }

    /**
     * Update appointment
     */
    @PutMapping("/{appointmentId}")
    public ResponseEntity<Map<String, Object>> updateAppointment(
            @PathVariable UUID appointmentId,
            @Valid @RequestBody AppointmentUpdateDto updateDto) {
        log.info("Update appointment: {}", appointmentId);

        AppointmentResponseDto appointment = appointmentService.updateAppointment(appointmentId, updateDto);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Appointment updated successfully");
        response.put("data", appointment);

        return ResponseEntity.ok(response);
    }

    /**
     * Reschedule appointment
     */
    @PatchMapping("/{appointmentId}/reschedule")
    public ResponseEntity<Map<String, Object>> rescheduleAppointment(
            @PathVariable UUID appointmentId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime newDateTime) {
        log.info("Reschedule appointment {} to {}", appointmentId, newDateTime);

        AppointmentResponseDto appointment = appointmentService.rescheduleAppointment(appointmentId, newDateTime);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Appointment rescheduled successfully");
        response.put("data", appointment);

        return ResponseEntity.ok(response);
    }

    /**
     * Confirm appointment
     */
    @PatchMapping("/{appointmentId}/confirm")
    public ResponseEntity<Map<String, Object>> confirmAppointment(@PathVariable UUID appointmentId) {
        log.info("Confirm appointment: {}", appointmentId);

        appointmentService.confirmAppointment(appointmentId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Appointment confirmed successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Check-in appointment
     */
    @PatchMapping("/{appointmentId}/check-in")
    public ResponseEntity<Map<String, Object>> checkInAppointment(@PathVariable UUID appointmentId) {
        log.info("Check-in appointment: {}", appointmentId);

        appointmentService.checkInAppointment(appointmentId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Appointment checked-in successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Start appointment
     */
    @PatchMapping("/{appointmentId}/start")
    public ResponseEntity<Map<String, Object>> startAppointment(@PathVariable UUID appointmentId) {
        log.info("Start appointment: {}", appointmentId);

        appointmentService.startAppointment(appointmentId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Appointment started successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Complete appointment
     */
    @PatchMapping("/{appointmentId}/complete")
    public ResponseEntity<Map<String, Object>> completeAppointment(@PathVariable UUID appointmentId) {
        log.info("Complete appointment: {}", appointmentId);

        appointmentService.completeAppointment(appointmentId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Appointment completed successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Cancel appointment
     */
    @PatchMapping("/{appointmentId}/cancel")
    public ResponseEntity<Map<String, Object>> cancelAppointment(
            @PathVariable UUID appointmentId,
            @RequestParam String reason,
            @RequestParam String cancelledBy) {
        log.info("Cancel appointment: {} by {}", appointmentId, cancelledBy);

        appointmentService.cancelAppointment(appointmentId, reason, cancelledBy);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Appointment cancelled successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Mark no-show
     */
    @PatchMapping("/{appointmentId}/no-show")
    public ResponseEntity<Map<String, Object>> markNoShow(@PathVariable UUID appointmentId) {
        log.info("Mark no-show: {}", appointmentId);

        appointmentService.markNoShow(appointmentId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Appointment marked as no-show");

        return ResponseEntity.ok(response);
    }

    /**
     * Update payment status
     */
    @PatchMapping("/{appointmentId}/payment")
    public ResponseEntity<Map<String, Object>> updatePaymentStatus(
            @PathVariable UUID appointmentId,
            @RequestParam String status,
            @RequestParam String paymentMethod,
            @RequestParam(required = false) String transactionId) {
        log.info("Update payment status for appointment: {}", appointmentId);

        appointmentService.updatePaymentStatus(appointmentId, status, paymentMethod, transactionId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Payment status updated successfully");

        return ResponseEntity.ok(response);
    }

    /**
     * Delete appointment
     */
    @DeleteMapping("/{appointmentId}")
    public ResponseEntity<Map<String, Object>> deleteAppointment(@PathVariable UUID appointmentId) {
        log.info("Delete appointment: {}", appointmentId);

        appointmentService.deleteAppointment(appointmentId);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Appointment deleted successfully");

        return ResponseEntity.ok(response);
    }
}

