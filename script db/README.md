# Scripts do banco de dados

O projeto usa MySQL 8.0+ com o banco `FinancialSystem`.

## Criação inicial

Em um banco vazio, execute `schema-mysql.sql` com uma conta que possa criar o banco e as tabelas:

```sh
mysql -u root -p < schema-mysql.sql
```

O script cria as nove tabelas mapeadas pelas entidades JPA. Ele usa `IF NOT EXISTS` e não remove dados.

## Configuração da aplicação

Configure a conexão por variáveis de ambiente (`SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD`) ou por `application.properties`. O Hibernate continua com `ddl-auto=update` por padrão no perfil local, para compatibilidade com bancos já existentes. Para impedir alterações automáticas de schema, defina `SPRING_JPA_HIBERNATE_DDL_AUTO=validate` depois de aplicar o script.
