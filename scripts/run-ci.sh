#!/data/data/com.termux/files/usr/bin/bash
set -e

BRANCH="${1:-beta}"
BUILD_TYPE="${2:-debug}"

gh auth switch -u flashholicguy
gh workflow run "Recall Android CI" --repo flashholicguy/Recall --ref "$BRANCH" -f build_type="$BUILD_TYPE"
gh run watch --repo flashholicguy/Recall
gh auth switch -u sahilhv
