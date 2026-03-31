package com.example.bank.repository;

import com.example.bank.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.persistence.LockModeType;
import java.util.Optional;

/**
 * Repositório Spring Data JPA para a entidade Account.
 *
 * Fornece operações CRUD padrão e um método customizado que aplica lock pessimista
 * para evitar race conditions em operações concorrentes.
 */
public interface AccountRepository extends JpaRepository<Account, Long> {
    /**
     * Busca uma conta aplicando um lock pessimista de escrita (PESSIMISTIC_WRITE).
     * Deve ser usado em cenários onde se precisa garantir exclusividade de escrita
     * no nível do banco para evitar lost updates.
     *
     * @param id id da conta
     * @return Optional contendo a conta se encontrada
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.id = :id")
    Optional<Account> findByIdForUpdate(@Param("id") Long id);
}