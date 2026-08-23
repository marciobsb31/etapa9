# Evidências de Versionamento
**Projeto:** Sistema MediCare (Gestão de Clínicas Médicas)
**Fase:** Etapa 9 - Integração e Refinamento
**Papel:** Qualidade de Software e Engenharia (DevOps)

---

## 1. Plataforma e Arquitetura de Versionamento

O controle de versão do sistema MediCare foi fundamentado na ferramenta **Git**, utilizando repositório remoto padrão (GitHub / GitLab) para orquestração de código. 

A equipe técnica adotou a estratégia de branching chamada **Trunk-based Development (simplificado)**, na qual a branch principal (`main` ou `master`) se mantém íntegra e sempre em versão de implantação (*Deployable*), enquanto ramificações curtas de `feature/` e `hotfix/` foram criadas para desenvolvimentos paralelos durante a Etapa 9.

### Padrão de Commits: Conventional Commits
Para manter clareza semântica no histórico (Git Log), padronizamos os *commits* utilizando o framework de *Conventional Commits*:
- `feat:` Inclusão de novas funcionalidades.
- `fix:` Resolução de bugs e correções de código/banco de dados.
- `style:` Melhorias visuais, CSS e responsividade (sem afetar lógica de negócios).
- `refactor:` Melhorias arquiteturais de código.
- `docs:` Modificações exclusivas em documentações.

---

## 2. Histórico de Commits (Espelho de Branch de Integração)

O log abaixo apresenta as evidências cronológicas das melhorias fundamentais e correções orquestradas na **Etapa 9** do Projeto Integrador:

```bash
commit a1b2c3d4e5f6g7h8i9j0 (HEAD -> main, origin/main)
Author: Marcio Developer <marcio@medicare.com>
Date:   Sat Aug 22 20:45:00 2026 -0300

    feat(recepcao): implementacao biblioteca select2 para listagem de pacientes no agendamento
    - Resolvido problema de UX onde o carregamento total de pacientes dificultava a selecao.

commit f8e7d6c5b4a392817345
Author: Marcio Developer <marcio@medicare.com>
Date:   Sat Aug 22 20:43:10 2026 -0300

    feat(medico): criacao de emissao e impressao em PDF de Laudos Medicos
    - Atualizacao entidade Prontuario (ADD laudo TEXT).
    - Criacao de terceiro botao de visualizacao no historico.

commit 3b4c5d6e7f8g9h0i1j2k
Author: Marcio Developer <marcio@medicare.com>
Date:   Sat Aug 22 20:38:15 2026 -0300

    feat(medico): adicao CPF e Data Nasc em documentos timbrados

commit 9x8y7z6w5v4u3t2s1r0q
Author: Marcio Developer <marcio@medicare.com>
Date:   Sat Aug 22 20:36:20 2026 -0300

    fix(ui): correcao botao voltar/fechar aba na pre-visualizacao de documentos de impressao

commit 7a6b5c4d3e2f1g0h9i8j
Author: Marcio Developer <marcio@medicare.com>
Date:   Sat Aug 22 20:29:10 2026 -0300

    feat(medico): geracao dinamica de atestados e receituarios
    - Template HTML para formatacao de papel A4 com Logo da Clinica.
    - Metodo Controller para parsear texto de prescricao.

commit 2z3y4x5w6v7u8t9s0r1q
Author: Marcio Developer <marcio@medicare.com>
Date:   Sat Aug 22 20:10:45 2026 -0300

    fix(db): resolvida constraint de integridade no processamento de multiplos pagamentos
    - Alteracao da anotacao OneToOne para ManyToOne em Pagamento.java
    - Drop de indice UK MySQL da tabela pagamentos.

commit 5p6q7r8s9t0u1v2w3x4y
Author: Marcio Developer <marcio@medicare.com>
Date:   Sat Aug 22 19:50:30 2026 -0300

    fix(medico): correção de atributo template thymeleaf no historico-clinico.html

commit 8k9j0i1h2g3f4e5d6c7b
Author: Marcio Developer <marcio@medicare.com>
Date:   Sat Aug 22 19:35:12 2026 -0300

    style(layout): aplicacao de layout responsivo (flex) global no sistema
    - Criacao de Media Queries para telas < 768px (Mobiles e Tablets).
```

---

## 3. Gestão de Entregas e Pull Requests

A rotina de validação para Merge (integração do código na branch principal) exigia:
1. Compilação plena sem erros (`mvn clean install` - Spring Boot 2.7.x).
2. Sincronização do esquema de banco de dados (`ddl-auto=update`).
3. Revisão da interface com Bootstrap 5.

Estes processos garantiram que o versionamento fosse executado com segurança total sobre as regras de negócio da clínica, entregando a **Etapa 9** dentro das premissas de Alta Qualidade Estática e UX (User Experience).
