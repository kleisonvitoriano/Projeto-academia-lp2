# Projeto Academia – LP2 (IMD0040)

**Integrantes**

| Nome | Matrícula |
|---|---|
| Kleison Vitoriano da Silva | 20250066607 |
| Enzo Eduardo Farias Martins | 20250034720 |
| João Vitor da Silva Cunha | 20250023074 |
| Renato Augusto Silva | 20250061567 |

**Repositório:** https://github.com/kleisonvitoriano/Projeto-academia-lp2

---

## Como rodar

- **Requisito:** Java JDK **17** ou superior (sem dependências externas).
- Os dados são carregados automaticamente da pasta `data/` ao iniciar e salvos a cada alteração. Na primeira execução, o sistema cria automaticamente uma base inicial de demonstração.

### Compilar e executar (Windows / PowerShell)

```powershell
mkdir -Force target\classes | Out-Null
$files = (Get-ChildItem -Path src\main\java -Recurse -Filter *.java).FullName
javac -encoding UTF-8 -d target\classes $files
java "-Dfile.encoding=UTF-8" -cp target\classes academia.Main
```

### Compilar e executar (Linux / macOS)

```bash
mkdir -p target/classes
javac -encoding UTF-8 -d target/classes $(find src/main/java -name "*.java")
java -cp target/classes academia.Main
```

### Executar a bateria de testes automatizados

```powershell
mkdir -Force target\test-classes | Out-Null
javac -encoding UTF-8 -cp target\classes -d target\test-classes src\test\java\academia\SistemaAcademiaTest.java
java -cp "target\classes;target\test-classes" academia.SistemaAcademiaTest
```

### Contas de acesso iniciais

| Perfil | Login | Senha | Permissões principais |
|---|---|---|---|
| `ADMIN` | `admin` | `admin123` | Acesso total (usuários, planos, modalidades, instrutores, alunos, matrículas, aulas, treinos, relatórios) |
| `RECEPCIONISTA` | `recepcao` | `recep123` | Alunos, matrículas, pagamentos, check-in, reservas de aulas e relatórios |
| `INSTRUTOR` | `instrutor` | `inst123` | Aulas, avaliações físicas, fichas de treino, manutenção de equipamentos e relatórios |

---

## Modelagem Orientada a Objetos

- **20 classes de domínio encapsuladas** (`academia.model`): `Pessoa`, `Aluno`, `Instrutor`, `Plano`, `PlanoMensal`, `PlanoAnual`, `PlanoDiario`, `Matricula`, `Pagamento`, `CheckIn`, `Modalidade`, `Aula`, `AulaColetiva`, `AulaPersonal`, `Reserva`, `AvaliacaoFisica`, `FichaTreino`, `Exercicio`, `Equipamento` e `Usuario`.
- **Heranças com membros e comportamentos específicos nas subclasses:**
  - `Pessoa` → `Aluno`, `Instrutor`
  - `Plano` → `PlanoMensal`, `PlanoAnual`, `PlanoDiario`
  - `Aula` → `AulaColetiva`, `AulaPersonal`
- **Polimorfismo aplicado a regras de negócio (2 cenários):**
  1. `Plano`: cálculo de mensalidade (`PlanoAnual` aplica 15% de desconto), permissão de aula personal (`PlanoDiario` bloqueia), multa de cancelamento (`PlanoAnual` cobra proporcional aos meses restantes de fidelidade), acesso por data (`PlanoDiario` libera apenas na `dataValidade`) e cálculo da data de vencimento (`PlanoMensal` usa `diaVencimento`).
  2. `Aula`: reserva e cancelamento com regras específicas (`AulaColetiva` gerencia capacidade, fila de espera FIFO com promoção automática e lock otimista; `AulaPersonal` restringe a 1 aluno e exige plano que permita personal).
- **Estado dinâmico com transições validadas:** `Matricula` (`SituacaoMatricula`: `ATIVA`, `TRANCADA`, `VENCIDA`, `CANCELADA`, sendo `CANCELADA` estado final) e `Reserva` (`StatusReserva`: `LISTA_ESPERA`, `CONFIRMADA`, `CANCELADA`, `FALTA`).
- **Exceções personalizadas:** hierarquia própria a partir de `AcademiaException` com 20 exceções de negócio e validação.
- **Autenticação e autorização:** senhas armazenadas com hash SHA-256 (`HashUtil`), sessão ativa (`Sessao`) e controle granular via `Perfil` + `Permissao`.
- **Persistência em arquivos:** leitura e escrita automática em arquivos estruturados UTF-8 na pasta `data/` (`AcademiaRepository` e `ArquivoTextoUtil`) com gravação atômica via `.tmp`.

---

## Funcionalidades (20+)

**CRUDs básicos (cadastro, consulta, alteração e remoção):**
1. Cadastrar, listar, buscar por ID, editar e remover **Alunos**
2. Cadastrar, listar, editar e remover **Instrutores**
3. Cadastrar (Mensal, Anual, Diário), listar e remover **Planos**
4. Cadastrar, listar, editar e remover **Modalidades**
5. Cadastrar, listar, editar e remover **Equipamentos**
6. Cadastrar e listar **Usuários** (exclusivo `ADMIN`) + troca de usuário (Login/Logout)

**Operações com regras de negócio e interação entre múltiplas classes:**
7. Criar **Matrícula** vinculando `Aluno` e `Plano`
8. **Trancar** matrícula (com validação de estado e limite de 1x a cada 12 meses)
9. **Reativar** matrícula (`TRANCADA` ou `VENCIDA` → `ATIVA`)
10. **Cancelar** matrícula com cálculo polimórfico da multa pelo `Plano`
11. **Gerar mensalidade** com cálculo de valor e vencimento pelo `Plano`
12. **Registrar pagamento** com juros por atraso e reativação automática de matrícula `VENCIDA`
13. **Registrar check-in** validando inadimplência (> 30 dias), validade do plano diário e unicidade diária
14. **Criar aulas** coletivas e personal validando agenda do `Instrutor`
15. **Reservar aula** (vaga confirmada, lista de espera, restrição de plano personal e lock otimista)
16. **Cancelar reserva** (promoção automática da lista de espera e aplicação de falta se < 2h)
17. **Registrar avaliação física** (cálculo de IMC e vigência de 90 dias)
18. **Elaborar ficha de treino** (exige avaliação vigente, desativa ficha anterior e valida equipamentos)
19. **Enviar e liberar equipamentos de manutenção**
20. **Relatórios gerenciais:** inadimplentes/juros, frequência de check-ins por período e ocupação das aulas/lista de espera

---

## Regras de negócio implementadas

1. Aluno menor de idade exige responsável cadastrado (no cadastro e ao editar dados).
2. 3 faltas consecutivas bloqueiam novas reservas do aluno por 7 dias; check-in zera faltas consecutivas.
3. Instrutor não pode ter duas aulas no mesmo horário (`ConflitoHorarioException`).
4. Plano anual oferece 15% de desconto na mensalidade e cobra multa proporcional aos meses restantes se cancelado antes da fidelidade.
5. Plano diário não permite aula personal e libera acesso apenas na sua data de validade.
6. Plano mensal define o dia fixo de vencimento das mensalidades (`diaVencimento`).
7. Aluno não pode ter duas matrículas `ATIVA`s simultaneamente.
8. Máximo de 1 trancamento de matrícula a cada 12 meses (`TrancamentoNaoPermitidoException`).
9. Transições inválidas de estado de matrícula são bloqueadas (`CANCELADA` é estado final).
10. Apenas matrícula `ATIVA` permite check-in e reserva de aulas.
11. Mensalidade em atraso gera juros de 0,2% ao dia e impede pagamento duplicado ou duas mensalidades no mesmo mês.
12. Atraso superior a 30 dias passa matrícula `ATIVA` para `VENCIDA`; quitar pendências críticas reativa automaticamente para `ATIVA`.
13. Apenas 1 check-in por dia por matrícula.
14. Aula coletiva lotada inclui o aluno na lista de espera (`LISTA_ESPERA`); cancelar vaga confirmada promove automaticamente o primeiro da fila.
15. Cancelar reserva confirmada com menos de 2 horas de antecedência registra `FALTA` e incrementa faltas do aluno.
16. Aluno não pode reservar a mesma aula duas vezes.
17. Aula personal aceita no máximo 1 aluno.
18. Controle de versão (lock otimista) na reserva de aula coletiva contra corrida pela última vaga.
19. Ficha de treino exige avaliação física vigente (validade de 90 dias) e desativa automaticamente a ficha ativa anterior do aluno.
20. Equipamento em manutenção não pode ser prescrito em exercícios de novas fichas de treino.

---

## Regras de negócio não implementadas

Regras levantadas durante a análise do domínio que ficaram fora do escopo desta entrega:

1. **Bloqueio de sobreposição por intervalo de duração na agenda do instrutor:** hoje a verificação impede duas aulas exatamente no mesmo `LocalDateTime`, mas ainda não verifica intervalos parciais (ex.: personal de 60 minutos às 18:00 colidindo com aula coletiva às 18:30).
2. **Estorno parcial ou crédito proporcional em cancelamento no meio do ciclo:** quando o aluno cancela uma matrícula com a mensalidade do mês já paga, o sistema não gera crédito pró-rata pelos dias não utilizados.
3. **Prorrogação automática da fidelidade durante o trancamento:** trancar um `PlanoAnual` pausa o acesso, mas não estende automaticamente o prazo final de fidelidade pelos meses trancados.
4. **Limite máximo de faltas justificadas mediante atestado médico:** não existe fluxo de abono de falta ou desbloqueio antecipado com registro de justificativa pelo administrador.
5. **Notificação automática (e-mail/WhatsApp) ao aluno promovido da lista de espera:** a promoção da `LISTA_ESPERA` para `CONFIRMADA` ocorre no sistema, mas sem envio de aviso externo ou prazo de confirmação de aceite.
6. **Integração com catraca física e gateway de pagamento (PIX/Cartão):** check-in e baixa de mensalidades são registrados manualmente pelo operador, sem comunicação com hardware ou adquirente.
7. **Controle de capacidade máxima simultânea da academia (lotação da sala de musculação):** o check-in valida situação da matrícula e unicidade diária, mas não impõe teto global de pessoas presentes simultaneamente.

---

## Situações de risco

1. **Corrida pela última vaga em aula coletiva**
   - **Situação:** Dois recepcionistas consultam simultaneamente a última vaga livre de uma aula de Spinning e tentam reservar para alunos diferentes.
   - **Problema:** Sem controle de concorrência, ambos leem `vagasDisponiveis() == 1` antes de gravar a reserva; a segunda operação confirmaria uma vaga inexistente, estourando a capacidade da sala.
   - **Impacto:** Superlotação da aula (mais alunos que bicicletas disponíveis), desconforto e perda de confiança na reserva.
   - **Mitigação:** Controle de versão por lock otimista no atributo `versao` da aula coletiva (`AulaColetiva.reservar(aluno, matricula, versaoLida)`), recusando a operação com versão desatualizada via `VagaIndisponivelException`.
   - **Classes relacionadas:** `AulaColetiva`, `Reserva`, `AulaService`, `VagaIndisponivelException`.

2. **Cobrança ou baixa duplicada da mesma mensalidade**
   - **Situação:** Um aluno realiza o pagamento na recepção e, por distração ou duplo envio de comando, outro atendente gera novamente a mensalidade do mesmo mês ou tenta dar baixa duas vezes no mesmo título.
   - **Problema:** Sem verificação de unicidade por mês de referência e de estado já quitado, o sistema registraria dois débitos ou duas entradas financeiras para a mesma competência.
   - **Impacto:** Cobrança indevida ao aluno, caixa financeiro inconsistente e retrabalho de estorno.
   - **Mitigação:** `Matricula.gerarMensalidade()` verifica se já existe pagamento para o `YearMonth` e `Pagamento.registrarPagamento()` bloqueia nova quitação quando `estaPago()` já é verdadeiro, lançando `PagamentoDuplicadoException`.
   - **Classes relacionadas:** `Matricula`, `Pagamento`, `PagamentoDuplicadoException`.

3. **Liberação de acesso (check-in) com estado de matrícula desatualizado**
   - **Situação:** Um aluno com mensalidade atrasada há mais de 30 dias chega na academia e tenta fazer check-in antes que o gerente tenha rodado o relatório diário de inadimplentes.
   - **Problema:** A matrícula ainda estaria marcada como `ATIVA` na memória/arquivo caso a transição para `VENCIDA` dependesse apenas de rotina manual externa.
   - **Impacto:** Alunos inadimplentes continuam usando a academia indefinidamente, aumentando a perda de receita.
   - **Mitigação:** `Matricula.registrarCheckIn()` executa `atualizarSituacaoPorInadimplencia(dia)` antes de avaliar `podeFazerCheckIn()`, transitando automaticamente para `VENCIDA` e negando a entrada com `AcessoNegadoException`.
   - **Classes relacionadas:** `Matricula`, `Pagamento`, `CheckIn`, `AcessoNegadoException`.

4. **Duplo agendamento de instrutor no mesmo horário**
   - **Situação:** A coordenação agenda uma aula coletiva de Funcional e, paralelamente, marca uma aula personal para o mesmo instrutor no mesmo dia e hora.
   - **Problema:** Se a agenda do instrutor não for validada no momento da criação de qualquer subtipo de aula, o mesmo profissional fica alocado em duas turmas simultâneas.
   - **Impacto:** Uma das aulas fica sem instrutor no horário marcado, causando cancelamento de última hora e insatisfação dos alunos.
   - **Mitigação:** O construtor da superclasse `Aula` invoca `instrutor.reservarHorario(dataHora)` para qualquer tipo de aula (coletiva ou personal), impedindo conflito com `ConflitoHorarioException`.
   - **Classes relacionadas:** `Aula`, `AulaColetiva`, `AulaPersonal`, `Instrutor`, `ConflitoHorarioException`.

5. **Corrupção de arquivos de dados por falha durante gravação**
   - **Situação:** O computador da recepção desliga inesperadamente ou o processo é interrompido no exato momento em que o sistema sobrescreve `matriculas.txt` ou `pagamentos.txt`.
   - **Problema:** Escrever diretamente sobre o arquivo principal pode deixá-lo truncado ou parcialmente gravado, quebrando o carregamento na próxima inicialização.
   - **Impacto:** Perda de histórico financeiro/cadastral e paralisação da academia no dia seguinte.
   - **Mitigação:** `ArquivoTextoUtil.escreverAtomico()` grava primeiro todo o conteúdo em um arquivo temporário (`.tmp`) e só então substitui o arquivo oficial com `Files.move(..., ATOMIC_MOVE / REPLACE_EXISTING)`.
   - **Classes relacionadas:** `ArquivoTextoUtil`, `AcademiaRepository`, `PersistenciaException`.

---

## Diagrama de Classes (UML)

O código-fonte Mermaid atualizado e sincronizado com todas as classes do projeto está em [`docs/uml.mmd`](docs/uml.mmd).
