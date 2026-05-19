#!/usr/bin/env bash
# Move non-essential .md files into docs_archive/ (safe) or delete with --delete
# Usage:
#   ./scripts/cleanup_docs.sh         # dry-run (shows what would be moved)
#   ./scripts/cleanup_docs.sh --apply # actually move files into docs_archive/
#   ./scripts/cleanup_docs.sh --delete --yes  # delete permanently (dangerous)

set -euo pipefail
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ARCHIVE_DIR="$ROOT_DIR/docs_archive"
DRY_RUN=true
DO_DELETE=false
AUTO_YES=false

while [[ $# -gt 0 ]]; do
  case "$1" in
    --apply)
      DRY_RUN=false; shift;;
    --delete)
      DO_DELETE=true; DRY_RUN=false; shift;;
    --yes)
      AUTO_YES=true; shift;;
    --help)
      echo "Usage: $0 [--apply] [--delete] [--yes]"; exit 0;;
    *) echo "Unknown option: $1"; exit 2;;
  esac
done

# Whitelist of MD files we recommend keeping in the repo root (relative to $ROOT_DIR)
read -r -d '' KEEP <<'EOF' || true
README.md
IMPLEMENTATION_GUIDE.md
DEPLOYMENT_CHECKLIST.md
QUICK_START.md
TESTING_GUIDE.md
MIGRATION_GUIDE.md
FILE_INVENTORY.md
EOF

# Build patterns of files to consider (top-level .md files)
cd "$ROOT_DIR"
ALL_MD=(./*.md)

declare -A keep_map
while read -r f; do keep_map["$f"]=1; done <<<"$(printf "%s\n" $KEEP)"

to_move=()
for f in "${ALL_MD[@]}"; do
  # if no md files exist, pattern remains as literal './*.md'
  if [[ "$f" == './*.md' ]]; then
    continue
  fi
  base=$(basename "$f")
  if [[ -z "${keep_map[$base]:-}" ]]; then
    to_move+=("$f")
  fi
done

if [[ ${#to_move[@]} -eq 0 ]]; then
  echo "No non-whitelisted .md files found in $ROOT_DIR"
  exit 0
fi

echo "Found the following .md files that are NOT in the recommended keep list:"
for f in "${to_move[@]}"; do echo "  - $f"; done

if $DRY_RUN; then
  echo "\nDry-run: use --apply to move files into $ARCHIVE_DIR, or --delete to remove permanently."
  exit 0
fi

if [[ "$DO_DELETE" == true && "$AUTO_YES" == false ]]; then
  read -p "Permanently delete the above ${#to_move[@]} files? (yes/no) " ans
  if [[ "$ans" != "yes" ]]; then echo "Aborted."; exit 1; fi
fi

mkdir -p "$ARCHIVE_DIR"

for f in "${to_move[@]}"; do
  if [[ "$DO_DELETE" == true ]]; then
    echo "Deleting $f"
    rm -f "$f"
  else
    echo "Moving $f -> $ARCHIVE_DIR/"
    mv "$f" "$ARCHIVE_DIR/"
  fi
done

echo "Done."

