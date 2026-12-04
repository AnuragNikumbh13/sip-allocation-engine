
package sip_allocation_engine.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NAVServiceTest {

    @Mock
    private FundRepository fundRepository;

    @Mock
    private FundNAVRepository fundNAVRepository;

    @InjectMocks
    private NAVService navService;

    // Test 1: Successfully create NAV
    @Test
    void shouldCreateNAVSuccessfully() {

        // Arrange
        Fund fund = new Fund(
                "HDFC",
                "HDFC Mutual Fund",
                "Equity",
                true
        );

        LocalDate navDate = LocalDate.of(2026, 12, 4);
        BigDecimal navPrice = new BigDecimal("125.50");

        NAVRequestDTO request = new NAVRequestDTO(
                "HDFC",
                navDate,
                navPrice
        );

        when(fundRepository.findBySymbol("HDFC"))
                .thenReturn(Optional.of(fund));

        when(fundNAVRepository.findByFundAndNavDate(fund, navDate))
                .thenReturn(Optional.empty());

        when(fundNAVRepository.save(any(FundNAV.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        NAVResponseDTO response = navService.createNAV(request);

        // Assert
        assertNotNull(response);
        assertEquals("HDFC", response.getFundSymbol());
        assertEquals(navDate, response.getNavDate());
        assertEquals(0, navPrice.compareTo(response.getNavPrice()));

        verify(fundRepository).findBySymbol("HDFC");
        verify(fundNAVRepository).findByFundAndNavDate(fund, navDate);
        verify(fundNAVRepository).save(any(FundNAV.class));
    }

    // Test 2: Fund does not exist
    @Test
    void shouldThrowExceptionWhenFundDoesNotExist() {

        // Arrange
        NAVRequestDTO request = new NAVRequestDTO(
                "UNKNOWN",
                LocalDate.of(2026, 12, 4),
                new BigDecimal("125.50")
        );

        when(fundRepository.findBySymbol("UNKNOWN"))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                FundNotFoundException.class,
                () -> navService.createNAV(request)
        );

        verify(fundRepository).findBySymbol("UNKNOWN");
        verifyNoInteractions(fundNAVRepository);
    }

    // Test 3: NAV already exists for the fund and date
    @Test
    void shouldThrowExceptionWhenNAVAlreadyExists() {

        // Arrange
        Fund fund = new Fund(
                "HDFC",
                "HDFC Mutual Fund",
                "Equity",
                true
        );

        LocalDate navDate = LocalDate.of(2026, 12, 4);

        NAVRequestDTO request = new NAVRequestDTO(
                "HDFC",
                navDate,
                new BigDecimal("125.50")
        );

        FundNAV existingNAV = new FundNAV(
                fund,
                navDate,
                new BigDecimal("120.00")
        );

        when(fundRepository.findBySymbol("HDFC"))
                .thenReturn(Optional.of(fund));

        when(fundNAVRepository.findByFundAndNavDate(fund, navDate))
                .thenReturn(Optional.of(existingNAV));

        // Act & Assert
        assertThrows(
                NAVAlreadyExistsException.class,
                () -> navService.createNAV(request)
        );

        verify(fundRepository).findBySymbol("HDFC");
        verify(fundNAVRepository).findByFundAndNavDate(fund, navDate);

        verify(fundNAVRepository, never()).save(any(FundNAV.class));
    }

    // Test 4: Reject zero and negative NAV prices
    @Test
    void shouldRejectZeroAndNegativeNAV() {

        // Arrange
        NAVRequestDTO zeroNAVRequest = new NAVRequestDTO(
                "HDFC",
                LocalDate.of(2026, 12, 4),
                BigDecimal.ZERO
        );

        NAVRequestDTO negativeNAVRequest = new NAVRequestDTO(
                "HDFC",
                LocalDate.of(2026, 12, 4),
                new BigDecimal("-10.00")
        );

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> navService.createNAV(zeroNAVRequest)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> navService.createNAV(negativeNAVRequest)
        );

        // Invalid NAV must be rejected before repository access
        verifyNoInteractions(fundRepository, fundNAVRepository);
    }
}
