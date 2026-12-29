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
| `bootstrap.yml`               | Image repository, screenshot bucket, roles                       |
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

The dashboard's first sign-in is `admin` with that `admin-password`. To read it:

```bash
aws ssm get-parameter --name /clinicos/production/admin-password --with-decryption --query Parameter.Value --output text --region eu-west-1
```

It works until someone changes the password in the dashboard. The release with `20261229200000_ex_reset_admin_password.xml`
puts it back once, on its first start.

## Online subscription payments (Paymob)

Off until you do this. Clinics then pay their ClinicOS invoices by card or mobile wallet.

1. Create the SecureString parameter `/clinicos/production/paymob` with this JSON. The keys and integration numbers
   are in Paymob's dashboard. Never write them in this repository.

   ```json
   {
     "paymob": {
       "secret-key": "",
       "public-key": "",
       "hmac-secret": "",
       "card-key": "",
       "card-integration-id": 0,
       "moto-integration-id": 0,
       "wallet-integration-id": 0,
       "callback-url": "https://<this server>/api/ex/public/paymob/callback",
       "return-url": "https://<web app>/subscription",
       "billing-email": ""
     }
   }
   ```

   - `card-key` encrypts saved cards. Make it with `openssl rand -base64 32` and keep it: with another key, every saved
     card is lost.
   - `card-integration-id` is the one where customers type a card, and it must be set to save cards.
     `moto-integration-id` charges saved cards. Leave out `wallet-integration-id` to take cards only.
   - `billing-email` is a real address of yours. Paymob needs one for each payment, and owners don't give theirs.

2. Set `PaymobEnabled` to `true` in `parameters-production.json` and deploy. If a value is missing, the app says which
   one and doesn't start.

On any other server, set `PAYMOB_*` variables (see the end of `application.yml`), with test keys. With a live key
outside production, saved cards are charged only for the clinics in `PAYMOB_LIVE_CHARGE_CLINIC_IDS`.

## Slack messages

Off until you do this. The team's channel then hears about new clinics, payments, declined cards, clinics that become
read-only, and payments to refund or look up in Paymob. Clinics are named; owners' phone numbers and patients never are.

1. In Slack, create an app with an incoming webhook for the channel. Use a channel of its own.
2. Create the SecureString parameter `/clinicos/production/slack-webhook-url` with the webhook's address. Never write it in
   this repository: anyone who has it can post to the channel.
3. Set `SlackEnabled` to `true` in `parameters-production.json` and deploy.

On any other server, set `SLACK_WEBHOOK_URL`, with another channel's webhook.

## Transfer screenshots

Off until you do this. Staff can then attach a patient's InstaPay or wallet screenshot to a payment.

1. Run `./setup.sh` with administrator access. It creates a private, encrypted S3 bucket and lets only the app use it.
2. Set `ScreenshotsEnabled` to `true` in `parameters-production.json` and deploy.

Screenshots are deleted after 365 days (`ScreenshotDays` in `bootstrap.yml`). Uploads are accepted only from the web app's
address (`WebAppOrigin`) and the phone apps.

On any other server, set `PAYMENT_PROOFS_BUCKET`, `PAYMENT_PROOFS_REGION`, `PAYMENT_PROOFS_ACCESS_KEY_ID` and
`PAYMENT_PROOFS_SECRET_ACCESS_KEY`, plus `PAYMENT_PROOFS_ENDPOINT` for storage other than AWS.

## Operations

```bash
aws logs tail /ecs/clinicos-production --follow --region eu-west-1
```

The database keeps daily backups and can be restored to any point in the last 7 days (RDS console, "Restore to
point in time"). It is not reachable from the internet.
