package com.banking.core.service.impl;

import com.banking.core.entity.*;
import com.banking.core.service.ILoanCalculationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class LoanCalculationService implements ILoanCalculationService {

    private static final int SCALE = 2;
    private static final int CALCULATION_SCALE = 10;

    @Override
    public BigDecimal calculateMonthlyInstallment(BigDecimal principal, BigDecimal annualRate, int tenureMonths) {
        if (tenureMonths == 0) {
            return principal;
        }

        // Convert annual rate to monthly rate
        BigDecimal monthlyRate = annualRate.divide(BigDecimal.valueOf(1200), CALCULATION_SCALE, RoundingMode.HALF_UP);

        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(BigDecimal.valueOf(tenureMonths), SCALE, RoundingMode.HALF_UP);
        }

        // EMI = P × r × (1 + r)^n / ((1 + r)^n - 1)
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
        BigDecimal onePlusRPowerN = onePlusR.pow(tenureMonths);

        BigDecimal numerator = principal.multiply(monthlyRate).multiply(onePlusRPowerN);
        BigDecimal denominator = onePlusRPowerN.subtract(BigDecimal.ONE);

        return numerator.divide(denominator, SCALE, RoundingMode.HALF_UP);
    }

    @Override
    public List<LoanSchedule> generateAmortizationSchedule(Loan loan) {
        log.info("Generating amortization schedule for loan: {}", loan.getLoanNumber());

        List<LoanSchedule> schedule = new ArrayList<>();
        BigDecimal remainingPrincipal = loan.getPrincipalAmount();
        BigDecimal monthlyInstallment = loan.getMonthlyInstallment();
        BigDecimal monthlyRate = loan.getInterestRate().divide(BigDecimal.valueOf(1200), CALCULATION_SCALE,
                RoundingMode.HALF_UP);

        LocalDate currentDate = loan.getStartDate() != null ? loan.getStartDate() : LocalDate.now();

        for (int i = 1; i <= loan.getTenure(); i++) {
            // Calculate interest for this period
            BigDecimal interestDue = remainingPrincipal.multiply(monthlyRate).setScale(SCALE, RoundingMode.HALF_UP);

            // Calculate principal for this period
            BigDecimal principalDue = monthlyInstallment.subtract(interestDue);

            // Adjust last installment to account for rounding
            if (i == loan.getTenure()) {
                principalDue = remainingPrincipal;
                monthlyInstallment = principalDue.add(interestDue);
            }

            LoanSchedule installment = LoanSchedule.builder()
                    .loanId(loan.getId())
                    .installmentNumber(i)
                    .dueDate(currentDate.plusMonths(i))
                    .principalDue(principalDue)
                    .interestDue(interestDue)
                    .totalDue(principalDue.add(interestDue))
                    .status(InstallmentStatus.PENDING)
                    .build();

            schedule.add(installment);
            remainingPrincipal = remainingPrincipal.subtract(principalDue);
        }

        log.info("Generated {} installments for loan {}", schedule.size(), loan.getLoanNumber());
        return schedule;
    }

    @Override
    public BigDecimal calculateInterest(BigDecimal principal, BigDecimal annualRate, int days,
            InterestType interestType) {
        BigDecimal dailyRate = annualRate.divide(BigDecimal.valueOf(36500), CALCULATION_SCALE, RoundingMode.HALF_UP);

        if (interestType == InterestType.SIMPLE_FIXED || interestType == InterestType.SIMPLE_FLOATING) {
            // Simple Interest = P × r × t
            return principal.multiply(dailyRate).multiply(BigDecimal.valueOf(days)).setScale(SCALE,
                    RoundingMode.HALF_UP);
        } else {
            // Compound Interest = P × ((1 + r)^t - 1)
            BigDecimal onePlusR = BigDecimal.ONE.add(dailyRate);
            BigDecimal compoundFactor = onePlusR.pow(days);
            return principal.multiply(compoundFactor.subtract(BigDecimal.ONE)).setScale(SCALE, RoundingMode.HALF_UP);
        }
    }

    @Override
    public BigDecimal calculateTotalInterest(BigDecimal principal, BigDecimal annualRate, int tenureMonths,
            InterestType interestType) {
        BigDecimal monthlyInstallment = calculateMonthlyInstallment(principal, annualRate, tenureMonths);
        BigDecimal totalPayment = monthlyInstallment.multiply(BigDecimal.valueOf(tenureMonths));
        return totalPayment.subtract(principal).setScale(SCALE, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal calculateEarlyClosureAmount(Loan loan) {
        // Outstanding principal + accrued interest + 1% penalty
        BigDecimal outstandingPrincipal = loan.getOutstandingBalance();

        // Calculate accrued interest since last payment
        int daysSinceLastPayment = loan.getLastPaymentDate() != null
                ? (int) java.time.temporal.ChronoUnit.DAYS.between(loan.getLastPaymentDate().toLocalDate(),
                        LocalDate.now())
                : (int) java.time.temporal.ChronoUnit.DAYS.between(loan.getStartDate(), LocalDate.now());

        BigDecimal accruedInterest = calculateInterest(outstandingPrincipal, loan.getInterestRate(),
                daysSinceLastPayment, loan.getInterestType());

        // 1% early closure penalty
        BigDecimal penalty = outstandingPrincipal.multiply(BigDecimal.valueOf(0.01)).setScale(SCALE,
                RoundingMode.HALF_UP);

        return outstandingPrincipal.add(accruedInterest).add(penalty);
    }

    @Override
    public List<LoanSchedule> recalculateSchedule(Loan loan, BigDecimal prepaymentAmount) {
        log.info("Recalculating schedule for loan {} after prepayment of {}", loan.getLoanNumber(), prepaymentAmount);

        // Reduce outstanding principal
        BigDecimal newPrincipal = loan.getOutstandingBalance().subtract(prepaymentAmount);

        // Create temporary loan object with new principal
        Loan tempLoan = Loan.builder()
                .id(loan.getId())
                .principalAmount(newPrincipal)
                .interestRate(loan.getInterestRate())
                .interestType(loan.getInterestType())
                .tenure(loan.getTenure())
                .monthlyInstallment(calculateMonthlyInstallment(newPrincipal, loan.getInterestRate(), loan.getTenure()))
                .startDate(LocalDate.now())
                .build();

        return generateAmortizationSchedule(tempLoan);
    }
}
