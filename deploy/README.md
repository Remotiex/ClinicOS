# Deploying ClinicOS

```
internet -> load balancer (HTTPS) -> app on ECS Fargate -> RDS MySQL
                                                        -> Valkey (Redis-compatible cache)
```

Everything starts at its smallest size, with one database and no replica. Growing means changing a number, not
the design.

| File                          | Purpose                                                          |
| ----------------------------- | ---------------------------------------------------------------- |
| `parameters-production.json`  | Sizes and counts. No secrets: this repository is public          |
| `cloudformation-template.yml` | Network, load balancer, app, database, cache                     |
| `bootstrap.yml`               | Image repository, container roles, GitHub deploy role            |
| `setup.sh`                    | Creates everything. Run by an administrator, not by the pipeline |
| `release.sh`                  | Run by the pipeline to update the stack                          |

The pipeline is `.github/workflows/deploy.yml`: it tests every pull request to `main`, and tests and deploys every
push to `main`.

## First deploy

1. Run `./setup.sh` with administrator access. It prints two CNAME records that prove domain ownership for HTTPS.
2. Create them at the DNS provider for `remotiex.com`, wait a few minutes, and run `./setup.sh` again. It
   creates the infrastructure and prints the load balancer's address.
3. Create CNAME records for `clinicos-api.remotiex.com` (mobile and web app) and `clinicos-admin.remotiex.com`
   (admin dashboard), both pointing to that address. Then push to `main`.

## Growing

Change `parameters-production.json` and merge to `main`.

| When                              | Change                                                                         |
| --------------------------------- | ------------------------------------------------------------------------------ |
| More traffic                      | `MaxTasks`: the app adds copies by itself when CPU passes 75%                  |
| No downtime if one app copy fails | `MinTasks` to 2                                                                |
| Slow or memory-hungry app         | `TaskCpu` and `TaskMemory`                                                     |
| Busy database                     | `DatabaseInstanceClass` (a few minutes of downtime, in the maintenance window) |
| Real customers                    | `DatabaseMultiAz` to `true`: a standby takes over if the database fails        |
| Busy cache                        | `CacheNodeType`                                                                |

Database storage grows by itself.

## How deploys behave

The new version starts next to the old one and takes over once healthy. If it does not become healthy, AWS goes
back to the previous version and the pipeline fails. Database migrations are not undone, so keep them compatible
with the previous version.

The pipeline can change existing resources but cannot create, replace or delete infrastructure. For that, an
administrator runs `setup.sh`.

## Secrets

`setup.sh` generates them in AWS Systems Manager Parameter Store under `/clinicos/production/`: `admin-password`
(first dashboard password for `admin`), `db-password` and `jwt-secret`. GitHub stores no AWS keys; it gets
short-lived credentials, for the `main` branch only.

## Operations

```bash
aws logs tail /ecs/clinicos-production --follow --region eu-west-1
```

The database keeps daily backups and can be restored to any point in the last 7 days (RDS console, "Restore to
point in time"). It is not reachable from the internet.
