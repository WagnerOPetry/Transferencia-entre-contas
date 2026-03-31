API de Transferencia-entre-contas

Desafios Técnicos:
- Implementar o processamento concorrente, garanƟndo que múltiplas transações sejam realizadas sem inconsistências no saldo.
 - Aplicar controle de transações com bloqueio pessimista ou otimista.

Tecnologias Utilizadas:
▪ Java 8.
▪ Spring Boot.
▪ JPA/Hibernate.
▪ Banco de dados H2
▪ Testes unitários com JUnit e Mockito. 


======================
Bank System (minimal)
======================
This project implements:
- Create account (Admin)
- Credit / Debit (User)
- Transfer (User) with pessimistic locking option
- Optimistic locking via @Version on Account

How to run:
mvn spring-boot:run

run Junit:
mvn -Dtest=AccountServiceTest test

Notes:
H2 in-memory DB used for simplicity. Tests exist under src/test.

