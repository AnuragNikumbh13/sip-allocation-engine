
package sip_allocation_engine.service;

import org.springframework.stereotype.Service;
import sip_allocation_engine.dto.NAVRequestDTO;
import sip_allocation_engine.dto.NAVResponseDTO;
import sip_allocation_engine.entity.Fund;
import sip_allocation_engine.entity.FundNAV;
import sip_allocation_engine.exception.FundNotFoundException;
import sip_allocation_engine.exception.NAVAlreadyExistsException;
import sip_allocation_engine.repository.FundNAVRepository;
import sip_allocation_engine.repository.FundRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class NAVService {

    private final FundRepository fundRepository;
    private final FundNAVRepository fundNAVRepository;

    public NAVService(FundRepository fundRepository,
                      FundNAVRepository fundNAVRepository) {
        this.fundRepository = fundRepository;
        this.fundNAVRepository = fundNAVRepository;
    }

    public NAVResponseDTO createNAV(NAVRequestDTO request) {

        // Validate NAV price before database operations
        if (request.getNavPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "NAV price must be greater than zero"
            );
        }

        Fund fund = fundRepository.findBySymbol(request.getFundSymbol())
                .orElseThrow(() ->
                        new FundNotFoundException("Fund not available"));

        if (fundNAVRepository
                .findByFundAndNavDate(fund, request.getNavDate())
                .isPresent()) {

            throw new NAVAlreadyExistsException(
                    "NAV already exists for this fund and date");
        }

        FundNAV fundNAV = new FundNAV(
                fund,
                request.getNavDate(),
                request.getNavPrice()
        );

        FundNAV savedNAV = fundNAVRepository.save(fundNAV);

        return new NAVResponseDTO(
                savedNAV.getId(),
                savedNAV.getFund().getSymbol(),
                savedNAV.getNavDate(),
                savedNAV.getNavPrice()
        );
    }

    // Get all NAV records
    public List<NAVResponseDTO> getAllNAVs() {
        return fundNAVRepository.findAllByOrderByNavDateAsc()
                .stream()
                .map(nav -> new NAVResponseDTO(
                        nav.getId(),
                        nav.getFund().getSymbol(),
                        nav.getNavDate(),
                        nav.getNavPrice()
                ))
                .toList();
    }

    // Get NAV history for a particular fund
    public List<NAVResponseDTO> getNAVsByFund(String fundSymbol) {

        Fund fund = fundRepository.findBySymbol(fundSymbol)
                .orElseThrow(() ->
                        new FundNotFoundException("Fund not available"));

        return fundNAVRepository
                .findByFund_SymbolOrderByNavDateAsc(fund.getSymbol())
                .stream()
                .map(nav -> new NAVResponseDTO(
                        nav.getId(),
                        nav.getFund().getSymbol(),
                        nav.getNavDate(),
                        nav.getNavPrice()
                ))
                .toList();
    }

    // Get NAV for a particular fund on a particular date
    public NAVResponseDTO getNAVByFundAndDate(
            String fundSymbol,
            LocalDate navDate
    ) {
        Fund fund = fundRepository.findBySymbol(fundSymbol)
                .orElseThrow(() ->
                        new FundNotFoundException("Fund not available"));

        FundNAV nav = fundNAVRepository
                .findByFund_SymbolAndNavDate(fund.getSymbol(), navDate)
                .orElseThrow(() ->
                        new RuntimeException("NAV not found for the given fund and date"));

        return new NAVResponseDTO(
                nav.getId(),
                nav.getFund().getSymbol(),
                nav.getNavDate(),
                nav.getNavPrice()
        );
    }

}
