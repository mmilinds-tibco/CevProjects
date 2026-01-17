#!/usr/bin/env bash
# cleanup-branches.sh

# Number of days (default: 90)
DAYS=${1:-90}
now=$(date +%s)

echo "🔍 Checking for local branches older than $DAYS days..."
echo

while read -r branch date; do
  # Skip protected branches
  if [[ "$branch" =~ ^(main|master|develop)$ ]]; then
    continue
  fi

  # Calculate age in days
  age=$(( (now - date) / 86400 ))

  if [ $age -gt $DAYS ]; then
    echo "⚠️  Branch '$branch' is $age days old."
    # Force read from terminal instead of stdin
    read -p "Do you want to delete it? [y/N] " confirm < /dev/tty
    if [[ "$confirm" =~ ^[Yy]$ ]]; then
      git branch -D "$branch"
      echo "🗑️  Deleted $branch"
    else
      echo "⏭️  Skipped $branch"
    fi
    echo
  fi
done < <(git for-each-ref --sort=committerdate refs/heads/ \
          --format="%(refname:short) %(committerdate:unix)")

