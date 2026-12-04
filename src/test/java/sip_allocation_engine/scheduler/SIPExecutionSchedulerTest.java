
package sip_allocation_engine.scheduler;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import sip_allocation_engine.entity.*;
import sip_allocation_engine.repository.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SIPExecutionSchedulerTest {

    @Mock
    private InvestorSIPRepository investorSIPRepository;

    @Mock
    private FundNAVRepository fundNAVRepository;

    @Mock
    private SIPAllocationRecordRepository allocationRecordRepository;

    @InjectMocks
    private SIPExecutionScheduler scheduler;


    private InvestorSIP createSIP(BigDecimal amount) {

        Fund fund = new Fund(
                "HDFC001",
                "HDFC Flexi Cap Fund",
                "Equity",
                true
        );

        InvestorSIP sip = new InvestorSIP(
                101L,
                fund,
                amount,
                LocalDate.now().getDayOfMonth(),
                true,
                LocalDateTime.now()
        );

        sip.setId(1L);

        return sip;
    }


    @Test
    void shouldCalculateUnitsUsingHalfUpRounding() {

        // Arrange
        LocalDate today = LocalDate.now();

        InvestorSIP sip = createSIP(new BigDecimal("1.00"));

        FundNAV nav = new FundNAV(
                sip.getFund(),
                today,
                new BigDecimal("32.00")
        );

        when(investorSIPRepository.findByActiveTrueAndDeductionDay(
                today.getDayOfMonth()
        )).thenReturn(List.of(sip));

        when(allocationRecordRepository.findBySipAndAllocationDate(
                sip, today
        )).thenReturn(Optional.empty());

        when(fundNAVRepository.findByFundAndNavDate(
                sip.getFund(), today
        )).thenReturn(Optional.of(nav));


        // Act
        scheduler.executeSIPs();


        // Assert
        verify(allocationRecordRepository).save(
                argThat(record ->
                        record.getUnitsAllocated()
                                .compareTo(new BigDecimal("0.0313")) == 0
                )
        );
    }


    @Test
    void shouldSkipAllocationWhenAlreadyExecuted() {

        // Arrange
        LocalDate today = LocalDate.now();

        InvestorSIP sip = createSIP(new BigDecimal("1000.00"));

        SIPAllocationRecord existingRecord = new SIPAllocationRecord(
                sip,
                today,
                new BigDecimal("1000.00"),
                new BigDecimal("50.00"),
                new BigDecimal("20.0000")
        );

        when(investorSIPRepository.findByActiveTrueAndDeductionDay(
                today.getDayOfMonth()
        )).thenReturn(List.of(sip));

        when(allocationRecordRepository.findBySipAndAllocationDate(
                sip, today
        )).thenReturn(Optional.of(existingRecord));


        // Act
        scheduler.executeSIPs();


        // Assert
        verify(allocationRecordRepository, never()).save(any());
        verifyNoInteractions(fundNAVRepository);
    }


    @Test
    void shouldSkipAllocationWhenNAVIsMissing() {

        // Arrange
        LocalDate today = LocalDate.now();

        InvestorSIP sip = createSIP(new BigDecimal("1000.00"));

        when(investorSIPRepository.findByActiveTrueAndDeductionDay(
                today.getDayOfMonth()
        )).thenReturn(List.of(sip));

        when(allocationRecordRepository.findBySipAndAllocationDate(
                sip, today
        )).thenReturn(Optional.empty());

        when(fundNAVRepository.findByFundAndNavDate(
                sip.getFund(), today
        )).thenReturn(Optional.empty());


        // Act
        scheduler.executeSIPs();


        // Assert
        verify(allocationRecordRepository, never()).save(any());
    }


    @Test
    void shouldHandleZeroNAVWithoutSavingAllocation() {

        // Arrange
        LocalDate today = LocalDate.now();

        InvestorSIP sip = createSIP(new BigDecimal("1000.00"));

        FundNAV nav = new FundNAV(
                sip.getFund(),
                today,
                BigDecimal.ZERO
        );

        when(investorSIPRepository.findByActiveTrueAndDeductionDay(
                today.getDayOfMonth()
        )).thenReturn(List.of(sip));

        when(allocationRecordRepository.findBySipAndAllocationDate(
                sip, today
        )).thenReturn(Optional.empty());

        when(fundNAVRepository.findByFundAndNavDate(
                sip.getFund(), today
        )).thenReturn(Optional.of(nav));


        // Act
        assertDoesNotThrow(() -> scheduler.executeSIPs());


        // Assert
        verify(allocationRecordRepository, never()).save(any());
    }


    @Test
    void shouldHandleNegativeNAVWithoutSavingAllocation() {

        // Arrange
        LocalDate today = LocalDate.now();

        InvestorSIP sip = createSIP(new BigDecimal("1000.00"));

        FundNAV nav = new FundNAV(
                sip.getFund(),
                today,
                new BigDecimal("-10.00")
        );

        when(investorSIPRepository.findByActiveTrueAndDeductionDay(
                today.getDayOfMonth()
        )).thenReturn(List.of(sip));

        when(allocationRecordRepository.findBySipAndAllocationDate(
                sip, today
        )).thenReturn(Optional.empty());

        when(fundNAVRepository.findByFundAndNavDate(
                sip.getFund(), today
        )).thenReturn(Optional.of(nav));


        // Act
        scheduler.executeSIPs();


        // Assert
        verify(allocationRecordRepository, never()).save(any());
    }

}
