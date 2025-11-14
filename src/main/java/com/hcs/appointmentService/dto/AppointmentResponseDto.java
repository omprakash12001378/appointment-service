package com.hcs.appointmentService.dto;

import com.hcs.appointmentService.entity.AppointmentStatus;
import com.hcs.appointmentService.entity.AppointmentType;
import com.hcs.appointmentService.entity.PaymentStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for Appointment Response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentResponseDto {

    private UUID id;
    private String appointmentNumber;
    private UUID patientId;
    private UUID doctorId;
    private LocalDateTime appointmentDateTime;
    private Integer durationMinutes;
    private AppointmentType appointmentType;
    private AppointmentStatus status;
    private String reasonForVisit;
    private String symptoms;
    private String notes;
    private String diagnosis;
    private String prescription;
    private Boolean followUpRequired;
    private LocalDateTime followUpDate;
    private BigDecimal consultationFee;
    private PaymentStatus paymentStatus;
    private String paymentMethod;
    private String transactionId;
    private Boolean isEmergency;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private LocalDateTime cancelledAt;
    private String cancellationReason;
    private String cancelledBy;
    private Boolean reminderSent;
    private LocalDateTime reminderSentAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Related entities from other services
    private PatientDto patient;
    private DoctorDto doctor;
}

