# SOLID no meu projeto

## S: Responsabilidade Única
- `UsuarioService.java:10`: só regras de negócio: CPF (linha 21), senha (24), login proibido (79), login único (82).
- `UsuarioDao.java:11`: só acesso ao banco, sem regra de negócio.
- `TelaCadastroUsuario.java:19`: só confere o que é do formulário (campos em branco, linha 263) e chama `controller.save` (linha 277).

Cada classe tem um único motivo para mudar: a regra muda no Service, o banco no DAO, o layout na tela.

## O: Aberto/Fechado
- `GenericDao.java:9`: `GenericDao<Entity extends PersistenceEntity>`, escrito uma vez com o CRUD.
- `UsuarioDao.java:11`: `extends GenericDao<Usuario>`. Uma entidade nova ganha o CRUD só estendendo.
- Evidência: o `GenericDao.java` aparece em um único commit (`8b64634`, Atividade 19). A Atividade 20 acrescentou Service, Controller e `existsByLogin` sem editá-lo.

## L: Substituição de Liskov
- `UsuarioDao.java:11`: `UsuarioDao extends GenericDao<Usuario>`; onde se espera um `GenericDao`, o `UsuarioDao` entra no lugar ("todo UsuarioDao é um GenericDao").
- `Usuario.java:20`: `Usuario extends PersistenceEntity implements Autenticavel`. Herda de `PersistenceEntity` (`PersistenceEntity.java:9`) porque "é uma entidade persistível", e não de uma `Pessoa` só por ter atributos parecidos.

## I: Segregação de Interfaces
- `GenericIDao.java:6`: contrato geral (save, update, delete, findById, findAll).
- `UsuarioIDao.java:7`: contrato específico. `findByLogin` (linha 9), `findByNome` (11) e `existsByLogin` (12) ficam aqui porque só `Usuario` tem login e nome.

## D: Inversão de Dependência
- `UsuarioService.java:12`: `private final UsuarioIDao dao;`, depende da interface e não de `UsuarioDao`.
- `UsuarioService.java:15`: o construtor recebe o DAO; o Service não escolhe a implementação.
- `UsuarioController.java:11`: o construtor recebe `UsuarioIService`, não a classe concreta.

---

# Violações encontradas

## 1. L: Substituição de Liskov (corrigida na Task 03)
- Antes: `GenericDao.java:73-76` devolve `null` quando o id não existe, e o override `UsuarioDao.findById` lançava `UsuarioNaoEncontradoException` no mesmo caso.
- Por quê: quem usa um `GenericDao<Usuario>` espera `null` e recebia uma exceção que a mãe nunca prometeu. A filha mudou o contrato da mãe, então não podia substituí-la "sem surpresas".
- Correção: o override saiu do `UsuarioDao`, que agora herda o contrato da mãe (devolve `null`). A regra "não achou é erro" passou para o `UsuarioService.buscarOuFalhar` (`UsuarioService.java:86`, usado nas linhas 35 e 47). Testes novos no `UsuarioServiceTest` cobrem o caso. O `UsuarioDaoTest`, que testava o `exigirEncontrado` removido, foi retirado.

## 2. S: Responsabilidade Única (corrigida na Task 03)
- Antes: o `main` (`Prg03arthursousamatosbarreto.java`, linhas 19-47) lia o `db.properties` e rodava o Flyway, montava as camadas, registrava o shutdown hook e abria a tela. Quatro motivos para mudar: a forma de migrar o banco, a montagem, o encerramento e a tela inicial.
- Correção: a migração foi para `MigracaoBanco.java:8` (método `executar`, linha 10); o `main` só chama `MigracaoBanco.executar()` (linha 20).

## 3. D: Inversão de Dependência (registrada, não corrigida)
- `GenericDao.java:19`: `return JPAUtil.getEntityManager();`
- Por quê: a classe genérica de persistência depende de uma classe concreta e estática. O `abrirEntityManager()` isola o problema em um ponto (e permite o dublê nos testes), mas a dependência continua concreta.
- Por que não foi corrigida agora: o `JPAUtil` deixa de existir na migração para Spring Data, então consertar aqui seria retrabalho.

---

# Correções feitas (Task 03)

| Violação | Princípio | O que mudou | Teste |
|---|---|---|---|
| `findById` do `UsuarioDao` mudava o contrato do `GenericDao` | L | override removido; a regra "não achou é erro" foi para `UsuarioService.buscarOuFalhar` | 3 testes novos no `UsuarioServiceTest` (id existente, id inexistente, update de usuário inexistente) |
| `main` com várias responsabilidades | S | migrations extraídas para `MigracaoBanco`; o `main` só chama `executar()` | app sobe e migra como antes; suíte continua verde |

A suíte completa continua verde (62 testes).