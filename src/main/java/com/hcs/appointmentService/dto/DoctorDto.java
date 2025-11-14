package com.hcs.appointmentService.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Doctor DTO from DoctorService (for Feign Client)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoctorDto {
    private UUID id;
    private String doctorNumber;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String specialization;
    private String qualification;
    private Integer experienceYears;
    private BigDecimal consultationFee;
    private String department;
    private String roomNumber;
}

