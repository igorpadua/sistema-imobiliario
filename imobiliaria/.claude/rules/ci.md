# CI (GitHub Actions)

- **Onde fica:** a `.github/` está na raiz do repositório (`sistema-imobiliario/`), porque o GitHub só a lê ali; a raiz do build Gradle é `imobiliaria/`. O workflow roda o Gradle com `defaults.run.working-directory: imobiliaria`, que vale só para steps `run:`. Nos steps `uses:` (ex.: `path` do `upload-artifact`), os caminhos partem da raiz do repositório e começam com `imobiliaria/`.
- **Gatilhos:** `pull_request` e `push` só na `main`. Push sem filtro rodaria o build duas vezes em branch com PR aberto.
- **Permissões:** `contents: read` no topo; cada workflow amplia só o que precisar.
- **Actions fixadas por SHA completo,** com a versão em comentário: `uses: actions/checkout@<sha de 40 caracteres> # v7.0.1`.
  - Motivo: tag de action é mutável e pode ser reapontada pelo mantenedor ou por quem invadir o repositório dela (caso `tj-actions/changed-files`, março de 2025). O SHA fixa o código revisado.
  - Em tag anotada, o SHA é o do commit (linha `^{}` do `git ls-remote --tags`), não o do objeto da tag.
- **Dependabot só para `github-actions`,** semanal, com commits `ci(deps):`. Sem ele, o SHA congelaria as versões. O Gradle fica de fora até haver decisão própria.
- **Relatórios para download:**
  - testes: só quando o build falha (`if: failure()`);
  - JaCoCo: só quando o build passa (sem `if:`), com `if-no-files-found: error`. Com teste falho o `jacocoTestReport` não roda, porque depende do `test`, e a cobertura parcial tem pouco valor (verificado no #53).
- **Cache do `setup-gradle`:** só é gravado em execuções da `main`; os PRs apenas leem.
