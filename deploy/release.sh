#!/bin/bash
# Used by the pipeline: applies the template and sizes, and rolls out an image. Usage: release.sh <image-tag>
set -euo pipefail
cd "$(dirname "$0")"

export AWS_DEFAULT_REGION=eu-west-1 AWS_PAGER=
STACK=clinicos-production
DOMAINS=(clinicos-api.remotiex.com clinicos-admin.remotiex.com)

# The certificate and the database password keep the values that setup.sh gave them.
PARAMS=$(mktemp)
trap 'rm -f "$PARAMS"' EXIT
jq --arg tag "$1" '. + [{ParameterKey: "ImageTag", ParameterValue: $tag}]' parameters-production.json > "$PARAMS"

# Waits until the new version is healthy. If it is not, AWS restores the previous version and settings.
if ! aws cloudformation deploy --stack-name "$STACK" --template-file cloudformation-template.yml \
    --parameter-overrides "file://$PARAMS" --no-fail-on-empty-changeset; then
    aws cloudformation describe-stack-events --stack-name "$STACK" --max-items 40 --output text \
        --query "StackEvents[?contains(ResourceStatus, 'FAILED')].[LogicalResourceId, ResourceStatusReason]" >&2
    exit 1
fi

for domain in "${DOMAINS[@]}"; do
    curl -fsS --retry 10 --retry-delay 6 --retry-all-errors -m 20 -o /dev/null "https://$domain/management/health"
    echo "Live: https://$domain"
done
