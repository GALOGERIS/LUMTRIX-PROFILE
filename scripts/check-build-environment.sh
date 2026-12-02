#!/usr/bin/env bash
set -uo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
UPSTREAM="${ROOT}/upstream/Telegram"
ERRORS=0
WARNINGS=0

ok()   { printf '  [OK]   %s\n' "$1"; }
warn() { printf '  [WARN] %s\n' "$1"; WARNINGS=$((WARNINGS + 1)); }
fail() { printf '  [FAIL] %s\n' "$1"; ERRORS=$((ERRORS + 1)); }

printf '\nLUMTRIX PROFILE — Android build environment check\n\n'

if command -v git >/dev/null 2>&1; then ok "Git: $(git --version)"; else fail "Git is missing"; fi

if command -v java >/dev/null 2>&1; then
  JAVA_VERSION="$(java -version 2>&1 | head -n 1)"
  ok "Java: ${JAVA_VERSION}"
else
  fail "Java is missing (install the JDK version required by upstream Gradle)"
fi

if [ -d "${UPSTREAM}/.git" ]; then
  ok "Telegram upstream checkout exists"
  if [ -f "${UPSTREAM}/gradlew" ]; then ok "Gradle wrapper exists"; else fail "upstream/Telegram/gradlew is missing"; fi
  if [ -d "${UPSTREAM}/TMessagesProj" ]; then ok "Telegram Android module exists"; else fail "TMessagesProj module is missing"; fi
else
  fail "Telegram source is missing; run: bash scripts/get-upstream.sh"
fi

SDK_ROOT="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
if [ -n "${SDK_ROOT}" ] && [ -d "${SDK_ROOT}" ]; then
  ok "Android SDK root is configured"
  if [ -d "${SDK_ROOT}/platforms/android-36" ]; then ok "Android SDK platform 36 found"; else warn "Android SDK platform 36 not found (confirm required version in upstream README)"; fi
  if [ -d "${SDK_ROOT}/ndk/27.2.12479018" ]; then ok "Android NDK 27.2.12479018 found"; else warn "NDK 27.2.12479018 not found (confirm required version in upstream README)"; fi
else
  fail "ANDROID_SDK_ROOT / ANDROID_HOME is not configured"
fi

if [ -d "${UPSTREAM}/TMessagesProj" ]; then
  if [ -f "${UPSTREAM}/TMessagesProj/google-services.json" ]; then
    ok "Firebase google-services.json exists (contents not inspected)"
  else
    warn "Firebase google-services.json is absent; push notification setup is incomplete"
  fi
  if [ -f "${UPSTREAM}/TMessagesProj/config/release.keystore" ]; then
    ok "Release keystore file exists (contents not inspected)"
  else
    warn "Release keystore is absent; signed release builds are not configured"
  fi
  if [ -f "${UPSTREAM}/TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java" ]; then
    ok "BuildVars.java exists; verify app-owned API credentials locally"
  else
    warn "BuildVars.java path differs from the expected upstream layout; inspect upstream README"
  fi
fi

printf '\nResult: %s error(s), %s warning(s).\n' "$ERRORS" "$WARNINGS"
if [ "$ERRORS" -gt 0 ]; then
  printf 'Environment is not ready for a reliable Android build.\n'
  exit 1
fi
printf 'Basic environment checks passed. This does NOT prove that the app compiles or works.\n'
