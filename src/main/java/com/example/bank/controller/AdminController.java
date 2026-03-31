package com.example.bank.controller;

import com.example.bank.model.Account;
import com.example.bank.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Controller para operações administrativas relacionadas a contas.
 *
 * Fornece endpoints web para listar contas e criar novas contas através
 * de formulários HTML (páginas em templates/admin).
 */
@Controller
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private AccountService service;

    /**
     * Mostra a lista de todas as contas no template 'admin/list'.
     *
     * @param model modelo MVC onde o atributo "accounts" será colocado
     * @return nome do template para renderizar
     */
    @GetMapping("/accounts")
    public String list(Model model) {
        List<Account> accounts = service.getAll();
        model.addAttribute("accounts", accounts);
        return "admin/list";
    }

    /**
     * Exibe o formulário para criação de uma nova conta.
     *
     * @param model modelo MVC onde será adicionado um objeto Account vazio
     * @return nome do template do formulário
     */
    @GetMapping("/accounts/new")
    public String createForm(Model model) {
        model.addAttribute("account", new Account());
        return "admin/create";
    }

    /**
     * Recebe os dados do formulário e cria uma nova conta.
     *
     * @param account objeto Account preenchido pelo formulário
     * @return redirecionamento para a lista de contas
     */
    @PostMapping("/accounts")
    public String create(@ModelAttribute Account account) {
        if (account.getBalance() == null) account.setBalance(new BigDecimal("0"));
        service.createAccount(account.getOwner(), account.getBalance());
        return "redirect:/admin/accounts";
    }
}