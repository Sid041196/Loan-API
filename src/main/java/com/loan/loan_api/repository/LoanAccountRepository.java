package com.loan.loan_api.repository;

import com.loan.loan_api.entity.LoanAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanAccountRepository extends JpaRepository<LoanAccount, Long> {
    LoanAccount findByLoanAccountNumber(String loanAccountNumber);

}
