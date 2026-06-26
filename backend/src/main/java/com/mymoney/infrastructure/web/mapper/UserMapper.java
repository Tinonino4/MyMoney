package com.mymoney.infrastructure.web.mapper;

import com.mymoney.infrastructure.web.dto.AccountResponse;
import com.mymoney.infrastructure.web.dto.UserResponse;
import com.mymoney.domain.model.Account;
import com.mymoney.domain.model.User;
import org.springframework.stereotype.Component;

/**
 * Mapper manual (Entity ↔ DTO).
 * Evitamos MapStruct para mantener transparencia total del flujo.
 * Patrón: "Humble Object" — solo transformaciones, cero lógica.
 */
@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getBaseCurrency(),
                user.getTimezone(),
                user.getCreatedAt()
        );
    }
}
