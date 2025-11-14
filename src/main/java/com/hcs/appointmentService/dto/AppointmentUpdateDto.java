package com.hcs.appointmentService.dto;

import com.hcs.appointmentService.entity.AppointmentType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * DTO for Appointment Update
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentUpdateDto {

    @Future(message = "Appointment must be in the future")
    private LocalDateTime appointmentDateTime;

    @Min(value = 15)
    @Max(value = 240)
    private Integer durationMinutes;

    private AppointmentType appointmentType;

    @Size(max = 1000)
    private String reasonForVisit;

    @Size(max = 1000)
    private String symptoms;

    private String notes;

    private String diagnosis;

    private String prescription;

    private Boolean followUpRequired;

    private LocalDateTime followUpDate;

    private String paymentMethod;

    private String transactionId;
}

