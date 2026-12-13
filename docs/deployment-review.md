# Local Docker deployment review

Scope: the root-level Docker build and local H2 deployment. This is a local
development deployment, not a production security review or production-ready
configuration.

## Findings

| Severity | Finding | Mitigation or recommendation |
|---|---|---|
| High | The application has no authentication or authorization. | The published port is bound to `127.0.0.1` for this local deployment. Add authentication before exposing it to another host or network. |
| Medium | The local H2 database uses the `sa` account with an empty password. Anyone with access to the Docker volume can read its files. | Keep the port loopback-only and restrict access to the host and Docker volume. Use an appropriately secured database and credentials for shared deployments. |
| Resolved | The original health check requested `/`, which only confirmed the static HTTP server responded. | It now requests `/api/opening-balance`, which reads through the repository and exercises the database connection without changing application code. |
| Low | Base image tags are pinned, but they still need periodic security updates. | Review and rebuild with updated Java 21 and Maven image tags regularly. |

## Improvements implemented

- The image uses a Maven build stage and a separate Java 21 runtime stage.
- The runtime process uses UID/GID `10001`, and H2 data is isolated in the
  `/data` named-volume mount.
- H2 connection settings are supplied through Spring environment variables;
  no application source or default database configuration was changed.
- The image has a database-backed HTTP health check, and its repository-root
  build context is restricted by an allowlist in `.dockerignore`.
- The host port is published only on `127.0.0.1`; no PostgreSQL container,
  privileged mode, or Docker socket mount is used.

## Verification

- Docker image `budgetbuddy:1.0` built successfully for the host's ARM64
  architecture.
- Container `budgetbuddy` is running and reports `healthy`; port inspection
  confirms `127.0.0.1:8080 -> 8080/tcp`.
- `GET /` returned HTTP 200. A transaction created through
  `POST /api/transactions` was returned by `GET /api/transactions?month=2026-12`.
- After `docker stop` and `docker start`, the first immediate query raced
  application startup. Once the container became healthy, the same
  transaction was returned from the H2 file database in `budgetbuddy-data`.
  The temporary transaction was then deleted and its absence confirmed.
- `mvn --batch-mode verify` from `backend/` completed successfully: 119 tests,
  no failures, errors, or skipped tests.
- Container inspection confirmed UID/GID `10001` and the H2 database file
  under the mounted `/data` volume.
- The database-backed health check returned HTTP 200 and the container
  reported `healthy` after rebuilding with the updated probe.

## Deployment boundary

This deployment is for local use only. The unauthenticated API, empty H2
password, and local-file database are not appropriate for production or
network exposure. Do not remove the `budgetbuddy-data` volume unless its
database contents are intentionally being deleted.
