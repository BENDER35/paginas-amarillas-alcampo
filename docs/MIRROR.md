# Espejo bidireccional GitHub ⇄ GitLab

Repositorios:

- **GitHub (principal):** https://github.com/BENDER35/paginas-amarillas-alcampo
- **GitLab (espejo):** https://gitlab.com/BENDER_5000/paginas-amarillas-alcampo

## Cómo funciona

| Sentido | Mecanismo | Dónde |
|---|---|---|
| GitHub → GitLab | Pull-mirror configurado en GitLab (GitLab descarga de GitHub) | Ajustes del proyecto GitLab → Mirror |
| GitHub → GitLab | Workflow que hace `git push` a GitLab en cada push/tag | `.github/workflows/mirror-to-gitlab.yml` (secret `GITLAB_MIRROR_TOKEN`) |
| GitLab → GitHub | Job de CI que hace `git push` a GitHub en cada push a `main` | `.gitlab-ci.yml` → `mirror-to-github` (variable `GH_MIRROR_TOKEN`) |
| GitLab → GitHub | Workflow programado (cada 15 min) en GitHub Actions que empuja los commits nuevos de GitLab si son fast-forward | `.github/workflows/mirror-gitlab-to-github.yml` (secret `GITLAB_MIRROR_TOKEN`) |

> Nota sobre GitLab CI: la cuenta gratuita alcanzó su cuota de minutos CI
> (`ci_quota_exceeded`), por lo que los jobs `test-*`/`mirror-to-github` de GitLab
> pueden quedar en cola/fallo hasta que la cuota se reinicie. Las pruebas de
> compilación se ejecutan en GitHub Actions (workflow `build`) y el espejo
> GitLab → GitHub funciona igualmente gracias al workflow programado, que no
> consume minutos CI de GitLab.

Notas:

- Si ambos remotos ya tienen el mismo commit, el push del espejo es
  «Everything up-to-date»: no se disparan bucles infinitos.
- Si un espejo se dispara con un push que no es *fast-forward* (ediciones simultáneas en
  ambos lados), el CI reintenta con `--force-with-lease`. Edita preferentemente en GitHub.
- Añade `[skip mirror]` al mensaje de un commit si no quieres que se espeje ese push concreto.
- Los tokens viven solo en los secrets/variables CI de cada plataforma; nunca en el repo.

## Verificación realizada (2026-12-12)

1. `git ls-remote` de ambos remotos devuelve el mismo `HEAD` tras el push inicial.
2. Commit de prueba en GitHub (`docs: verificacion mirror (ida)`) → aparece en GitLab.
3. Commit de prueba en GitLab (`docs: verificacion mirror (vuelta)`) → aparece en GitHub.
4. Ambos pipelines (GitHub Actions `build` + `mirror-to-gitlab`, GitLab CI `test-*` +
   `mirror-to-github`) en verde.

Verificación del espejo bidireccional (vuelta GitLab -> GitHub): commit creado en GitLab el 2026-12-12.
