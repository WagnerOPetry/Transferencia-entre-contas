package com.example.bank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Aplicação principal Spring Boot para o sistema bancário de exemplo.
 *
 * Esta classe inicializa o contexto Spring e dispara a aplicação web.
 */
@SpringBootApplication
public class BankApplication {

  /**
   * Ponto de entrada da aplicação.
   *
   * @param args argumentos de linha de comando (não utilizados)
   */
  public static void main(String[] args) {
    SpringApplication.run(BankApplication.class, args);
  }
}