#!/usr/bin/env bash
# Checks that importing ClinicOS.jdl can't undo our work. Copies the project, including uncommitted changes, to
# a temporary folder, regenerates it there and fails if a file changed that isn't in ALLOWED below.
# The project itself is never touched. Needs "npm ci" first. Takes about 10 seconds.
#
#   scripts/check-regeneration.sh          check
#   scripts/check-regeneration.sh --keep   check, and keep the temporary folder to look at
#
# When it fails:
#   - a new *Resource.java: the entity's name is missing from .yo-resolve. It would get an open REST endpoint.
#   - a hand-edited file changed: move the edit to an Ex file, or add the file to .yo-resolve.
#   - an entity's own files changed: ClinicOS.jdl was edited but not imported yet.
set -euo pipefail

# JHipster rewrites these on every import and nothing of ours is in them.
ALLOWED='^src/main/java/com/remotiex/clinicos/(domain/[A-Za-z]+|repository/[A-Za-z]+Repository)\.java$'

project=$(cd "$(dirname "$0")/.." && pwd)
jhipster="$project/node_modules/.bin/jhipster"
[ -x "$jhipster" ] || { echo "JHipster is not installed. Run: npm ci" >&2; exit 2; }

copy=$(mktemp -d "${TMPDIR:-/tmp}/clinicos-regen.XXXXXX")
if [ "${1:-}" = --keep ]; then echo "Copy: $copy"; else trap 'rm -rf "$copy"' EXIT; fi

cd "$project"
# Deleted but uncommitted files are still in the index, so leave out what no longer exists.
git ls-files -z --cached --others --exclude-standard | while IFS= read -r -d '' file; do
  if [ -e "$file" ]; then printf '%s\0' "$file"; fi
done | tar --null -T - -cf - | tar -xf - -C "$copy"

cd "$copy"
git init -q
git add -Af
git -c user.name=check -c user.email=check@localhost -c commit.gpgsign=false commit -qm before --no-verify

if ! "$jhipster" jdl ClinicOS.jdl --force --skip-install --skip-git > "$copy.log" 2>&1; then
  tail -40 "$copy.log" >&2
  echo "JHipster failed. Full log: $copy.log" >&2
  exit 2
fi
rm -f "$copy.log"

git add -A
unexpected=$(git diff --cached --name-status --no-renames | awk -F'\t' -v allowed="$ALLOWED" '!($1 == "M" && $2 ~ allowed)')
if [ -n "$unexpected" ]; then
  echo "Regenerating would change files it shouldn't:" >&2
  echo "$unexpected" >&2
  exit 1
fi
echo "Regenerating is safe."
