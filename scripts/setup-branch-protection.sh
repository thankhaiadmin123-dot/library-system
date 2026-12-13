#!/usr/bin/env bash
# Bật branch protection cho nhánh main. Cần GitHub CLI đã đăng nhập (gh auth login).
# Dùng: ./scripts/setup-branch-protection.sh <owner>/<repo>
set -euo pipefail
REPO="${1:?Thiếu <owner>/<repo>}"
gh api -X PUT "repos/$REPO/branches/main/protection" --input - <<JSON
{
  "required_status_checks": { "strict": true, "contexts": [
    "Build + Unit + API test + JaCoCo + SonarQube",
    "UI test (Playwright) + OWASP ZAP" ] },
  "enforce_admins": true,
  "required_pull_request_reviews": { "required_approving_review_count": 1 },
  "restrictions": null
}
JSON
echo "Đã bật branch protection cho main của $REPO"
