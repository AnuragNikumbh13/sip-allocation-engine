
package sip_allocation_engine.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import sip_allocation_engine.dto.NAVRequestDTO;
import sip_allocation_engine.dto.NAVResponseDTO;
import sip_allocation_engine.service.NAVService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/nav")
public class NAVController {

    private final NAVService navService;

    public NAVController(NAVService navService) {
        this.navService = navService;
    }

    // Create NAV
    @PostMapping
    public NAVResponseDTO createNAV(@RequestBody NAVRequestDTO request) {
        return navService.createNAV(request);
    }

    // Get all NAV records
    @GetMapping
    public List<NAVResponseDTO> getAllNAVs() {
        return navService.getAllNAVs();
    }

    // Get NAV history by fund, optionally filtered by date
    @GetMapping("/{fundSymbol}")
    public ResponseEntity<?> getNAVsByFund(
            @PathVariable String fundSymbol,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date) {

        if (date != null) {
            return ResponseEntity.ok(
                    navService.getNAVByFundAndDate(fundSymbol, date)
            );
        }

        return ResponseEntity.ok(
                navService.getNAVsByFund(fundSymbol)
        );
    }
}
