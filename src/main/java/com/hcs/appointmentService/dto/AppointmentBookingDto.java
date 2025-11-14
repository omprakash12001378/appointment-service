package com.hcs.appointmentService.dto;

import com.hcs.appointmentService.entity.AppointmentType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for Appointment Booking
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentBookingDto {

    @NotNull(message = "Patient ID is required")
    private UUID patientId;

    @NotNull(message = "Doctor ID is required")
    private UUID doctorId;

    @NotNull(message = "Appointment date and time is required")
    @Future(message = "Appointment must be in the future")
    private LocalDateTime appointmentDateTime;

    @Min(value = 15, message = "Duration must be at least 15 minutes")
    @Max(value = 240, message = "Duration cannot exceed 240 minutes")
    private Integer durationMinutes = 30;

    @NotNull(message = "Appointment type is required")
    private AppointmentType appointmentType;

    @NotBlank(message = "Reason for visit is required")
    @Size(max = 1000, message = "Reason cannot exceed 1000 characters")
    private String reasonForVisit;

    @Size(max = 1000, message = "Symptoms cannot exceed 1000 characters")
    private String symptoms;

    private Boolean isEmergency = false;

    @DecimalMin(value = "0.0", message = "Consultation fee must be positive")
    private BigDecimal consultationFee;
}

