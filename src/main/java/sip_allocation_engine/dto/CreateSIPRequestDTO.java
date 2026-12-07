package sip_allocation_engine.dto;

import sip_allocation_engine.entity.Fund;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.math.BigDecimal;

public class CreateSIPRequestDTO {

    @NotNull(message = "User ID is required")
    @Positive(message = "User ID must be positive")
    private Long userId;

    @NotBlank(message = "Fund symbol cannot be blank")
    private String fundSymbol;

    @NotNull(message = "Monthly amount is required")
    @DecimalMin(value = "0.0", inclusive = false,
            message = "Monthly amount must be greater than zero")
    private BigDecimal monthlyAmount;

    @Min(value = 1, message = "Deduction day must be at least 1")
    @Max(value = 31, message = "Deduction day cannot exceed 31")
    private int deductionDay;

    public CreateSIPRequestDTO() {
    }

    public CreateSIPRequestDTO(Long userId, String fundSymbol, BigDecimal monthlyAmount, int deductionDay) {
        this.userId = userId;
        this.fundSymbol = fundSymbol;
        this.monthlyAmount = monthlyAmount;
        this.deductionDay = deductionDay;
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

    public BigDecimal getMonthlyAmount() {
        return monthlyAmount;
    }

    public void setMonthlyAmount(BigDecimal monthlyAmount) {
        this.monthlyAmount = monthlyAmount;
    }

    public int getDeductionDay() {
        return deductionDay;
    }

    public void setDeductionDay(int deductionDay) {
        this.deductionDay = deductionDay;
    }

    @Override
    public String toString() {
        return "CreateSIPRequestDTO{" +
                "userId=" + userId +
                ", fundSymbol='" + fundSymbol + '\'' +
                ", monthlyAmount=" + monthlyAmount +
                ", deductionDay=" + deductionDay +
                '}';
    }
}
