package com.crediya.usecase.listloanapplication;

import com.crediya.model.exceptions.InvalidStatusException;
import com.crediya.model.loan.Loan;
import com.crediya.model.loan.gateways.LoanRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class ListLoanApplicationUseCase {
    private final LoanRepository loanRepository;

    public Flux<Loan> listLoanApplications() {
        return loanRepository.getAllLoans();
    }
}
