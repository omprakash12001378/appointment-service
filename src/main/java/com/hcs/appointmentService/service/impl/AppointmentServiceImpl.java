package com.hcs.appointmentService.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcs.appointmentService.client.DoctorServiceClient;
import com.hcs.appointmentService.client.PatientServiceClient;
import com.hcs.appointmentService.dto.*;
import com.hcs.appointmentService.entity.Appointment;
import com.hcs.appointmentService.entity.AppointmentStatus;
import com.hcs.appointmentService.entity.PaymentStatus;
import com.hcs.appointmentService.exception.AppointmentConflictException;
import com.hcs.appointmentService.exception.ResourceNotFoundException;
import com.hcs.appointmentService.repository.AppointmentRepository;
import com.hcs.appointmentService.service.AppointmentService;
import com.hcs.appointmentService.service.NotificationProducerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientServiceClient patientServiceClient;
    private final DoctorServiceClient doctorServiceClient;
    private final ModelMapper modelMapper;
    private final ObjectMapper objectMapper;
    private final NotificationProducerService notificationProducerService;

    @Override
    @Transactional
    public AppointmentResponseDto bookAppointment(AppointmentBookingDto bookingDto) {
        log.info("Booking appointment for patient: {} with doctor: {}",
                 bookingDto.getPatientId(), bookingDto.getDoctorId());

        // Validate patient exists
        validatePatientExists(bookingDto.getPatientId());

        // Validate doctor exists
        validateDoctorExists(bookingDto.getDoctorId());

        // Calculate end time
        LocalDateTime endTime = bookingDto.getAppointmentDateTime()
                .plusMinutes(bookingDto.getDurationMinutes());

        // Check doctor availability
        if (!checkDoctorAvailability(bookingDto.getDoctorId(),
                                     bookingDto.getAppointmentDateTime(), endTime)) {
            throw new AppointmentConflictException(
                "Doctor is not available at the requested time. Please choose a different slot.");
        }

        // Create appointment
        Appointment appointment = modelMapper.map(bookingDto, Appointment.class);
        appointment.setAppointmentNumber(generateAppointmentNumber());
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointment.setPaymentStatus(PaymentStatus.PENDING);
        appointment.setReminderSent(false);

        Appointment savedAppointment = appointmentRepository.save(appointment);
        log.info("Appointment booked successfully with ID: {}", savedAppointment.getId());

        // Send notification to patient
        try {
            sendAppointmentBookingNotification(savedAppointment);
        } catch (Exception e) {
            log.error("Failed to send appointment booking notification", e);
        }

        return mapToResponseDto(savedAppointment);
    }

    @Override
    @Transactional(readOnly = true)
    public AppointmentResponseDto getAppointmentById(UUID appointmentId) {
        log.info("Fetching appointment by ID: {}", appointmentId);
        Appointment appointment = findAppointmentById(appointmentId);
        return mapToResponseDto(appointment);
    }

    @Override
    @Transactional(readOnly = true)
    public AppointmentResponseDto getAppointmentByNumber(String appointmentNumber) {
        log.info("Fetching appointment by number: {}", appointmentNumber);
        Appointment appointment = appointmentRepository.findByAppointmentNumber(appointmentNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Appointment not found with number: " + appointmentNumber));
        return mapToResponseDto(appointment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponseDto> getAllAppointments() {
        log.info("Fetching all appointments");
        return appointmentRepository.findAll().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponseDto> getAppointmentsByPatient(UUID patientId) {
        log.info("Fetching appointments for patient: {}", patientId);
        return appointmentRepository.findByPatientId(patientId).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponseDto> getAppointmentsByDoctor(UUID doctorId) {
        log.info("Fetching appointments for doctor: {}", doctorId);
        return appointmentRepository.findByDoctorId(doctorId).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponseDto> getAppointmentsByStatus(AppointmentStatus status) {
        log.info("Fetching appointments by status: {}", status);
        return appointmentRepository.findByStatus(status).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponseDto> getAppointmentsByDateRange(
            LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Fetching appointments between {} and {}", startDate, endDate);
        return appointmentRepository.findByDateRangeAndStatus(
                startDate, endDate, AppointmentStatus.SCHEDULED).stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponseDto> getTodayAppointments() {
        log.info("Fetching today's appointments");
        return appointmentRepository.findTodayAppointments().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponseDto> getUpcomingAppointments(UUID patientId) {
        log.info("Fetching upcoming appointments for patient: {}", patientId);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime futureDate = now.plusMonths(3);
        return appointmentRepository.findByPatientIdAndDateRange(patientId, now, futureDate)
                .stream()
                .filter(a -> a.getStatus() == AppointmentStatus.SCHEDULED ||
                            a.getStatus() == AppointmentStatus.CONFIRMED)
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponseDto> getDoctorUpcomingAppointments(UUID doctorId) {
        log.info("Fetching upcoming appointments for doctor: {}", doctorId);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime futureDate = now.plusMonths(1);
        return appointmentRepository.findByDoctorIdAndDateRange(doctorId, now, futureDate)
                .stream()
                .filter(a -> a.getStatus() == AppointmentStatus.SCHEDULED ||
                            a.getStatus() == AppointmentStatus.CONFIRMED)
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponseDto> getEmergencyAppointments() {
        log.info("Fetching emergency appointments");
        return appointmentRepository.findEmergencyAppointments().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AppointmentResponseDto updateAppointment(UUID appointmentId, AppointmentUpdateDto updateDto) {
        log.info("Updating appointment: {}", appointmentId);
        Appointment appointment = findAppointmentById(appointmentId);

        if (updateDto.getAppointmentDateTime() != null) {
            LocalDateTime endTime = updateDto.getAppointmentDateTime()
                    .plusMinutes(updateDto.getDurationMinutes() != null ?
                                updateDto.getDurationMinutes() : appointment.getDurationMinutes());

            if (!checkDoctorAvailability(appointment.getDoctorId(),
                                        updateDto.getAppointmentDateTime(), endTime)) {
                throw new AppointmentConflictException("Doctor is not available at the new time");
            }
            appointment.setAppointmentDateTime(updateDto.getAppointmentDateTime());
        }

        if (updateDto.getDurationMinutes() != null) appointment.setDurationMinutes(updateDto.getDurationMinutes());
        if (updateDto.getAppointmentType() != null) appointment.setAppointmentType(updateDto.getAppointmentType());
        if (updateDto.getReasonForVisit() != null) appointment.setReasonForVisit(updateDto.getReasonForVisit());
        if (updateDto.getSymptoms() != null) appointment.setSymptoms(updateDto.getSymptoms());
        if (updateDto.getNotes() != null) appointment.setNotes(updateDto.getNotes());
        if (updateDto.getDiagnosis() != null) appointment.setDiagnosis(updateDto.getDiagnosis());
        if (updateDto.getPrescription() != null) appointment.setPrescription(updateDto.getPrescription());
        if (updateDto.getFollowUpRequired() != null) appointment.setFollowUpRequired(updateDto.getFollowUpRequired());
        if (updateDto.getFollowUpDate() != null) appointment.setFollowUpDate(updateDto.getFollowUpDate());
        if (updateDto.getPaymentMethod() != null) appointment.setPaymentMethod(updateDto.getPaymentMethod());
        if (updateDto.getTransactionId() != null) appointment.setTransactionId(updateDto.getTransactionId());

        Appointment updatedAppointment = appointmentRepository.save(appointment);
        log.info("Appointment updated successfully: {}", appointmentId);

        return mapToResponseDto(updatedAppointment);
    }

    @Override
    @Transactional
    public AppointmentResponseDto rescheduleAppointment(UUID appointmentId, LocalDateTime newDateTime) {
        log.info("Rescheduling appointment {} to {}", appointmentId, newDateTime);
        Appointment appointment = findAppointmentById(appointmentId);

        if (appointment.getStatus() == AppointmentStatus.COMPLETED ||
            appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new IllegalStateException("Cannot reschedule a completed or cancelled appointment");
        }

        LocalDateTime endTime = newDateTime.plusMinutes(appointment.getDurationMinutes());
        if (!checkDoctorAvailability(appointment.getDoctorId(), newDateTime, endTime)) {
            throw new AppointmentConflictException("Doctor is not available at the new time");
        }

        appointment.setAppointmentDateTime(newDateTime);
        appointment.setStatus(AppointmentStatus.RESCHEDULED);

        Appointment rescheduledAppointment = appointmentRepository.save(appointment);
        log.info("Appointment rescheduled successfully: {}", appointmentId);

        return mapToResponseDto(rescheduledAppointment);
    }

    @Override
    @Transactional
    public void confirmAppointment(UUID appointmentId) {
        log.info("Confirming appointment: {}", appointmentId);
        Appointment appointment = findAppointmentById(appointmentId);
        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointmentRepository.save(appointment);
        log.info("Appointment confirmed: {}", appointmentId);
    }

    @Override
    @Transactional
    public void checkInAppointment(UUID appointmentId) {
        log.info("Checking in appointment: {}", appointmentId);
        Appointment appointment = findAppointmentById(appointmentId);
        appointment.setStatus(AppointmentStatus.CHECKED_IN);
        appointment.setCheckInTime(LocalDateTime.now());
        appointmentRepository.save(appointment);
        log.info("Appointment checked in: {}", appointmentId);
    }

    @Override
    @Transactional
    public void startAppointment(UUID appointmentId) {
        log.info("Starting appointment: {}", appointmentId);
        Appointment appointment = findAppointmentById(appointmentId);
        appointment.setStatus(AppointmentStatus.IN_PROGRESS);
        appointmentRepository.save(appointment);
        log.info("Appointment started: {}", appointmentId);
    }

    @Override
    @Transactional
    public void completeAppointment(UUID appointmentId) {
        log.info("Completing appointment: {}", appointmentId);
        Appointment appointment = findAppointmentById(appointmentId);
        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointment.setCheckOutTime(LocalDateTime.now());
        appointmentRepository.save(appointment);
        log.info("Appointment completed: {}", appointmentId);
    }

    @Override
    @Transactional
    public void cancelAppointment(UUID appointmentId, String reason, String cancelledBy) {
        log.info("Cancelling appointment: {} by {}", appointmentId, cancelledBy);
        Appointment appointment = findAppointmentById(appointmentId);

        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel a completed appointment");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancelledAt(LocalDateTime.now());
        appointment.setCancellationReason(reason);
        appointment.setCancelledBy(cancelledBy);

        appointmentRepository.save(appointment);
        log.info("Appointment cancelled: {}", appointmentId);
    }

    @Override
    @Transactional
    public void markNoShow(UUID appointmentId) {
        log.info("Marking appointment as no-show: {}", appointmentId);
        Appointment appointment = findAppointmentById(appointmentId);
        appointment.setStatus(AppointmentStatus.NO_SHOW);
        appointmentRepository.save(appointment);
        log.info("Appointment marked as no-show: {}", appointmentId);
    }

    @Override
    @Transactional
    public void updatePaymentStatus(UUID appointmentId, String status,
                                    String paymentMethod, String transactionId) {
        log.info("Updating payment status for appointment: {}", appointmentId);
        Appointment appointment = findAppointmentById(appointmentId);
        appointment.setPaymentStatus(PaymentStatus.valueOf(status));
        appointment.setPaymentMethod(paymentMethod);
        appointment.setTransactionId(transactionId);
        appointmentRepository.save(appointment);
        log.info("Payment status updated: {}", appointmentId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkDoctorAvailability(UUID doctorId, LocalDateTime startTime, LocalDateTime endTime) {
        List<Appointment> conflicts = appointmentRepository.findConflictingAppointments(
                doctorId, startTime, endTime);
        return conflicts.isEmpty();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LocalDateTime> getAvailableSlots(UUID doctorId, LocalDateTime date) {
        log.info("Getting available slots for doctor {} on {}", doctorId, date);

        List<LocalDateTime> availableSlots = new ArrayList<>();
        LocalDateTime startOfDay = date.withHour(9).withMinute(0);
        LocalDateTime endOfDay = date.withHour(17).withMinute(0);

        LocalDateTime currentSlot = startOfDay;
        while (currentSlot.isBefore(endOfDay)) {
            LocalDateTime slotEnd = currentSlot.plusMinutes(30);
            if (checkDoctorAvailability(doctorId, currentSlot, slotEnd)) {
                availableSlots.add(currentSlot);
            }
            currentSlot = slotEnd;
        }

        return availableSlots;
    }

    @Override
    @Transactional
    public void deleteAppointment(UUID appointmentId) {
        log.info("Deleting appointment: {}", appointmentId);
        Appointment appointment = findAppointmentById(appointmentId);
        appointmentRepository.delete(appointment);
        log.info("Appointment deleted: {}", appointmentId);
    }

    // Helper methods

    private Appointment findAppointmentById(UUID appointmentId) {
        return appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Appointment not found with ID: " + appointmentId));
    }

    private void validatePatientExists(UUID patientId) {
        try {
            patientServiceClient.getPatientById(patientId);
        } catch (Exception e) {
            log.error("Patient not found with ID: {}", patientId);
            throw new ResourceNotFoundException("Patient not found with ID: " + patientId);
        }
    }

    private void validateDoctorExists(UUID doctorId) {
        try {
            doctorServiceClient.getDoctorById(doctorId);
        } catch (Exception e) {
            log.error("Doctor not found with ID: {}", doctorId);
            throw new ResourceNotFoundException("Doctor not found with ID: " + doctorId);
        }
    }

    private AppointmentResponseDto mapToResponseDto(Appointment appointment) {
        AppointmentResponseDto dto = modelMapper.map(appointment, AppointmentResponseDto.class);

        // Fetch patient details
        try {
            var patientResponse = patientServiceClient.getPatientById(appointment.getPatientId());
            if (patientResponse.getStatusCode().is2xxSuccessful() && patientResponse.getBody() != null) {
                Map<String, Object> responseBody = patientResponse.getBody();
                Object patientData = responseBody.get("data");
                if (patientData != null) {
                    PatientDto patientDto = objectMapper.convertValue(patientData, PatientDto.class);
                    dto.setPatient(patientDto);
                }
            }
        } catch (Exception e) {
            log.warn("Could not fetch patient details: {}", e.getMessage());
        }

        // Fetch doctor details
        try {
            var doctorResponse = doctorServiceClient.getDoctorById(appointment.getDoctorId());
            if (doctorResponse.getStatusCode().is2xxSuccessful() && doctorResponse.getBody() != null) {
                Map<String, Object> responseBody = doctorResponse.getBody();
                Object doctorData = responseBody.get("data");
                if (doctorData != null) {
                    DoctorDto doctorDto = objectMapper.convertValue(doctorData, DoctorDto.class);
                    dto.setDoctor(doctorDto);
                }
            }
        } catch (Exception e) {
            log.warn("Could not fetch doctor details: {}", e.getMessage());
        }

        return dto;
    }

    private String generateAppointmentNumber() {
        String year = String.valueOf(Year.now().getValue());
        long count = appointmentRepository.count() + 1;
        return String.format("APT-%s-%05d", year, count);
    }

    private void sendAppointmentBookingNotification(Appointment appointment) {
        try {
            // Get patient details
            var patientResponse = patientServiceClient.getPatientById(appointment.getPatientId());
            String patientEmail = null;
            String patientName = null;

            if (patientResponse.getStatusCode().is2xxSuccessful() && patientResponse.getBody() != null) {
                Map<String, Object> responseBody = patientResponse.getBody();
                Object patientData = responseBody.get("data");
                if (patientData != null) {
                    PatientDto patient = objectMapper.convertValue(patientData, PatientDto.class);
                    patientEmail = patient.getEmail();
                    patientName = patient.getFirstName() + " " + patient.getLastName();
                }
            }

            // Get doctor details
            var doctorResponse = doctorServiceClient.getDoctorById(appointment.getDoctorId());
            String doctorName = "Doctor";
            String doctorSpecialization = "";

            if (doctorResponse.getStatusCode().is2xxSuccessful() && doctorResponse.getBody() != null) {
                Map<String, Object> responseBody = doctorResponse.getBody();
                Object doctorData = responseBody.get("data");
                if (doctorData != null) {
                    DoctorDto doctor = objectMapper.convertValue(doctorData, DoctorDto.class);
                    doctorName = "Dr. " + doctor.getFirstName() + " " + doctor.getLastName();
                    doctorSpecialization = doctor.getSpecialization();
                }
            }

            if (patientEmail != null) {
                Map<String, Object> notificationData = new java.util.HashMap<>();
                notificationData.put("appointmentNumber", appointment.getAppointmentNumber());
                notificationData.put("patientName", patientName);
                notificationData.put("doctorName", doctorName);
                notificationData.put("specialization", doctorSpecialization);
                notificationData.put("appointmentDate", appointment.getAppointmentDateTime().toLocalDate().toString());
                notificationData.put("appointmentTime", appointment.getAppointmentDateTime().toLocalTime().toString());
                notificationData.put("duration", appointment.getDurationMinutes() + " minutes");
                notificationData.put("status", appointment.getStatus().toString());

                NotificationEvent event = NotificationEvent.builder()
                        .eventType("APPOINTMENT_BOOKING")
                        .recipientEmail(patientEmail)
                        .recipientName(patientName)
                        .subject("Appointment Confirmation - " + appointment.getAppointmentNumber())
                        .templateName("appointment-booking")
                        .data(notificationData)
                        .timestamp(LocalDateTime.now())
                        .build();

                notificationProducerService.sendNotification(event);
            }
        } catch (Exception e) {
            log.error("Error sending appointment booking notification", e);
        }
    }
}

