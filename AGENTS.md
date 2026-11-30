# Repository instructions

- **Development:** Run `./dev.sh --help` for local startup and configuration. When managing Astro independently, use `npm --prefix frontend run dev -- --background` and the Astro CLI's `status`, `logs`, and `stop` commands.
- **Domain:** Read `GLOSSARY.md` and relevant `docs/adr/` entries before exploring the code, when those files exist. Use established terms in tickets, proposals, and test names. Flag conflicts with existing ADRs.
- **HTTP contract:** Consult [docs/api.yaml](docs/api.yaml) when changing watch, dashboard, or backend HTTP behavior.
- **Issues and specs:** Use `gh` against `jesrnSU/DG-Scorer`. Publish specs as issues. Use native sub-issues and dependencies when tracking parent work and blockers. Triage issues using `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, and `wontfix`. Pull requests are outside issue triage.
