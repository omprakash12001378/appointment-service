package com.hcs.appointmentService.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;
import java.util.UUID;

/**
 * Feign Client for PatientService
 */
@FeignClient(name = "patientservice", path = "/api/patients")
public interface PatientServiceClient {

    @GetMapping("/{patientId}")
    ResponseEntity<Map<String, Object>> getPatientById(@PathVariable("patientId") UUID patientId);
}

