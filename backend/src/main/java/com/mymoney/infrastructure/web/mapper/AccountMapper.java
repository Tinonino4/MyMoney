package com.mymoney.infrastructure.web.mapper;

import com.mymoney.infrastructure.web.dto.AccountResponse;
import com.mymoney.domain.model.Account;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    public AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getName(),
                account.getType(),
                account.getCurrency(),
                account.getBalance(),
                account.getIsActive()
        );
    }
}
