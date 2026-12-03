#!/data/data/com.termux/files/usr/bin/bash
set -e

echo "=== GitHub CLI Auth ==="
gh auth status

echo ""
echo "=== Local Git Identity ==="
echo "user.name  : $(git config user.name)"
echo "user.email : $(git config user.email)"

echo ""
echo "=== Repository & Branch ==="
echo "remote     : $(git remote get-url origin)"
echo "branch     : $(git branch --show-current)"
