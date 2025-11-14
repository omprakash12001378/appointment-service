package com.hcs.appointmentService.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;
import java.util.UUID;

/**
 * Feign Client for DoctorService
 */
@FeignClient(name = "doctorservice", path = "/api/doctors")
public interface DoctorServiceClient {

    @GetMapping("/{doctorId}")
    ResponseEntity<Map<String, Object>> getDoctorById(@PathVariable("doctorId") UUID doctorId);
}

