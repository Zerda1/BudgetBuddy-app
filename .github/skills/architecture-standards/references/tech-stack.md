# Prescribed technology stack

This file is the single place where technology decisions are recorded. To run
the course with a different stack, change this file and nothing else in the
skill.

Versions: use the newest stable release at project start and pin the exact
version in `package.json` (no `^` or `~`). Commit the lockfile.

## Language and runtime

| Area | Prescribed | Notes |
|---|---|---|
| Language | TypeScript, `strict: true` | No `any`; use `unknown` and narrow |
| Runtime | Node.js, current Active LTS | Declared in `.nvmrc` and `engines` |
| Package manager | npm with workspaces | One lockfile at the repository root |
| Module format | ES modules | `"type": "module"` |

## Frontend (`apps/web`)

| Area | Prescribed | Not allowed without approval |
|---|---|---|
| Framework | React with function components and hooks | Class components, other SPA frameworks |
| Build tool | Vite | Custom webpack setups |
| Routing | React Router | Hand-written routers |
| Server state | TanStack Query | Fetching in `useEffect` |
| Client state | React state and context | Redux, MobX and similar |
| Forms | React Hook Form with the Zod resolver | Uncontrolled ad-hoc validation |
| Styling | CSS Modules with the tokens from the `ui-design-system` skill | UI kits that ship their own theme, inline styles, hard-coded colors |
| Tests | Vitest and React Testing Library | Snapshot-only tests |

## Backend for Frontend (`apps/bff`)

| Area | Prescribed | Not allowed without approval |
|---|---|---|
| HTTP framework | Fastify | Express, NestJS |
| Validation | Zod schemas from `packages/contracts` | Manual `if` validation |
| Database access | Prisma ORM, used only in `adapters/` | Raw SQL string concatenation |
| Database | SQLite for the course MVP | A second database technology |
| External HTTP calls | Built-in `fetch` with timeout and error mapping | Extra HTTP client libraries |
| Logging | Fastify's built-in pino logger | `console.log` in committed code |
| Configuration | Environment variables parsed with Zod at startup | Reading `process.env` outside `config/` |
| Tests | Vitest; routes tested with `fastify.inject()` | Tests that need a running server |

## Shared (`packages/contracts`)

| Area | Prescribed |
|---|---|
| Schemas | Zod; export the schema and the inferred type together |
| Naming | `<Thing>RequestSchema`, `<Thing>ResponseSchema`, types without the suffix |

## Quality gates

These run locally and in GitHub Actions on every pull request. A failing gate
blocks the merge.

| Gate | Tool | Command |
|---|---|---|
| Formatting | Prettier | `npm run format:check` |
| Linting | ESLint with typescript-eslint | `npm run lint` |
| Types | TypeScript compiler | `npm run typecheck` |
| Unit and route tests | Vitest | `npm test` |
| Architecture rules | dependency-cruiser | `npm run depcruise` |
| Dependency vulnerabilities | npm audit | `npm audit --audit-level=high` |
| Secrets | GitHub secret scanning and push protection | Repository setting |

## Adding a dependency

Before adding a package, check that:

1. the standard library or an already listed package cannot do the job,
2. the package is actively maintained and has a permissive license,
3. the exact version is pinned and the lockfile is committed,
4. the pull request states in one line why it is needed.
