#!/usr/bin/env bash

# Only for an isolated SonarQube instance on GitHub Actions.
set -Eeuo pipefail

[[ "${GITHUB_ACTIONS:-}" == true && "${SONAR_HOST_URL:-}" == http://127.0.0.1:9000 ]]

url="$SONAR_HOST_URL"

trap 'echo "::error::SonarQube bootstrap failed at line $LINENO"' ERR

api_call() {
  local label="$1"
  shift

  local response
  local rc

  echo "[SonarQube] $label" >&2

  if response="$(curl --fail-with-body -sS --max-time 60 "$@")"; then
    printf '%s' "$response"
  else
    rc=$?
    echo "[ERROR] $label failed (curl exit $rc)" >&2
    printf '%s' "$response" | jq -r '.errors[]?.msg' >&2 || true
    return "$rc"
  fi
}

# 1. Wait for SonarQube
echo "Waiting for SonarQube..."

for i in $(seq 1 100); do
  if curl -fsS --max-time 5 "$url/api/system/status" 2>/dev/null \
    | jq -e '.status == "UP"' >/dev/null; then
    break
  fi

  sleep 5
done

curl -fsS --max-time 10 "$url/api/system/status" \
  | jq -e '.status == "UP"' >/dev/null

echo "SonarQube is UP"

# 2. Generate a strong temporary password
password="Aa1!$(openssl rand -hex 24)"

echo "::add-mask::$password"

api_call "Change admin password" \
  -u admin:admin \
  -X POST "$url/api/users/change_password" \
  --data-urlencode 'login=admin' \
  --data-urlencode 'previousPassword=admin' \
  --data-urlencode "password=$password" >/dev/null

echo "Admin password changed successfully"

# 3. Generate temporary analysis token
token="$(api_call "Generate CI token" \
  -u "admin:$password" \
  -X POST "$url/api/user_tokens/generate" \
  --data-urlencode "name=ci-${GITHUB_RUN_ID}-${GITHUB_RUN_ATTEMPT}" \
  --data-urlencode 'type=USER_TOKEN' \
  | jq -er '.token | select(length > 0)')"

echo "::add-mask::$token"

printf 'SONAR_TOKEN=%s\n' "$token" >> "$GITHUB_ENV"

echo "CI token generated successfully"

# 4. API helper functions
post() {
  local endpoint="$1"
  shift

  api_call "POST $endpoint" \
    -H "Authorization: Bearer $token" \
    -X POST "$url/api/$endpoint" "$@"
}

get() {
  local endpoint="$1"
  shift

  api_call "GET $endpoint" \
    -H "Authorization: Bearer $token" \
    --get "$url/api/$endpoint" "$@"
}

# 5. Create projects
echo "Creating Backend project..."

post projects/create \
  --data-urlencode 'project=Library-System' \
  --data-urlencode 'name=library-backend' >/dev/null

echo "Creating Frontend project..."

post projects/create \
  --data-urlencode 'project=Library-Frontend' \
  --data-urlencode 'name=Library Frontend' >/dev/null

# 6. Create Quality Gates
create_gate() {
  local gate="$1"
  local existing
  local id

  echo "Creating Quality Gate: $gate"

  post qualitygates/create \
    --data-urlencode "name=$gate" >/dev/null

  existing="$(get qualitygates/show \
    --data-urlencode "name=$gate")"

  jq -e '.conditions | type == "array"' \
    <<<"$existing" >/dev/null

  while IFS= read -r id; do
    [[ -n "$id" ]] || continue

    post qualitygates/delete_condition \
      --data-urlencode "id=$id" >/dev/null

  done < <(jq -r '.conditions[].id' <<<"$existing")
}

# 7. Add Quality Gate conditions
cond() {
  echo "Adding condition: $1 | $2 | $3 | $4"

  post qualitygates/create_condition \
    --data-urlencode "gateName=$1" \
    --data-urlencode "metric=$2" \
    --data-urlencode "op=$3" \
    --data-urlencode "error=$4" >/dev/null
}

backend='Library Gate'
frontend='Library Frontend Gate'

create_gate "$backend"
create_gate "$frontend"

# Shared Quality Gate conditions
for gate in "$backend" "$frontend"; do

  cond "$gate" new_violations GT 0

  cond "$gate" new_security_hotspots_reviewed LT 100

  cond "$gate" new_duplicated_lines_density GT 3

  cond "$gate" duplicated_lines_density GT 3

  for quality in security reliability maintainability; do

    cond "$gate" "software_quality_${quality}_rating" GT 1

  done

done

# Backend coverage requirements
cond "$backend" new_coverage LT 80
cond "$backend" coverage LT 60

# Frontend quality requirements
for quality in security reliability maintainability; do

  cond "$frontend" "new_software_quality_${quality}_rating" GT 1

done

# 8. Assign Quality Gates to projects
echo "Assigning Backend Quality Gate..."

post qualitygates/select \
  --data-urlencode "gateName=$backend" \
  --data-urlencode 'projectKey=Library-System' >/dev/null

echo "Assigning Frontend Quality Gate..."

post qualitygates/select \
  --data-urlencode "gateName=$frontend" \
  --data-urlencode 'projectKey=Library-Frontend' >/dev/null

# 9. Export Quality Gate definitions
mkdir -p sonar-ci-reports

get qualitygates/show \
  --data-urlencode "name=$backend" \
  > sonar-ci-reports/backend-gate-definition.json

get qualitygates/show \
  --data-urlencode "name=$frontend" \
  > sonar-ci-reports/frontend-gate-definition.json

echo "============================================"
echo "SonarQube configuration completed successfully"
echo "Backend: Library-System"
echo "Frontend: Library-Frontend"
echo "============================================"