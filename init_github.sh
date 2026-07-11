#!/bin/bash
# Run this once, from inside the HazardApp/ folder, after creating an empty
# repository on GitHub (https://github.com/new -> do NOT initialize with a README).
#
# Usage:
#   chmod +x init_github.sh
#   ./init_github.sh https://github.com/YOUR_USERNAME/YOUR_REPO.git

set -e

if [ -z "$1" ]; then
  echo "Usage: ./init_github.sh <your-empty-github-repo-url>"
  exit 1
fi

REPO_URL="$1"

git init
git add .
git commit -m "Initial commit: HazardWatch crowdsourced hazard reporting app"
git branch -M main
git remote add origin "$REPO_URL"
git push -u origin main

echo ""
echo "Done. Your source code is now on GitHub at: $REPO_URL"
echo "Paste this URL into strings.xml (about_github_url) and rebuild the app"
echo "so the About page links to it."
