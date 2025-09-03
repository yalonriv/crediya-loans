package com.crediya.api.dtos;

import com.crediya.model.loan.Loan;

import java.time.LocalDate;
import java.util.List;

public record LoanOutDTO(Long dniClient,
                         Double amount,
                         LocalDate deadLine,
                         Long loanTypeId, String name, Double interesRate) {
}
