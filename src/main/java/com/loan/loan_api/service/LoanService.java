package com.loan.loan_api.service;

import com.loan.loan_api.dto.LoanApiResponse;
import com.loan.loan_api.entity.LoanAccount;
import com.loan.loan_api.repository.LoanAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class LoanService {

    private static final Logger log = LoggerFactory.getLogger(LoanService.class);

    private final LoanAccountRepository repository;
    private final RestTemplate restTemplate = new RestTemplate();

    public LoanService(LoanAccountRepository repository) {
        this.repository = repository;
    }

    public LoanApiResponse getLoan(String loanAccountNumber) {

        log.info("Request received for loan account {}", loanAccountNumber);


        // Fisrt — Check DB
        LoanAccount existing = repository.findByLoanAccountNumber(loanAccountNumber);

        if (existing != null) {
            log.info("Record found in DB. Returning from DB without calling external API.");

            LoanApiResponse dto = new LoanApiResponse();
            dto.setLoanAccountNumber(existing.getLoanAccountNumber());
            dto.setDueDate(existing.getDueDate());
            dto.setEmiAmount(existing.getEmiAmount());

            return dto;
        }

        log.info("Record not present in DB. Calling external API...");


        // CALL EXTERNAL API
        String url = "http://demo9993930.mockable.io/loanaccount/" + loanAccountNumber;

        Map<String, Object> resp;

        try {
            resp = restTemplate.getForObject(url, Map.class);
        } catch (HttpClientErrorException.NotFound ex) {
            log.error("External API returned 404 for account {}", loanAccountNumber);

            LoanApiResponse dto = new LoanApiResponse();
            dto.setLoanAccountNumber(loanAccountNumber);
            dto.setDueDate(null);
            dto.setEmiAmount(null);

            return dto;
        }

        log.debug("External API response: {}", resp);

        List<Map<String, Object>> emiList =
                (List<Map<String, Object>>) resp.get("emiDetails");

        Map<String, Object> dueEmi = null;

        if (emiList != null) {
            dueEmi = emiList.stream()
                    .filter(e -> Boolean.TRUE.equals(e.get("dueStatus")))
                    .findFirst()
                    .orElse(null);
        }

        LoanApiResponse dto = new LoanApiResponse();
        dto.setLoanAccountNumber((String) resp.get("loanAccountNumber"));

        if (dueEmi == null) {
            log.warn("No due EMI found in external API. Returning null values.");

            dto.setDueDate(null);
            dto.setEmiAmount(null);

            return dto;
        }

        dto.setDueDate((String) dueEmi.get("month"));
        dto.setEmiAmount(new BigDecimal(dueEmi.get("emiAmount").toString()));

        log.info("Saving new record to DB");

        LoanAccount entity = new LoanAccount();
        entity.setLoanAccountNumber(dto.getLoanAccountNumber());
        entity.setDueDate(dto.getDueDate());
        entity.setEmiAmount(dto.getEmiAmount());

        repository.save(entity);

        log.info("Record saved successfully");

        return dto;
    }
}
