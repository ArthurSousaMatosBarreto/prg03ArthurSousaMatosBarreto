# Sistema Acadêmico — PRG03 (POO)

Aplicação desktop (Swing) de gestão acadêmica do IFBA Campus Irecê: usuários, cursos, departamentos, disciplinas e matrículas.
O diário das atividades da disciplina está em [DIARIO_DE_ATIVIDADES.md](DIARIO_DE_ATIVIDADES.md).

## Tecnologias
Java 17, Spring Boot 3.2, Spring Data JPA (Hibernate), MySQL, Flyway, Lombok, JUnit 5, Mockito e H2 (testes).

## Arquitetura em camadas
```
View (Swing) → Controller → Service (regras de negócio) → Repository (Spring Data JPA) → MySQL
```
- Cada camada tem uma interface (`UsuarioIController`, `UsuarioIService`, `UsuarioIDao`, `CursoIController`...) e uma implementação.
- As dependências são injetadas pelo construtor (Spring IoC, `@RequiredArgsConstructor`).
- A tela de cursos recebe um DTO (`CursoListagemDTO`), não a entidade, para montar a tabela.
- O banco é versionado com Flyway em `src/main/resources/db/migration` (V1 a V7).

## Modelo de classes e as 8 relações JPA
Diagrama: [docs/diagrama-classes.png](docs/diagrama-classes.png) (fonte Mermaid em `docs/diagrama-classes.mmd`).

| # | Relação | Tipo | Mapeamento |
|---|---|---|---|
| 1 | Usuario ↔ Endereco | 1:1 | `@OneToOne` em `Usuario` |
| 2 | Usuario (professor) ↔ Curso | 1:N | `@ManyToOne` em `Curso` |
| 3 | Usuario (aluno) ↔ Matricula | 1:N | `@ManyToOne` em `Matricula` |
| 4 | Curso ↔ Matricula | 1:N | `@ManyToOne` em `Matricula` |
| 5 | Departamento ↔ Curso | 1:N | `@ManyToOne` em `Curso` |
| 6 | Departamento ↔ Usuario | 1:N | `@ManyToOne` em `Usuario` |
| 7 | Curso ↔ Disciplina | 1:N | `@ManyToOne` em `Disciplina` |
| 8 | Usuario (professor) ↔ Disciplina | 1:N | `@ManyToOne` em `Disciplina` |

`Matricula` é a entidade associativa que resolve o N:N entre aluno e curso (guarda `dataMatricula` e `nota`).
Herança (Aluno e Professor estendem Usuario) e a interface `Autenticavel` aparecem no diagrama, mas não entram na contagem das 8 relações.

## Como rodar
1. Suba um MySQL local (exemplo com Docker):
   ```bash
   docker run -d --name mysql-poo -p 3306:3306 -e MYSQL_ROOT_PASSWORD=SUA_SENHA -e MYSQL_DATABASE=sistema_academico -v mysql-poo-dados:/var/lib/mysql mysql:8
   ```
2. Copie `src/main/resources/db.properties.exemplo` para `src/main/resources/db.properties` e preencha a senha (o arquivo não vai para o git).
3. Execute `Prg03Application` (NetBeans) ou `mvn spring-boot:run` dentro de `PRG03PROJECTAPACHE/prg03arthursousamatosbarreto`.
   As migrations do Flyway rodam na inicialização e o Hibernate valida o schema (`ddl-auto=validate`).
4. Fluxo da aplicação: Login → Listagem de usuários → botão **Cursos** (CRUD de cursos).

## Testes
```bash
mvn test
```
Os testes de repositório usam H2 em memória (não tocam no MySQL) e os de service usam Mockito.
