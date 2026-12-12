#!/usr/bin/env bash
set -euo pipefail

if [[ $# != 1 ]]; then
    printf 'Usage: %s http://host:port\n' "$0"
    exit 2
fi

base_url=${1%/}
response_file=$(mktemp)
trap 'rm -f "$response_file"' EXIT

check() {
    local path=$1 expected_status=$2 predicate=$3 actual_status
    if actual_status=$(curl --silent --show-error --max-time 10 --output "$response_file" \
        --write-out '%{http_code}' "$base_url$path") &&
        [[ $actual_status == "$expected_status" ]] && jq -e "$predicate" "$response_file" >/dev/null; then
        printf 'PASS %s (HTTP %s)\n' "$path" "$actual_status"
    else
        printf 'FAIL %s (expected HTTP %s, got %s)\n' "$path" "$expected_status" "$actual_status"
        cat "$response_file"
        return 1
    fi
}

check '/health' 200 '. == {status: "ok"}'
check '/api/shipping?grams=1500&zone=remote' 200 '. == {priceRub: 390}'
check '/api/shipping?grams=0&zone=remote' 400 '. == {error: "invalid_shipping_parameters"}'
