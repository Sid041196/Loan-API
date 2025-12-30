package com.loan.loan_api.integration;

import com.loan.loan_api.dto.LoanApiResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class LoanIntegrationClient {

    private final RestTemplate restTemplate = new RestTemplate();

    public LoanApiResponse fetchLoanDetails(String loanAccountNumber) {

        String url = "http://demo9993930.mockable.io/loanaccount/" + loanAccountNumber;


        return restTemplate.getForObject(url, LoanApiResponse.class);
    }
}
