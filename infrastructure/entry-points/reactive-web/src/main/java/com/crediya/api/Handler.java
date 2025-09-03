package com.crediya.api;

import com.crediya.api.dtos.CreateLoanDTO;
import com.crediya.api.dtos.ErrorResponse;
import com.crediya.api.mapper.LoanDTOMapper;
import com.crediya.api.user.UserClient;
import com.crediya.model.exceptions.ClientNotFoundException;
import com.crediya.model.exceptions.DomainException;
import com.crediya.model.exceptions.LoanTypeNotFoundException;
import com.crediya.model.loan.Loan;
import com.crediya.usecase.listloanapplication.ListLoanApplicationUseCase;
import com.crediya.usecase.loan.LoanUseCase;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;




@Component
public class Handler {

    private final LoanUseCase loanUseCase;
    private final LoanDTOMapper loanMapper;
    private final UserClient userClient;
    private final ListLoanApplicationUseCase listLoanApplicationUseCase;

    public Handler(LoanUseCase loanUseCase,
                   LoanDTOMapper loanMapper,
                   UserClient userClient, ListLoanApplicationUseCase listLoanApplicationUseCase) {
        this.loanUseCase = loanUseCase;
        this.loanMapper = loanMapper;
        this.userClient = userClient;
        this.listLoanApplicationUseCase = listLoanApplicationUseCase;
    }

    // Crear préstamo
    public Mono<ServerResponse> createLoan(ServerRequest request) {
        return request.bodyToMono(CreateLoanDTO.class)
                .flatMap(dto ->
                        Mono.zip(
                                loanUseCase.findById(dto.loanTypeId())
                                        .switchIfEmpty(Mono.error(new LoanTypeNotFoundException(dto.loanTypeId()))),
                                userClient.existsByDni(dto.dniClient())
                                        .flatMap(exists -> exists ?
                                                Mono.just(true) :
                                                Mono.error(new ClientNotFoundException())),
                                Mono.just(dto)
                        )
                )
                .flatMap(tuple -> {
                    var dto = tuple.getT3();

                    Loan loan = loanMapper.toModel(dto);
                    return loanUseCase.createLoan(loan);
                })
                .flatMap(loan -> ServerResponse.ok().bodyValue(loan))
                .onErrorResume(this::handleError);
    }

    public Mono<ServerResponse> getAllLoansApplications(ServerRequest request) {
        return listLoanApplicationUseCase.listLoanApplications()
                .collectList()
                .map(loanMapper::toResponseList)
                .flatMap(list -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(list));
    }

    private Mono<ServerResponse> handleError(Throwable error) {
        if (error instanceof DomainException domainEx) {
            return ServerResponse.status(400)
                    .bodyValue(new ErrorResponse(domainEx.getCode(), domainEx.getMessage()));
        } else if (error instanceof IllegalArgumentException) {
            return ServerResponse.status(400)
                    .bodyValue(new ErrorResponse("DATOS_INVALIDOS", error.getMessage()));
        } else {
            return ServerResponse.status(500)
                    .bodyValue(new ErrorResponse("ERROR_INTERNO", "Error del servidor"));
        }
    }


}
