package com.hcs.appointmentService.dto;

import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Patient DTO from PatientService (for Feign Client)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientDto {
    private UUID id;
    private String patientNumber;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private String bloodGroup;
}

