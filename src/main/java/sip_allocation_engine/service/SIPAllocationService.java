package sip_allocation_engine.service;

import org.springframework.stereotype.Service;
import sip_allocation_engine.dto.response.SIPAllocationResponseDTO;
import sip_allocation_engine.entity.SIPAllocationRecord;
import sip_allocation_engine.repository.SIPAllocationRecordRepository;

import java.util.List;

@Service
public class SIPAllocationService {

    private final SIPAllocationRecordRepository allocationRecordRepository;

    public SIPAllocationService(
            SIPAllocationRecordRepository allocationRecordRepository
    ) {
        this.allocationRecordRepository = allocationRecordRepository;
    }

    public List<SIPAllocationResponseDTO> getAllAllocations() {

        return allocationRecordRepository
                .findAllByOrderByAllocationDateDesc()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public List<SIPAllocationResponseDTO> getAllocationsByUserId(Long userId) {

        return allocationRecordRepository
                .findBySip_UserIdOrderByAllocationDateDesc(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    private SIPAllocationResponseDTO convertToDTO(
            SIPAllocationRecord record
    ) {

        return new SIPAllocationResponseDTO(
                record.getId(),
                record.getSip().getId(),
                record.getSip().getUserId(),
                record.getSip().getFund().getSymbol(),
                record.getAllocationDate(),
                record.getAmount(),
                record.getNav(),
                record.getUnitsAllocated()
        );
    }
}