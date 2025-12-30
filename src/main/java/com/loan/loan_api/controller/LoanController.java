package com.loan.loan_api.controller;

import com.loan.loan_api.dto.LoanApiResponse;
import com.loan.loan_api.service.LoanService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/loan")
public class LoanController {

    private static final Logger log = LoggerFactory.getLogger(LoanController.class);

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping("/{loanAccountNumber}")
    public LoanApiResponse getLoanDetails(@PathVariable String loanAccountNumber) {

        log.info("API called: GET /loan/{}", loanAccountNumber);

        LoanApiResponse response = loanService.getLoan(loanAccountNumber);

        log.info("API response ready for account {}", loanAccountNumber);

        return response;
    }
}
