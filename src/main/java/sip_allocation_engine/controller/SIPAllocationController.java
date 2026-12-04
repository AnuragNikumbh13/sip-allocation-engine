package sip_allocation_engine.controller;

import org.springframework.web.bind.annotation.*;
import sip_allocation_engine.dto.response.SIPAllocationResponseDTO;
import sip_allocation_engine.service.SIPAllocationService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/allocations")
public class SIPAllocationController {

    private final SIPAllocationService allocationService;

    public SIPAllocationController(
            SIPAllocationService allocationService
    ) {
        this.allocationService = allocationService;
    }

    @GetMapping
    public List<SIPAllocationResponseDTO> getAllAllocations() {
        return allocationService.getAllAllocations();
    }

    @GetMapping("/user/{userId}")
    public List<SIPAllocationResponseDTO> getAllocationsByUserId(
            @PathVariable Long userId
    ) {
        return allocationService.getAllocationsByUserId(userId);
    }
}