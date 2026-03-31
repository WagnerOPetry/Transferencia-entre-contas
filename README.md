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
# Transferencia-entre-contas
