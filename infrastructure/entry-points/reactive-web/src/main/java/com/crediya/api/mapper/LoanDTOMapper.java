package com.crediya.api.mapper;

import com.crediya.api.dtos.CreateLoanDTO;
import com.crediya.api.dtos.EditLoanDTO;
import com.crediya.api.dtos.LoanOutDTO;
import com.crediya.model.loan.Loan;
import org.mapstruct.Mapper;
import reactor.core.publisher.Flux;

import java.util.List;

@Mapper(componentModel = "spring")
public interface LoanDTOMapper {
    Loan toModel(CreateLoanDTO createUserDTO);
    List<LoanOutDTO> toResponseList(List<Loan> loans);
}
