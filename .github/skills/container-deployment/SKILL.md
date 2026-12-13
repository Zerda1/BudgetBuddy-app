---
name: container-deployment
description: Containerizes an existing application and deploys it locally in a container (Docker). Analyzes the stack, writes a Dockerfile and .dockerignore, builds the image, runs and verifies the container, and documents and reviews the deployment. Use when asked to containerize, dockerize, package or deploy an application locally, to write or fix a Dockerfile, .dockerignore or Docker Compose file, or to review a container deployment.
metadata:
  version: "1.0"
  owner: budgetbuddy-team
---

# Container Deployment

## Purpose
Package the existing application with its runtime and dependencies into a container image and
prove that it runs locally, independently of the development environment. The skill is
technology-independent: derive every concrete choice (base image, build command, port, entry
point) from the repository, never from assumptions.

## When to use
- Containerizing or dockerizing an application for the first time.
- Creating, updating or fixing a `Dockerfile`, `.dockerignore` or `compose.yaml`.
- Building, running, troubleshooting or reviewing a local container deployment.

Do not use it for production rollout, cloud infrastructure or CI/CD pipelines; say that these
are out of scope and only list what would be needed.

## Engineering constraints
- Preserve the existing architecture and functionality. Ask before changing application code or
  making significant architectural changes.
- Use trusted, official or verified base images with pinned versions; prefer slim runtime
  variants that support the host architecture (amd64 and arm64, e.g. Apple Silicon).
- Use multi-stage builds: build tools in the build stage, only runtime files in the final image.
- Copy dependency manifests before the source code so dependency layers are cached.
- Run the application as a non-root user; explain any exception.
- Never put secrets into image layers, `ENV`, build arguments or committed files. Inject
  credentials at runtime (environment variables, env files that are not committed, or secrets).
- Externalize configuration: the same image must run in every environment, configured at runtime.
- Inside the container the application must listen on `0.0.0.0`, not `127.0.0.1`.
- Publish ports on `127.0.0.1` by default. No `--privileged`, no Docker socket mount, no public
  exposure without explicit approval.
- Use a named volume for data that must survive container restarts.
- Use Docker Compose only when several services are really needed.
- Never remove containers, images or volumes that belong to other projects, and ask before any
  destructive command (`rm`, `prune`, `volume rm`).
- Never claim a step succeeded without evidence from an actual command.

## Workflow

### 1. Analyze
1. Read the README, architecture docs, dependency manifests, lockfiles and existing deployment files.
2. Identify the technology stack, language and runtime version.
3. Identify build dependencies and runtime dependencies (including databases and other services).
4. Find the build command, the artifact it produces, the entry point and the port the app listens on.
5. Identify configuration and persistence needs and how they can be set via environment variables.
6. Check that the container runtime works: `docker version` and `docker info`.
7. Summarize the deployment plan and any blockers before changing files.

### 2. Generate artifacts
8. Create or update the `Dockerfile` (multi-stage, pinned base images, non-root user, `EXPOSE`,
   production-style start command, `HEALTHCHECK` on an endpoint that returns success without
   parameters or authentication).
9. Create a `.dockerignore` that excludes VCS metadata, IDE files, build output, dependency
   folders, local data, logs and every kind of env or secret file.
10. Externalize runtime configuration: non-secret defaults may be `ENV` values; everything
    environment-specific or secret is passed at `docker run` time.

Stack hints (examples only, always confirm against the repository):
- Java / Maven or Gradle: build with the wrapper or official build image, run the JAR on a JRE
  image (e.g. `eclipse-temurin:<version>-jre`); Spring Boot reads `SPRING_*` environment variables.
- Node.js: `npm ci`, production dependencies only, run with `node`, not a dev server.
- Python: install from a locked requirements file, run with a production server (e.g. gunicorn).

### 3. Build
11. Choose a project-specific image name and tag (e.g. `<app>:1.0`) and build:
    `docker build -t <app>:1.0 .`
12. On failure, read the error, fix the root cause and rebuild.

### 4. Run
13. Check that the container name and host port are free, then start the container, e.g.
    `docker run -d --name <app> -p 127.0.0.1:<host-port>:<container-port> -v <app>-data:<data-dir> <app>:1.0`
14. Make sure no local development server is answering on the same port.

### 5. Verify
15. `docker ps`: container is `Up`, and `(healthy)` if a health check exists.
16. `docker logs --tail 100 <app>`: the application started without errors (redact secrets).
17. Availability: request the published URL (browser or `curl`).
18. Functionality: run at least one smoke test that writes data and reads it back through the
    real interface. An HTTP 200 on the start page alone is not enough.
19. Stop and start the container again, repeat the checks and confirm persisted data survived.

### 6. Troubleshoot
- Build fails: dependency download, build context, `.dockerignore` excluding needed files, architecture.
- Container exits: exit code, entry point, logs, missing configuration.
- Not reachable: listen address, port mapping, startup time, wrong port.
- Unhealthy: health check endpoint returns an error status or the tool used is missing in the image.
- Database errors: connection URL, credentials provided at runtime, volume permissions.
Apply a targeted fix and repeat only the failed step. If blocked, report the blocker and the exact manual steps.

### 7. Document and review
20. Add a deployment section to `README.md` (keep existing content): prerequisites, build and run
    commands, URL, configuration variable names (never values of secrets), logs, stop/restart,
    persistence.
21. Review the deployment for correctness, reproducibility, security, configuration and
    maintainability; list findings with severity and fix; implement at least one improvement and
    re-verify. Store the review in `docs/deployment-review.md`.
22. Do not commit or push unless asked.

## Deliverables
- `Dockerfile` and `.dockerignore`
- A successfully built image and a running, verified container
- Deployment instructions in `README.md`
- `docs/deployment-review.md` with findings and the implemented improvement(s)

## Verification criteria (Definition of Done)
- [ ] The image builds successfully.
- [ ] The container starts and stays running (healthy, if a health check exists).
- [ ] The application is reachable on its published URL.
- [ ] A functional smoke test passed (write and read data).
- [ ] Stop/start was tested and persisted data survived (if the app stores data).
- [ ] No secrets are in the image or in committed deployment files.
- [ ] Deployment instructions are documented.
- [ ] The review is complete, at least one improvement is implemented, open findings are listed.

## Final report
Give a short table: stack and deployment architecture, created or changed files, image tag and
container name, URL, build and run status, smoke test evidence, review findings, open blockers.
Mark every check PASS, FAIL or NOT RUN based only on real evidence, and state clearly that a
local deployment is not production-ready.