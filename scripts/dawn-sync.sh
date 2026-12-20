#!/usr/bin/env bash
# Prepare a later upstream release on a separate local integration branch.
set -euo pipefail
cd "$(git rev-parse --show-toplevel)"
tag=${1:-}
[[ $tag =~ ^v[0-9]+\.[0-9]+\.0$ ]] || { echo "Usage: bash scripts/dawn-sync.sh vX.Y.0" >&2; exit 2; }
ref="refs/tags/upstream/$tag"
git fetch --no-tags upstream "refs/tags/$tag:$ref"
target=$(git rev-parse "$ref^{commit}")
if git merge-base --is-ancestor "$target" HEAD; then
    echo "$tag is already included."
    exit 0
fi
git merge-base HEAD "$target" >/dev/null
git show --no-patch --format='%H %s' "$target"
dir="$(dirname "$PWD")/dawn-sync-$tag"
git worktree add -b "integration/dawn-$tag" "$dir" HEAD
cd "$dir"
echo "Review the merge in $dir. Resolve any conflicts there."
git merge --no-ff --no-commit "$target"
echo "Align version fields, then run python3 scripts/check_dawn.py and make before committing."
