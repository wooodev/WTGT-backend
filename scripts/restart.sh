#!/usr/bin/env bash
# 앱 재시작 스크립트 (배포와 수동 재시작 모두 이 스크립트 사용)
# 사용법: 배포 경로에서  bash scripts/restart.sh <profile> <port>
#   예) bash scripts/restart.sh dev 8080
set -eo pipefail

PROFILE="${1:?profile을 입력하세요 (dev 또는 prod)}"
PORT="${2:?port를 입력하세요 (예: 8080)}"
STOP_TIMEOUT=60      # 종료 대기 (초)
START_TIMEOUT=180    # 시작 대기 (초)
CONSOLE_LOG="console-${PROFILE}.log"
PID_FILE="pid-${PROFILE}.file"

# 지정한 포트를 LISTEN 중인 프로세스 PID 목록
port_pids() {
  ss -ltnpH "sport = :${PORT}" 2>/dev/null | grep -oP 'pid=\K[0-9]+' | sort -u || true
}

# 1. 기존 앱 종료 (pid 파일이 아니라 포트 기준)
OLD_PIDS="$(port_pids)"
if [ -n "${OLD_PIDS}" ]; then
  echo "[restart] 기존 프로세스 종료: ${OLD_PIDS}"
  kill ${OLD_PIDS} || true
  for _ in $(seq 1 "${STOP_TIMEOUT}"); do
    ALIVE=""
    for p in ${OLD_PIDS}; do kill -0 "$p" 2>/dev/null && ALIVE="$ALIVE $p"; done
    [ -z "${ALIVE}" ] && break
    sleep 1
  done
  for p in ${OLD_PIDS}; do
    if kill -0 "$p" 2>/dev/null; then
      echo "[restart] ${STOP_TIMEOUT}초 안에 종료되지 않아 강제 종료: $p"
      kill -9 "$p" || true
    fi
  done
  sleep 2
else
  echo "[restart] ${PORT} 포트를 사용하는 프로세스 없음"
fi

if [ -n "$(port_pids)" ]; then
  echo "[restart] 실패: ${PORT} 포트가 아직 사용 중입니다: $(port_pids)"
  exit 1
fi

# 2. 새 앱 시작
JAR="$(ls -t *-SNAPSHOT.jar | head -1)"
echo "[restart] 시작: ${JAR} (profile=${PROFILE}, port=${PORT})"
set -a
source ~/.env
set +a
nohup java -jar -Dspring.profiles.active="${PROFILE}" "${JAR}" >> "${CONSOLE_LOG}" 2>&1 &
NEW_PID=$!
echo "${NEW_PID}" > "${PID_FILE}"

# 3. 새 앱이 포트를 열 때까지 확인
for _ in $(seq 1 "${START_TIMEOUT}"); do
  if ! kill -0 "${NEW_PID}" 2>/dev/null; then
    echo "[restart] 실패: 앱이 시작 중에 종료됐습니다. 최근 콘솔 로그:"
    tail -n 50 "${CONSOLE_LOG}"
    exit 1
  fi
  if port_pids | grep -qx "${NEW_PID}"; then
    echo "[restart] 성공: PID ${NEW_PID}가 ${PORT} 포트에서 실행 중"
    exit 0
  fi
  sleep 1
done

echo "[restart] 실패: ${START_TIMEOUT}초 안에 ${PORT} 포트가 열리지 않았습니다. 최근 콘솔 로그:"
tail -n 50 "${CONSOLE_LOG}"
exit 1
