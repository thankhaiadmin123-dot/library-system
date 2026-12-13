#!/usr/bin/env bash
# Only for a freshly created, isolated SonarQube instance on GitHub Actions.
set -euo pipefail
[[ "${GITHUB_ACTIONS:-}" == true && "${SONAR_HOST_URL:-}" == http://127.0.0.1:9000 ]]
url="$SONAR_HOST_URL"

for i in $(seq 1 100); do
  if curl -fsS --max-time 5 "$url/api/system/status" 2>/dev/null | jq -e '.status == "UP"' >/dev/null; then
    break
  fi
  sleep 5
done
curl -fsS --max-time 10 "$url/api/system/status" | jq -e '.status == "UP"' >/dev/null

password="$(openssl rand -hex 24)"
echo "::add-mask::$password"
curl -fsS -u admin:admin -X POST "$url/api/users/change_password" \
  --data-urlencode 'login=admin' --data-urlencode 'previousPassword=admin' \
  --data-urlencode "password=$password" >/dev/null
token="$(curl -fsS -u "admin:$password" -X POST "$url/api/user_tokens/generate" \
  --data-urlencode "name=ci-${GITHUB_RUN_ID}-${GITHUB_RUN_ATTEMPT}" \
  --data-urlencode 'type=USER_TOKEN' | jq -er '.token | select(length > 0)')"
echo "::add-mask::$token"
printf 'SONAR_TOKEN=%s\n' "$token" >> "$GITHUB_ENV"

post() {
  local endpoint="$1"; shift
  curl -fsS -H "Authorization: Bearer $token" -X POST "$url/api/$endpoint" "$@"
}
get() {
  local endpoint="$1"; shift
  curl -fsS -H "Authorization: Bearer $token" --get "$url/api/$endpoint" "$@"
}

# Create separate projects, with the same case-sensitive keys as local scans.
post projects/create --data-urlencode 'project=Library-System' --data-urlencode 'name=library-backend' >/dev/null
post projects/create --data-urlencode 'project=Library-Frontend' --data-urlencode 'name=Library Frontend' >/dev/null

# A new custom gate may already contain default conditions. Clear them and
# install the exact intended conditions; never ignore API errors.
create_gate() {
  local gate="$1" existing id
  post qualitygates/create --data-urlencode "name=$gate" >/dev/null
  existing="$(get qualitygates/show --data-urlencode "name=$gate")"
  jq -e '.conditions | type == "array"' <<<"$existing" >/dev/null
  while IFS= read -r id; do
    [[ -n "$id" ]] || continue
    post qualitygates/delete_condition --data-urlencode "id=$id" >/dev/null
  done < <(jq -r '.conditions[].id' <<<"$existing")
}

cond() {
  post qualitygates/create_condition --data-urlencode "gateName=$1" \
    --data-urlencode "metric=$2" --data-urlencode "op=$3" \
    --data-urlencode "error=$4" >/dev/null
}

backend='Library Gate'
frontend='Library Frontend Gate'
create_gate "$backend"
create_gate "$frontend"
for gate in "$backend" "$frontend"; do
  cond "$gate" new_violations GT 0
  cond "$gate" new_security_hotspots_reviewed LT 100
  cond "$gate" new_duplicated_lines_density GT 3
  cond "$gate" duplicated_lines_density GT 3
  for quality in security reliability maintainability; do
    cond "$gate" "software_quality_${quality}_rating" GT 1
  done
done
cond "$backend" new_coverage LT 80
cond "$backend" coverage LT 60
for quality in security reliability maintainability; do
  cond "$frontend" "new_software_quality_${quality}_rating" GT 1
done
post qualitygates/select --data-urlencode "gateName=$backend" --data-urlencode 'projectKey=Library-System' >/dev/null
post qualitygates/select --data-urlencode "gateName=$frontend" --data-urlencode 'projectKey=Library-Frontend' >/dev/null
mkdir -p sonar-ci-reports
get qualitygates/show --data-urlencode "name=$backend" > sonar-ci-reports/backend-gate-definition.json
get qualitygates/show --data-urlencode "name=$frontend" > sonar-ci-reports/frontend-gate-definition.json
echo "SonarQube projects and Quality Gates configured."
