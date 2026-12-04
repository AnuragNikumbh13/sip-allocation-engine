package sip_allocation_engine.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SIPAllocationResponseDTO {

    private Long id;
    private Long sipId;
    private Long userId;
    private String fundSymbol;
    private LocalDate allocationDate;
    private BigDecimal amount;
    private BigDecimal nav;
    private BigDecimal unitsAllocated;

    public SIPAllocationResponseDTO(
            Long id,
            Long sipId,
            Long userId,
            String fundSymbol,
            LocalDate allocationDate,
            BigDecimal amount,
            BigDecimal nav,
            BigDecimal unitsAllocated
    ) {
        this.id = id;
        this.sipId = sipId;
        this.userId = userId;
        this.fundSymbol = fundSymbol;
        this.allocationDate = allocationDate;
        this.amount = amount;
        this.nav = nav;
        this.unitsAllocated = unitsAllocated;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSipId() {
        return sipId;
    }

    public void setSipId(Long sipId) {
        this.sipId = sipId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getFundSymbol() {
        return fundSymbol;
    }

    public void setFundSymbol(String fundSymbol) {
        this.fundSymbol = fundSymbol;
    }

    public LocalDate getAllocationDate() {
        return allocationDate;
    }

    public void setAllocationDate(LocalDate allocationDate) {
        this.allocationDate = allocationDate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getNav() {
        return nav;
    }

    public void setNav(BigDecimal nav) {
        this.nav = nav;
    }

    public BigDecimal getUnitsAllocated() {
        return unitsAllocated;
    }

    public void setUnitsAllocated(BigDecimal unitsAllocated) {
        this.unitsAllocated = unitsAllocated;
    }

    @Override
    public String toString() {
        return "SIPAllocationResponseDTO{" +
                "id=" + id +
                ", sipId=" + sipId +
                ", userId=" + userId +
                ", fundSymbol='" + fundSymbol + '\'' +
                ", allocationDate=" + allocationDate +
                ", amount=" + amount +
                ", nav=" + nav +
                ", unitsAllocated=" + unitsAllocated +
                '}';
    }
}