package com.example.bank.service;

import com.example.bank.model.Account;
import com.example.bank.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.OptimisticLockException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Serviço que encapsula a lógica de negócio relacionada a contas.
 * Fornece criação de contas, leitura e operações de débito/crédito e transferência.
 * Inclui métodos que demonstram uso de locking otimista (versão JPA) e pessimista
 * (lock no repositório) para controle de concorrência.
 */
@Service
public class AccountService {

    @Autowired
    private AccountRepository repo;

    /**
     * Cria uma nova conta com proprietário e saldo inicial.
     * @param owner nome do titular da conta
     * @param initialBalance saldo inicial (se nulo será tratado como zero)
     * @return a entidade Account persistida
     */
    public Account createAccount(String owner, BigDecimal initialBalance) {
        Account a = new Account(owner, initialBalance == null ? BigDecimal.ZERO : initialBalance);
        return repo.save(a);
    }

    /**
     * Recupera uma conta pelo id.
     * @param id identificador da conta
     * @return Optional contendo a conta caso encontrada
     */
    public Optional<Account> get(Long id) {
        return repo.findById(id);
    }

    /**
     * Retorna todas as contas existentes.
     *
     * @return lista de contas
     */
    public List<Account> getAll() {
        return repo.findAll();
    }

    /**
     * Aplica um crédito numa conta usando o fluxo padrão JPA (otimista).
     * Caso haja concorrência extrema, o JPA pode lançar OptimisticLockException
     * se a versão da entidade tiver sido alterada por outra transação.
     *
     * @param accountId id da conta a creditar
     * @param amount valor a adicionar (deve ser positivo)
     * @return conta atualizada persistida
     * @throws IllegalArgumentException se a conta não for encontrada
     * @throws OptimisticLockException se houver conflito de versão
     */
    @Transactional
    public Account creditOptimistic(Long accountId, BigDecimal amount) {
        Account a = repo.findById(accountId).orElseThrow(() -> new IllegalArgumentException("Account not found"));
        a.setBalance(a.getBalance().add(amount));
        return repo.save(a);
    }

    /**
     * Aplica um débito numa conta usando o fluxo padrão JPA (otimista).
     * Verifica saldo antes de debitar e lança IllegalArgumentException em caso de fundos insuficientes.
     *
     * @param accountId id da conta a debitar
     * @param amount valor a subtrair (deve ser positivo)
     * @return conta atualizada persistida
     * @throws IllegalArgumentException se a conta não for encontrada ou fundos insuficientes
     */
    @Transactional
    public Account debitOptimistic(Long accountId, BigDecimal amount) {
        Account a = repo.findById(accountId).orElseThrow(() -> new IllegalArgumentException("Account not found"));
        if (a.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        a.setBalance(a.getBalance().subtract(amount));
        return repo.save(a);
    }

    /**
     * Transferência entre contas usando locking otimista implícito (versão JPA).
     * Pode lançar OptimisticLockException se duas transações concorrentes atualizarem
     * a mesma entidade ao mesmo tempo.
     *
     * Pré-condições: amount > 0, contas existem e a conta de origem possui saldo suficiente.
     *
     * @param fromId id da conta de origem
     * @param toId id da conta de destino
     * @param amount valor a transferir
     * @throws IllegalArgumentException para valores inválidos ou recursos não encontrados
     * @throws OptimisticLockException em caso de conflito de versão
     */
    @Transactional
    public void transferOptimistic(Long fromId, Long toId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Amount must be positive");
        Account from = repo.findById(fromId).orElseThrow(() -> new IllegalArgumentException("From account not found"));
        Account to = repo.findById(toId).orElseThrow(() -> new IllegalArgumentException("To account not found"));
        if (from.getBalance().compareTo(amount) < 0) throw new IllegalArgumentException("Insufficient funds");
        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        repo.save(from);
        repo.save(to);
    }

    /**
     * Transferência entre contas usando lock pessimista fornecido por
     * {@link com.example.bank.repository.AccountRepository#findByIdForUpdate(Long)}.
     * Este método obtém locks de escrita no nível do banco, evitando conflitos
     * de concorrência em ambientes com atualizações simultâneas.
     *
     * Pré-condições: amount > 0, contas existem e a conta de origem possui saldo suficiente.
     *
     * @param fromId id da conta de origem
     * @param toId id da conta de destino
     * @param amount valor a transferir
     * @throws IllegalArgumentException para valores inválidos ou recursos não encontrados
     */
    @Transactional
    public void transferPessimistic(Long fromId, Long toId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Amount must be positive");
        Account from = repo.findByIdForUpdate(fromId).orElseThrow(() -> new IllegalArgumentException("From account not found")); 
        Account to = repo.findByIdForUpdate(toId).orElseThrow(() -> new IllegalArgumentException("To account not found")); 
        if (from.getBalance().compareTo(amount) < 0) throw new IllegalArgumentException("Insufficient funds");
        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        repo.save(from);
        repo.save(to);
    }
}