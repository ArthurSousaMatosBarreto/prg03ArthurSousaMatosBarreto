Atividades de POO durante a faculdade
Atividade 01- Documento de Requisitos: Incompleto
    Criacao do documento dos casos de usos do projeto final
Atividade 02- Learn git branching: Completo
    aprendizado de git inicial no site learngitbranching
Atividade 03- LearnGIT e Pull Request
    aprendendo a criar uma nova branch e dando pull request

Atividade 13 - Polimorfismo:
## Sobrecarga de construtores (Usuario)
`Usuario()` é usado quando ainda não temos os dados completos do usuário (ex.: formulário em construção).
`Usuario(nome, cpf, login, senha)` é usado no cadastro final, quando já temos os campos obrigatórios para criar a conta.
Atividade 15 - Collections
List vs Map na busca por login
Com a List, buscar um login percorre a lista inteira item por item (pior caso: compara com todos) — com 10 usuários isso é rápido, mas com 10 mil, o tempo cresce proporcionalmente (O(n)).
Com o Map, a busca vai direto na posição calculada pela chave (login), sem percorrer nada — seja com 10 ou 10 mil usuários, o tempo praticamente não muda (O(1)).

# Atividade 23 – Spring Data JPA

## O que saiu
GenericDao, GenericIDao, UsuarioDao, JPAUtil, persistence.xml
e GenericDaoTest (testava só o GenericDao, que deixou de existir).

## Saída do git diff --stat
```
(cole aqui a saída de: git diff --stat main...HEAD)
```

Total de linhas removidas: 351

## Suíte de testes
A suíte passa sem alterar nenhum teste de regra de negócio.
Mudanças em teste, consequência direta da migração:
- FakeUsuarioDao.findById passou a devolver Optional<Usuario>, porque o
  JpaRepository declara findById com esse tipo e a UsuarioIDao precisa
  ser compatível com ele (conflito de tipo de retorno).
- GenericDaoTest foi removido junto com a classe que testava.
- UsuarioRepositoryTest é novo (Tasks 04 e 05).

## Decisões
- UsuarioIDao continua existindo: o Service depende dela (I e D do SOLID)
  e o Fake não precisa implementar as dezenas de métodos do JpaRepository.
- UsuarioRepository estende JpaRepository e UsuarioIDao.
- O JpaRepository não tem update: o método virou um default que chama save.
- O Spring Data devolve null em findByLogin quando não acha; o Service
  trata esse caso e continua lançando NegocioException no login.
- spring.flyway.enabled=false: as migrations continuam sendo executadas
  manualmente pelo MigracaoBanco.

## Task 04 – Consulta derivada
existsByLogin(String) e existsByLoginAndIdNot(String, Long) substituem o
@Query escrito à mão. O default existsByLogin(String, Long) mantém o
contrato da UsuarioIDao, então Service e Fake não mudaram.

## Task 05 – Consulta com @Query
buscarAtivosPorNome(termo): usuários ativos cujo nome contém o termo,
ordenados por nome. Em nome derivado seria
findByAtivoTrueAndNomeContainingIgnoreCaseOrderByNomeAsc, ilegível.

Os dois conjuntos de consultas são testados em UsuarioRepositoryTest
(@DataJpaTest com H2 em memória, sem tocar no MySQL).

## Prints
- print-antes-verde.png
- print-depois-verde.png
- print-tela-abrindo.png