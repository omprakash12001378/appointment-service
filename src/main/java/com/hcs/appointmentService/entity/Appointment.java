package com.hcs.appointmentService.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Appointment Entity
 */
@Entity
@Table(name = "appointments",
       indexes = {
           @Index(name = "idx_appointment_patient_id", columnList = "patient_id"),
           @Index(name = "idx_appointment_doctor_id", columnList = "doctor_id"),
           @Index(name = "idx_appointment_date", columnList = "appointment_date_time"),
           @Index(name = "idx_appointment_status", columnList = "status"),
           @Index(name = "idx_appointment_number", columnList = "appointment_number")
       })
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "appointment_number", unique = true, nullable = false, length = 50)
    private String appointmentNumber; // e.g., APT-2025-00001

    @Column(name = "patient_id", nullable = false)
    private UUID patientId; // Reference to Patient from PatientService

    @Column(name = "doctor_id", nullable = false)
    private UUID doctorId; // Reference to Doctor from DoctorService

    @Column(name = "appointment_date_time", nullable = false)
    private LocalDateTime appointmentDateTime;

    @Column(name = "duration_minutes")
    @Builder.Default
    private Integer durationMinutes = 30;

    @Column(name = "appointment_type", length = 50)
    @Enumerated(EnumType.STRING)
    private AppointmentType appointmentType;

    @Column(name = "status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private AppointmentStatus status = AppointmentStatus.SCHEDULED;

    @Column(name = "reason_for_visit", columnDefinition = "TEXT")
    private String reasonForVisit;

    @Column(name = "symptoms", columnDefinition = "TEXT")
    private String symptoms;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes; // Doctor's notes

    @Column(name = "diagnosis", columnDefinition = "TEXT")
    private String diagnosis;

    @Column(name = "prescription", columnDefinition = "TEXT")
    private String prescription;

    @Column(name = "follow_up_required")
    @Builder.Default
    private Boolean followUpRequired = false;

    @Column(name = "follow_up_date")
    private LocalDateTime followUpDate;

    @Column(name = "consultation_fee", precision = 10, scale = 2)
    private BigDecimal consultationFee;

    @Column(name = "payment_status", length = 20)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Column(name = "transaction_id", length = 100)
    private String transactionId;

    @Column(name = "is_emergency")
    @Builder.Default
    private Boolean isEmergency = false;

    @Column(name = "check_in_time")
    private LocalDateTime checkInTime;

    @Column(name = "check_out_time")
    private LocalDateTime checkOutTime;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "cancellation_reason", columnDefinition = "TEXT")
    private String cancellationReason;

    @Column(name = "cancelled_by")
    private String cancelledBy; // PATIENT, DOCTOR, ADMIN

    @Column(name = "reminder_sent")
    @Builder.Default
    private Boolean reminderSent = false;

    @Column(name = "reminder_sent_at")
    private LocalDateTime reminderSentAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Helper method to check if appointment is upcoming
    public boolean isUpcoming() {
        return appointmentDateTime.isAfter(LocalDateTime.now()) &&
               status == AppointmentStatus.SCHEDULED;
    }

    // Helper method to check if appointment is today
    public boolean isToday() {
        return appointmentDateTime.toLocalDate().equals(LocalDateTime.now().toLocalDate());
    }
}

