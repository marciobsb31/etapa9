# Evidências de Testes e Bugtracking
**Projeto:** Sistema MediCare (Gestão de Clínicas Médicas)
**Fase:** Etapa 9 - Integração e Refinamento
**Papel:** Qualidade de Software (QA) e Engenharia de Testes

---

## 1. Metodologia de Testes Aplicada
O ciclo de testes da Etapa 9 foi conduzido com base nos princípios de **Testes Manuais de Funcionalidade**, **Testes de Integração de Banco de Dados (Caixa Preta)** e **Avaliação Heurística de Interface**.

A estratégia concentrou-se nos fluxos críticos do sistema:
1. **Recepção:** Módulo de Agendamentos (com grande volume de dados) e Módulo Financeiro (pagamentos fracionados).
2. **Atendimento Médico:** Persistência 1:1 de Prontuários e geração de documentos (Atestado, Receita e Laudo) via renderização no lado do servidor (Thymeleaf).

---

## 2. Relatório de Bugtracking

Abaixo estão registrados os principais incidentes (*bugs*) encontrados durante a homologação, mapeados em sua causa raiz e com a evidência técnica da solução aplicada.

### 🐛 Bug 001: Constraint Violation ao Salvar Pagamentos Múltiplos
- **Status:** Resolvido
- **Módulo:** Recepção > Financeiro
- **Descrição do Erro:** Ao tentar registrar múltiplos pagamentos para uma única consulta (ex: 50% Pix e 50% Cartão de Crédito), o sistema lançava uma exceção `ConstraintViolationException` e a página retornava erro 500 (Whitelabel Error).
- **Passos para Reproduzir:**
  1. Acessar `/recepcao/pagamentos`.
  2. Adicionar uma segunda forma de pagamento ao mesmo atendimento.
  3. Clicar em Salvar.
- **Causa Raiz:** O ORM (Hibernate) e o Banco de Dados (MySQL) mapeavam a entidade `Pagamento` para `Consulta` com anotação `@OneToOne`. Isso gerou um Índice Único (`UNIQUE INDEX`) na coluna `consulta_id`.
- **Solução (Evidência Técnica):** 
  - Alterada a anotação na classe `Pagamento.java` para `@ManyToOne`.
  - Executado DDL no MySQL: `ALTER TABLE pagamentos DROP INDEX consulta_id;` para remoção do bloqueio de integridade referencial exclusivo.
  - Ajuste na FK (Foreign Key) para suportar múltiplos registros vinculados ao mesmo ID de consulta.

### 🐛 Bug 002: Erro de Template (TemplateInputException) no Histórico Clínico
- **Status:** Resolvido
- **Módulo:** Médico > Histórico Clínico
- **Descrição do Erro:** Erro 500 fatal ao acessar a tela `/medico/historico`. O stacktrace indicava falha no parse do Thymeleaf (`org.thymeleaf.exceptions.TemplateInputException`).
- **Passos para Reproduzir:**
  1. Realizar Login como Médico.
  2. Acessar "Histórico Clínico" na barra lateral.
- **Causa Raiz:** O HTML `historico-clinico.html` tentava ler o atributo `${p.dataRetorno}`, porém a classe Java `Prontuario.java` nomeava este atributo como `dataRetornoSugerido`.
- **Solução (Evidência Técnica):** 
  - Correção na chamada do front-end para corresponder à modelagem correta do Backend: `<td th:text="${p.dataRetornoSugerido}">`.

### 🐛 Bug 003: Falha de Integração ao Salvar Novo Prontuário 
- **Status:** Resolvido
- **Módulo:** Médico > Atendimento
- **Descrição do Erro:** Exceção de constraint no SQL ao finalizar um atendimento já existente. O sistema tentava criar um Prontuário duplicado ao invés de atualizar o existente.
- **Causa Raiz:** A lógica no `MedicoService.java` sempre instanciava um `new Prontuario()` no método `salvarProntuarioEFinalizar`, ignorando se a consulta atual já possuía um prontuário em andamento no banco.
- **Solução (Evidência Técnica):** 
  - Refatoração aplicando a lógica de *Upsert* (Update or Insert) usando `Optional`:
    `Prontuario prontuario = prontuarioRepository.findByConsulta(consulta).orElse(new Prontuario());`

### 🐛 Bug 004: Usabilidade Prejudicada (Lentidão de Busca de Pacientes na Agenda)
- **Status:** Resolvido
- **Módulo:** Recepção > Novo Agendamento
- **Descrição do Erro:** Relato do usuário: *"Não carrega todos os pacientes"*. Na verdade, a lista nativa HTML (`<select>`) carregava, mas era ilegível/inviável pesquisar entre 10+ pacientes, gerando percepção de falha no sistema.
- **Causa Raiz:** Utilização de tag nativa HTML para renderização de chaves estrangeiras (`pacienteId`) de alto volume sem sistema assíncrono ou busca interna.
- **Solução (Evidência Técnica):** 
  - Injeção da biblioteca JavaScript **Select2** (com Bootstrap 5 Theme) na tela `novo-agendamento.html`.
  - Configuração via jQuery `$('#paciente').select2({...})` transformando a tag estática em um componente de busca responsivo por Nome ou CPF.

---

## 3. Conclusão dos Testes

Após a execução da bateria final de correções (Etapa 9), o sistema alcançou estabilidade nas funções fundamentais de CRUD e processamento de regras de negócios cruzadas (Prontuários ↔ Laudos ↔ Pagamentos). O mapeamento ORM reflete fielmente o DER, e o Front-End lida com exceções sem degradar a experiência (substituindo Whitelabel Error Pages por alertas amigáveis do SweetAlert2). O sistema é considerado **Aprovado** para implantação.
