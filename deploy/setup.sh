#!/bin/bash
# One-time AWS setup, and any later change that creates or replaces infrastructure. Needs administrator access
# and is safe to run again. Everyday deploys do not use this: pushing to main does (.github/workflows/deploy.yml).
set -euo pipefail
cd "$(dirname "$0")"

export AWS_DEFAULT_REGION=eu-west-1 AWS_PAGER=
STACK=clinicos-production
TMP=$(mktemp) # readable only by you
trap 'rm -f "$TMP"' EXIT
DOMAIN=clinicos-api.remotiex.com
ADMIN_DOMAIN=clinicos-admin.remotiex.com

# Prints a secret from Parameter Store, creating it the first time. Any error except "not found" stops the setup.
secret() {
    local name=/clinicos/production/$1 out
    if out=$(aws ssm get-parameter --name "$name" --with-decryption --query Parameter.Value --output text 2>&1); then
        printf '%s' "$out"
    elif [[ $out == *ParameterNotFound* ]]; then
        out=$(openssl rand "${@:2}" | tr -d '\n')
        # Through a private file, so that the value does not show up in the process list.
        printf '%s' "$out" > "$TMP"
        aws ssm put-parameter --name "$name" --type SecureString --value "file://$TMP" > /dev/null || return 1
        printf '%s' "$out"
    else
        echo "$out" >&2
        return 1
    fi
}

echo "== Image repository and roles"
aws cloudformation deploy --stack-name clinicos-bootstrap --template-file bootstrap.yml \
    --capabilities CAPABILITY_NAMED_IAM --no-fail-on-empty-changeset

echo "== Secrets"
DB_PASSWORD=$(secret db-password -hex 20)
secret jwt-secret -base64 64 > /dev/null
secret admin-password -hex 20 > /dev/null

echo "== HTTPS certificate"
CERT=$(aws acm list-certificates --certificate-statuses ISSUED PENDING_VALIDATION \
    --query "CertificateSummaryList[?DomainName=='$DOMAIN'].CertificateArn | [0]" --output text)
if [ "$CERT" = None ]; then
    CERT=$(aws acm request-certificate --domain-name "$DOMAIN" \
        --subject-alternative-names "$ADMIN_DOMAIN" --validation-method DNS --query CertificateArn --output text)
    sleep 10
fi
if [ "$(aws acm describe-certificate --certificate-arn "$CERT" --query Certificate.Status --output text)" != ISSUED ]; then
    echo "Create these CNAME records at the DNS provider for remotiex.com, wait a few minutes, then run this again:"
    aws acm describe-certificate --certificate-arn "$CERT" \
        --query 'Certificate.DomainValidationOptions[].ResourceRecord.[Name,Value]' --output text
    exit 0
fi

echo "== Load balancer, database, cache and app service (10-15 minutes the first time)"
jq --arg cert "$CERT" --rawfile pw <(printf '%s' "$DB_PASSWORD") '. + [
    {ParameterKey: "CertificateArn", ParameterValue: $cert},
    {ParameterKey: "DatabasePassword", ParameterValue: $pw}]' parameters-production.json > "$TMP"
aws cloudformation deploy --stack-name "$STACK" --template-file cloudformation-template.yml \
    --parameter-overrides "file://$TMP" --no-fail-on-empty-changeset
for s in clinicos-bootstrap "$STACK"; do
    aws cloudformation update-termination-protection --enable-termination-protection --stack-name "$s" > /dev/null
done

echo "Done. Create CNAME records for $DOMAIN and $ADMIN_DOMAIN, both pointing here, then push to main:"
aws cloudformation describe-stacks --stack-name "$STACK" \
    --query "Stacks[0].Outputs[?OutputKey=='LoadBalancerDnsName'].OutputValue" --output text
