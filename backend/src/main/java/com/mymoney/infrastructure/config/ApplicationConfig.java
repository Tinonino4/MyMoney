package com.mymoney.infrastructure.config;

import com.mymoney.domain.port.in.AuthUseCase;
import com.mymoney.domain.port.in.ImportTransactionsUseCase;
import com.mymoney.domain.port.in.ManageAccountUseCase;
import com.mymoney.domain.port.in.ManageCategoryUseCase;
import com.mymoney.domain.port.in.ManageInvestmentUseCase;
import com.mymoney.domain.port.in.ManageTransactionUseCase;
import com.mymoney.domain.port.out.AccountRepository;
import com.mymoney.domain.port.out.CategoryRepository;
import com.mymoney.domain.port.out.ExcelParser;
import com.mymoney.domain.port.out.InvestmentRepository;
import com.mymoney.domain.port.out.TransactionRepository;
import com.mymoney.domain.port.out.UserRepository;
import com.mymoney.domain.service.AuthDomainService;
import com.mymoney.domain.service.ManageAccountService;
import com.mymoney.domain.service.ManageCategoriesService;
import com.mymoney.domain.service.ManageImportService;
import com.mymoney.domain.service.ManageInvestmentService;
import com.mymoney.domain.service.ManageTransactionService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Central @Configuration que cablea los domain services (Java puro, sin @Service)
 * con sus adaptadores de infraestructura mediante @Bean.
 *
 * Regla: Esta es la ÚNICA clase que instancia los domain services.
 * Los domain services no tienen anotaciones de Spring.
 */
@Configuration
public class ApplicationConfig {

    @Bean
    public ManageAccountUseCase manageAccountUseCase(AccountRepository accountRepository) {
        return new ManageAccountService(accountRepository);
    }

    @Bean
    public ManageCategoryUseCase manageCategoryUseCase(CategoryRepository categoryRepository) {
        return new ManageCategoriesService(categoryRepository);
    }

    @Bean
    public ManageTransactionUseCase manageTransactionUseCase(
            TransactionRepository transactionRepository,
            AccountRepository accountRepository) {
        return new ManageTransactionService(transactionRepository, accountRepository);
    }

    @Bean
    public ManageInvestmentUseCase manageInvestmentUseCase(InvestmentRepository investmentRepository) {
        return new ManageInvestmentService(investmentRepository);
    }

    @Bean
    public ImportTransactionsUseCase importTransactionsUseCase(
            ExcelParser excelParser,
            TransactionRepository transactionRepository) {
        return new ManageImportService(excelParser, transactionRepository);
    }

    /**
     * AuthDomainService recibe PasswordEncoder como funciones puras (Function/BiFunction)
     * para que el dominio no dependa de la interfaz PasswordEncoder de Spring Security.
     */
    @Bean
    public AuthUseCase authUseCase(UserRepository userRepository,
                                   PasswordEncoder passwordEncoder) {
        return new AuthDomainService(
                userRepository,
                passwordEncoder::encode,
                passwordEncoder::matches
        );
    }
}
