package com.example.bank.model;

import javax.persistence.*;
import java.math.BigDecimal;

/**
 * Entidade JPA que representa uma conta bancária.
 *
 * Campos principais:
 * - id: identificador gerado pela sequência
 * - owner: nome do titular
 * - balance: saldo atual (não nulo)
 * - version: campo usado pelo JPA para controle de versão (otimistic lock)
 */
@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @SequenceGenerator(name = "accounts_seq", sequenceName = "accounts_seq", allocationSize = 1)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "accounts_seq")
    private Long id;

    /** Nome do proprietário da conta. */
    private String owner;

    /** Saldo da conta; não pode ser nulo. */
    @Column(nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;

    /**
     * Campo de versão usado pelo JPA para controle de concorrência otimista.
     * O JPA incrementa esse campo automaticamente a cada atualização.
     */
    @Version
    private Long version;

    public Account() {}

    /**
     * Construtor de conveniência para criar uma conta com dono e saldo inicial.
     *
     * @param owner nome do titular
     * @param balance saldo inicial (se nulo, deve ser tratado pelo chamador)
     */
    public Account(String owner, BigDecimal balance) {
        this.owner = owner;
        this.balance = balance;
    }

    /**
     * Retorna o id da conta.
     *
     * @return identificador único (gerado pelo banco)
     */
    public Long getId() { return id; }

    /**
     * Retorna o nome do proprietário.
     *
     * @return nome do titular da conta
     */
    public String getOwner() { return owner; }

    /**
     * Define o nome do proprietário.
     *
     * @param owner novo nome do titular
     */
    public void setOwner(String owner) { this.owner = owner; }

    /**
     * Retorna o saldo atual da conta.
     *
     * @return saldo como BigDecimal
     */
    public java.math.BigDecimal getBalance() { return balance; }

    /**
     * Atualiza o saldo da conta.
     *
     * @param balance novo saldo (não nulo)
     */
    public void setBalance(java.math.BigDecimal balance) { this.balance = balance; }

    /**
     * Retorna o número da versão para controle otimista.
     *
     * @return versão da entidade
     */
    public Long getVersion() { return version; }
}