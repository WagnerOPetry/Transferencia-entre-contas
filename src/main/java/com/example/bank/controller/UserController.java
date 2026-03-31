package com.example.bank.controller;

import com.example.bank.model.Account;
import com.example.bank.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

/**
 * Controller para operações de usuário (visualização de contas, créditos, débitos e transferências).
 *
 * Os métodos manipulam requisições de formulário e atualizam o modelo com mensagens de sucesso/erro.
 */
@Controller
@RequestMapping("/user")
public class UserController {
    @Autowired
    private AccountService service;

    /**
     * Exibe todas as contas do usuário no template 'user/accounts'.
     *
     * @param model modelo MVC onde o atributo "accounts" será colocado
     * @return nome do template para renderizar
     */
    @GetMapping("/accounts")
    public String accounts(Model model) {
        model.addAttribute("accounts", service.getAll());
        return "user/accounts";
    }

    /**
     * Aplica um crédito usando a estratégia otimista (sem locks explícitos).
     * Em caso de erro, adiciona uma mensagem de erro ao modelo.
     *
     * @param accountId id da conta a creditar
     * @param amount valor a creditar
     * @param model modelo MVC para mensagens/resultados
     * @return template 'user/accounts' com a lista atualizada
     */
    @PostMapping("/credit")
    public String credit(@RequestParam Long accountId, @RequestParam java.math.BigDecimal amount, Model model) {
        try {
            service.creditOptimistic(accountId, amount);
            model.addAttribute("success", "Credit applied");
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        model.addAttribute("accounts", service.getAll());
        return "user/accounts";
    }

    /**
     * Aplica um débito usando a estratégia otimista (lança exceção se saldo insuficiente).
     *
     * @param accountId id da conta a debitar
     * @param amount valor a debitar
     * @param model modelo MVC para mensagens/resultados
     * @return template 'user/accounts' com a lista atualizada
     */
    @PostMapping("/debit")
    public String debit(@RequestParam Long accountId, @RequestParam java.math.BigDecimal amount, Model model) {
        try {
            service.debitOptimistic(accountId, amount);
            model.addAttribute("success", "Debit applied");
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        model.addAttribute("accounts", service.getAll());
        return "user/accounts";
    }

    /**
     * Realiza transferência entre contas usando lock pessimista para demonstrar bloqueio no banco.
     * Em caso de erro (conta inexistente, saldo insuficiente, ou lock problem), adiciona mensagem de erro.
     *
     * @param fromId id da conta de origem
     * @param toId id da conta de destino
     * @param amount valor a transferir
     * @param model modelo MVC para mensagens/resultados
     * @return template 'user/accounts' com a lista atualizada
     */
    @PostMapping("/transfer")
    public String transfer(@RequestParam Long fromId, @RequestParam Long toId, @RequestParam java.math.BigDecimal amount, Model model) {
        try {
            // use pessimistic transfer to show lock usage
            service.transferPessimistic(fromId, toId, amount);
            model.addAttribute("success", "Transfer completed");
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }
        model.addAttribute("accounts", service.getAll());
        return "user/accounts";
    }
}