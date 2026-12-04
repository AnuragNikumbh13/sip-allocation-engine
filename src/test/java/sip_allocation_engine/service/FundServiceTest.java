
package sip_allocation_engine.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import sip_allocation_engine.dto.CreateFundRequestDTO;
import sip_allocation_engine.dto.FundResponseDTO;
import sip_allocation_engine.entity.Fund;
import sip_allocation_engine.entity.FundNAV;
import sip_allocation_engine.exception.FundNotFoundException;
import sip_allocation_engine.repository.FundNAVRepository;
import sip_allocation_engine.repository.FundRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FundServiceTest {

    @Mock
    private FundRepository fundRepository;

    @Mock
    private FundNAVRepository fundNAVRepository;

    @InjectMocks
    private FundService fundService;

    // Test 1: Create a new fund successfully
    @Test
    void shouldCreateFund() {

        // Arrange
        CreateFundRequestDTO request = new CreateFundRequestDTO(
                "HDFC",
                "HDFC Mutual Fund",
                "Equity",
                true
        );

        Fund savedFund = new Fund(
                "HDFC",
                "HDFC Mutual Fund",
                "Equity",
                true
        );
        savedFund.setId(1L);

        when(fundRepository.save(any(Fund.class)))
                .thenReturn(savedFund);

        // Act
        FundResponseDTO response = fundService.createFund(request);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("HDFC", response.getSymbol());
        assertEquals("HDFC Mutual Fund", response.getName());
        assertEquals("Equity", response.getCategory());
        assertTrue(response.isActive());
        assertNull(response.getCurrentNav());

        verify(fundRepository).save(any(Fund.class));
        verifyNoInteractions(fundNAVRepository);
    }

    // Test 2: Get a fund by its symbol with its latest NAV
    @Test
    void shouldGetFundBySymbol() {

        // Arrange
        Fund fund = new Fund(
                "HDFC",
                "HDFC Mutual Fund",
                "Equity",
                true
        );
        fund.setId(1L);

        FundNAV latestNAV = new FundNAV(
                fund,
                LocalDate.of(2026, 12, 4),
                new BigDecimal("125.50")
        );

        when(fundRepository.findBySymbol("HDFC"))
                .thenReturn(Optional.of(fund));

        when(fundNAVRepository.findTopByFundOrderByNavDateDesc(fund))
                .thenReturn(Optional.of(latestNAV));

        // Act
        FundResponseDTO response = fundService.getFundBySymbol("HDFC");

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("HDFC", response.getSymbol());
        assertEquals("HDFC Mutual Fund", response.getName());
        assertEquals(0,
                new BigDecimal("125.50").compareTo(response.getCurrentNav()));

        verify(fundRepository).findBySymbol("HDFC");
        verify(fundNAVRepository).findTopByFundOrderByNavDateDesc(fund);
    }

    // Test 3: Throw an exception when the requested fund does not exist
    @Test
    void shouldThrowExceptionWhenFundNotFound() {

        // Arrange
        when(fundRepository.findBySymbol("UNKNOWN"))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                FundNotFoundException.class,
                () -> fundService.getFundBySymbol("UNKNOWN")
        );

        verify(fundRepository).findBySymbol("UNKNOWN");
        verifyNoInteractions(fundNAVRepository);
    }

    // Test 4: Get all funds with their latest NAV values
    @Test
    void shouldGetAllFunds() {

        // Arrange
        Fund fund1 = new Fund(
                "HDFC",
                "HDFC Mutual Fund",
                "Equity",
                true
        );
        fund1.setId(1L);

        Fund fund2 = new Fund(
                "ICICI",
                "ICICI Mutual Fund",
                "Debt",
                true
        );
        fund2.setId(2L);

        FundNAV nav1 = new FundNAV(
                fund1,
                LocalDate.of(2026, 12, 4),
                new BigDecimal("125.50")
        );

        FundNAV nav2 = new FundNAV(
                fund2,
                LocalDate.of(2026, 12, 4),
                new BigDecimal("98.75")
        );

        when(fundRepository.findAll())
                .thenReturn(List.of(fund1, fund2));

        when(fundNAVRepository.findTopByFundOrderByNavDateDesc(fund1))
                .thenReturn(Optional.of(nav1));

        when(fundNAVRepository.findTopByFundOrderByNavDateDesc(fund2))
                .thenReturn(Optional.of(nav2));

        // Act
        List<FundResponseDTO> response = fundService.getAllFunds();

        // Assert
        assertNotNull(response);
        assertEquals(2, response.size());

        assertEquals("HDFC", response.get(0).getSymbol());
        assertEquals(0,
                new BigDecimal("125.50").compareTo(response.get(0).getCurrentNav()));

        assertEquals("ICICI", response.get(1).getSymbol());
        assertEquals(0,
                new BigDecimal("98.75").compareTo(response.get(1).getCurrentNav()));

        verify(fundRepository).findAll();
        verify(fundNAVRepository).findTopByFundOrderByNavDateDesc(fund1);
        verify(fundNAVRepository).findTopByFundOrderByNavDateDesc(fund2);
    }

    // Test 5: Return an empty list when no funds exist
    @Test
    void shouldReturnEmptyListWhenNoFundsExist() {

        // Arrange
        when(fundRepository.findAll())
                .thenReturn(List.of());

        // Act
        List<FundResponseDTO> response = fundService.getAllFunds();

        // Assert
        assertNotNull(response);
        assertTrue(response.isEmpty());

        verify(fundRepository).findAll();
        verifyNoInteractions(fundNAVRepository);
    }
}
