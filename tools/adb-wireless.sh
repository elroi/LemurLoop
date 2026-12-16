#!/usr/bin/env bash
# Reconnect wireless adb to a phone that is already paired with this Mac.
#
# Run this from Terminal.app. A Cursor sandbox can start an adb server that
# answers "No route to host" even when the phone accepts a raw connection.
# This script never restarts that server unless this shell has already opened
# the phone's wireless-debugging port.
#
#   tools/adb-wireless.sh
#   tools/adb-wireless.sh --self-test
#   ADB_WIRELESS_SERIAL=RFCY105E1AJ tools/adb-wireless.sh
#
# macOS bash 3.2. Uses dns-sd, so it does not depend on `adb mdns`.

set -euo pipefail

BROWSE_SECONDS="${BROWSE_SECONDS:-8}"

log() {
  printf '%s\n' "$*" >&2
}

die() {
  local code="$1"
  shift
  log "$*"
  exit "$code"
}

# tcp_ok is 1 or 0. Prints: ok, restart, unreachable, stale_port, pair, unknown.
# "failed to connect" contains the words "connect to", so failures are matched first.
classify_connect() {
  local tcp_ok="$1"
  local output="$2"

  if printf '%s\n' "$output" | grep -Eq 'failed to authenticate|[Uu]nauthorized'; then
    printf 'pair\n'
    return
  fi
  if printf '%s\n' "$output" | grep -Eq 'No route to host|Operation not permitted'; then
    if [[ "$tcp_ok" == "1" ]]; then
      printf 'restart\n'
    else
      printf 'unreachable\n'
    fi
    return
  fi
  if printf '%s\n' "$output" | grep -Eq 'Connection refused|Connection reset'; then
    printf 'stale_port\n'
    return
  fi
  if printf '%s\n' "$output" | grep -Eq 'already connected to |connected to '; then
    printf 'ok\n'
    return
  fi
  printf 'unknown\n'
}

# dns-sd browse lines. Prints one instance name per line. Add only.
parse_browse_instances() {
  awk '
    $0 ~ /Add/ && $0 ~ /_adb-tls-connect\._tcp\./ {
      sub(/.*_adb-tls-connect\._tcp\.[[:space:]]+/, "")
      gsub(/\r/, "")
      if ($0 != "" && !seen[$0]++) print
    }
  '
}

# dns-sd -L output. Prints three lines: host, port, serial (serial may be empty).
parse_lookup() {
  local text line host rest port serial
  text=$(cat)
  line=$(printf '%s\n' "$text" | sed -n 's/.*can be reached at //p' | head -n 1)
  host=${line%%:*}
  host=${host%.}
  rest=${line#*:}
  port=${rest%%[!0-9]*}
  serial=$(printf '%s\n' "$text" | sed -n 's/.*serial=\([^ ]*\).*/\1/p' | head -n 1)
  printf '%s\n%s\n%s\n' "$host" "$port" "$serial"
}

run_self_test() {
  local failed=0
  expect() {
    local label="$1" got="$2" want="$3"
    if [[ "$got" != "$want" ]]; then
      log "FAIL $label"
      log "  got:  $(printf '%s' "$got" | tr '\n' '|')"
      log "  want: $(printf '%s' "$want" | tr '\n' '|')"
      failed=1
    fi
  }

  local route="failed to connect to '192.168.1.117:40893': No route to host"
  expect "route with tcp restarts" "$(classify_connect 1 "$route")" "restart"
  expect "route without tcp does not restart" "$(classify_connect 0 "$route")" "unreachable"
  expect "fresh connect" "$(classify_connect 1 "connected to 192.168.1.117:40893")" "ok"
  expect "already connected" "$(classify_connect 1 "already connected to 192.168.1.117:40893")" "ok"
  expect "refused is not a server restart" "$(classify_connect 1 "failed to connect to '192.168.1.117:40893': Connection refused")" "stale_port"
  expect "auth failure" "$(classify_connect 1 "failed to authenticate to 192.168.1.117:40893")" "pair"
  expect "sandbox wording with tcp" "$(classify_connect 1 "failed to connect to '192.168.1.117:40893': Operation not permitted")" "restart"

  local browse
  browse=$(printf '%s\n' \
    'Timestamp     A/R    Flags  if Domain               Service Type         Instance Name' \
    '11:16:44.139  Add        2  15 local.               _adb-tls-connect._tcp. adb-RFCY105E1AJ-2aHg1D' \
    '11:16:44.200  Rmv        2  15 local.               _adb-tls-connect._tcp. adb-OLD' \
    | parse_browse_instances)
  expect "browse keeps the Add instance only" "$browse" "adb-RFCY105E1AJ-2aHg1D"

  local lookup
  lookup=$(printf '%s\n' \
    "11:17:01.236  adb-RFCY105E1AJ-2aHg1D._adb-tls-connect._tcp.local. can be reached at Android_Y7UCUW23.local.:40893 (interface 15)" \
    " given_name=Elroi\\'s\\ S24\\ Ultra serial=RFCY105E1AJ v=2.0 api=37.0 name=SM-S928B" \
    | parse_lookup)
  expect "lookup host port serial" "$lookup" "$(printf '%s\n' 'Android_Y7UCUW23.local' '40893' 'RFCY105E1AJ')"

  if [[ "$failed" -ne 0 ]]; then
    die 1 "self-test failed"
  fi
  log "self-test passed"
}

browse_instances() {
  local outfile pid i
  outfile=$(mktemp)
  dns-sd -B _adb-tls-connect._tcp local. >"$outfile" 2>&1 &
  pid=$!
  i=0
  while [[ "$i" -lt $((BROWSE_SECONDS * 4)) ]]; do
    if grep 'Add' "$outfile" 2>/dev/null | grep -q '_adb-tls-connect\._tcp\.'; then
      break
    fi
    sleep 0.25
    i=$((i + 1))
  done
  kill "$pid" 2>/dev/null || true
  wait "$pid" 2>/dev/null || true
  parse_browse_instances <"$outfile"
  rm -f "$outfile"
}

lookup_instance() {
  local instance="$1"
  local outfile pid i
  outfile=$(mktemp)
  dns-sd -L "$instance" _adb-tls-connect._tcp local. >"$outfile" 2>&1 &
  pid=$!
  i=0
  while [[ "$i" -lt 20 ]]; do
    if grep -q 'can be reached at' "$outfile" 2>/dev/null; then
      break
    fi
    sleep 0.25
    i=$((i + 1))
  done
  kill "$pid" 2>/dev/null || true
  wait "$pid" 2>/dev/null || true
  cat "$outfile"
  rm -f "$outfile"
}

resolve_ipv4() {
  local host="$1"
  local ip
  ip=$(dscacheutil -q host -a name "$host" | awk '/^ip_address:/{print $2; exit}')
  if [[ -z "$ip" ]]; then
    ip=$(ping -c 1 -W 2000 "$host" 2>/dev/null | sed -n 's/.*(\([0-9.][0-9.]*\)).*/\1/p' | head -n 1)
  fi
  printf '%s\n' "$ip"
}

tcp_open() {
  local ip="$1"
  local port="$2"
  local err
  if err=$(nc -z -G 3 "$ip" "$port" 2>&1); then
    printf 'ok\n'
    return
  fi
  printf '%s\n' "$err"
}

connect_once() {
  local target="$1"
  perl -e 'alarm 12; exec @ARGV' adb connect "$target" 2>&1 || true
}

server_cwd() {
  local pid
  pid=$(lsof -nP -iTCP:5037 -sTCP:LISTEN -t 2>/dev/null | head -n 1 || true)
  if [[ -z "${pid:-}" ]]; then
    printf '\n'
    return
  fi
  lsof -a -p "$pid" -d cwd 2>/dev/null | awk 'NR==2 {print $NF}'
}

restart_server() {
  local cwd
  cwd=$(server_cwd || true)
  if [[ -n "$cwd" ]]; then
    log "Stopping the adb server on 127.0.0.1:5037 (cwd: $cwd)."
  else
    log "Stopping the adb server on 127.0.0.1:5037."
  fi
  log "USB debugging drops for a moment, then comes back."
  adb kill-server >/dev/null
  adb start-server >/dev/null
}

device_state() {
  local target="$1"
  adb devices -l | awk -v t="$target" 'NR>1 && index($0, t)==1 {print $2; exit}'
}

wait_until_device() {
  local target="$1"
  local i state
  i=0
  while [[ "$i" -lt 8 ]]; do
    state=$(device_state "$target" || true)
    if [[ "$state" == "device" ]]; then
      printf 'device\n'
      return
    fi
    sleep 0.5
    i=$((i + 1))
  done
  printf '%s\n' "${state:-missing}"
}

drop_stale_wireless() {
  local target="$1"
  local stale
  stale=$(adb devices | awk -v t="$target" 'NR>1 && $1 ~ /:/ && $1 != t {print $1}')
  local endpoint
  for endpoint in $stale; do
    log "Disconnecting stale wireless endpoint $endpoint"
    adb disconnect "$endpoint" >/dev/null || true
  done
}

report_connected() {
  local target="$1"
  local model count
  model=$(adb -s "$target" shell getprop ro.product.model 2>/dev/null | tr -d '\r' || true)
  log "Wireless debugging is connected: $target ${model:-}"
  count=$(adb devices -l | awk 'NR>1 && $2=="device" {n++} END {print n+0}')
  if [[ "${count:-0}" -gt 1 ]]; then
    log "More than one device is attached. For wireless only:"
    log "  export ANDROID_SERIAL=$target"
  fi
}

explain_connect_failure() {
  local verdict="$1"
  local output="$2"
  case "$verdict" in
    pair)
      die 3 "The phone refused this Mac. On the phone open Developer options → Wireless debugging → Pair device with pairing code, then run this script again."
      ;;
    stale_port)
      die 2 "The wireless-debugging port refused the connection. Toggle wireless debugging on the phone and run this script again."
      ;;
    unreachable)
      die 2 "adb cannot reach the phone, and this shell could not open the port either. Leave the adb server as it is."
      ;;
    unknown)
      log "$output"
      die 3 "adb connect did not reach the device state. The adb server was left running."
      ;;
    *)
      log "$output"
      die 3 "adb connect failed ($verdict)."
      ;;
  esac
}

main() {
  if [[ "${1:-}" == "--self-test" || "${1:-}" == "--help" || "${1:-}" == "-h" ]]; then
    if [[ "${1:-}" == "--self-test" ]]; then
      run_self_test
      exit 0
    fi
    log "Usage: tools/adb-wireless.sh [--self-test]"
    log "Optional: ADB_WIRELESS_SERIAL=<serial>  (when more than one phone is advertising)"
    exit 0
  fi

  command -v dns-sd >/dev/null 2>&1 || die 1 "dns-sd is missing. This script is for macOS."
  command -v adb >/dev/null 2>&1 || die 1 "adb is not on PATH."
  command -v nc >/dev/null 2>&1 || die 1 "nc is not on PATH."

  log "Looking for a wireless debugging service…"
  local names name
  names=$(browse_instances || true)
  if [[ -z "$names" ]]; then
    die 1 "No wireless debugging service on this Wi-Fi. Unlock the phone, turn on Developer options → Wireless debugging, and run this script again."
  fi

  local records record host port serial ip
  records=$(mktemp)
  while IFS= read -r name; do
    [[ -z "$name" ]] && continue
    local looked
    looked=$(lookup_instance "$name")
    host=$(printf '%s\n' "$looked" | parse_lookup | sed -n '1p')
    port=$(printf '%s\n' "$looked" | parse_lookup | sed -n '2p')
    serial=$(printf '%s\n' "$looked" | parse_lookup | sed -n '3p')
    if [[ -z "$host" || -z "$port" ]]; then
      log "Skipping $name (no host or port)."
      continue
    fi
    if [[ -n "${ADB_WIRELESS_SERIAL:-}" && "$serial" != "$ADB_WIRELESS_SERIAL" && "$name" != *"$ADB_WIRELESS_SERIAL"* ]]; then
      continue
    fi
    ip=$(resolve_ipv4 "$host")
    if [[ -z "$ip" ]]; then
      log "Skipping $name ($host has no IPv4 address)."
      continue
    fi
    printf '%s\t%s\t%s\t%s\n' "$serial" "$ip" "$port" "$host" >>"$records"
  done <<EOF
$names
EOF

  # One row per ip:port.
  local unique
  unique=$(awk -F '\t' '!seen[$2 ":" $3]++' "$records")
  rm -f "$records"
  if [[ -z "$unique" ]]; then
    die 1 "A wireless debugging name was advertised, but it had no usable IPv4 address. If more than one phone is nearby, set ADB_WIRELESS_SERIAL."
  fi

  local serials
  serials=$(printf '%s\n' "$unique" | awk -F '\t' '$1 != "" {print $1}' | awk '!seen[$0]++')
  local serial_count
  serial_count=$(printf '%s\n' "$serials" | awk 'NF {n++} END {print n+0}')
  if [[ "$serial_count" -gt 1 && -z "${ADB_WIRELESS_SERIAL:-}" ]]; then
    log "More than one phone is advertising wireless debugging:"
    printf '%s\n' "$unique" | awk -F '\t' '{printf "  %s  %s:%s  (%s)\n", ($1=="" ? "(no serial)" : $1), $2, $3, $4}' >&2
    die 5 "Set ADB_WIRELESS_SERIAL to the serial you want, then run this script again."
  fi

  # Prefer a candidate this shell can already open. Do not touch adb before that.
  local chosen="" tcp_result=""
  local row_serial row_ip row_port row_host
  while IFS="$(printf '\t')" read -r row_serial row_ip row_port row_host; do
    [[ -z "${row_ip:-}" ]] && continue
    log "Checking $row_ip:$row_port ($row_host)…"
    if ! ping -c 1 -W 2000 "$row_ip" >/dev/null 2>&1; then
      log "$row_ip does not answer ping."
      continue
    fi
    tcp_result=$(tcp_open "$row_ip" "$row_port")
    if [[ "$tcp_result" == "ok" ]]; then
      chosen="$row_ip:$row_port"
      break
    fi
    if printf '%s\n' "$tcp_result" | grep -Eq 'Operation not permitted|Permission denied'; then
      die 4 "This shell cannot open ${row_ip}:${row_port} (${tcp_result}). Run tools/adb-wireless.sh from Terminal.app. The adb server was not restarted."
    fi
    log "Port $row_port on $row_ip did not accept a connection."
  done <<EOF
$unique
EOF

  if [[ -z "$chosen" ]]; then
    die 2 "The phone did not answer ping, or its wireless-debugging port is closed. Restarting adb will not find it. Toggle wireless debugging and run this script again."
  fi

  log "Phone accepts connections on $chosen. Connecting adb…"
  local output verdict state
  output=$(connect_once "$chosen")
  verdict=$(classify_connect 1 "$output")
  if [[ "$verdict" == "restart" ]]; then
    log "The phone is reachable, and adb said: $(printf '%s' "$output" | tr '\n' ' ')"
    restart_server
    output=$(connect_once "$chosen")
    verdict=$(classify_connect 1 "$output")
    if [[ "$verdict" == "restart" ]]; then
      log "$output"
      die 4 "The new adb server still cannot reach $chosen. This shell is probably sandboxed. Run tools/adb-wireless.sh from Terminal.app."
    fi
  fi
  if [[ "$verdict" != "ok" ]]; then
    explain_connect_failure "$verdict" "$output"
  fi

  state=$(wait_until_device "$chosen")
  if [[ "$state" != "device" ]]; then
    log "$output"
    die 3 "$chosen is '$state', not device. The adb server was left running."
  fi
  drop_stale_wireless "$chosen"
  report_connected "$chosen"
}

main "$@"
