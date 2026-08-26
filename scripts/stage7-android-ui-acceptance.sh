#!/usr/bin/env bash
set -euo pipefail

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$repo_root"

expected_branch="ui/stage7-android-foundation"
branch="$(git branch --show-current)"
commit="$(git rev-parse HEAD)"

if [[ "$branch" != "$expected_branch" ]]; then
  echo "ERROR: wrong branch. Expected $expected_branch but found '$branch'." >&2
  exit 1
fi

if [[ -n "$(git status --porcelain)" ]]; then
  echo "ERROR: working tree is not clean. Commit or stash local changes before acceptance." >&2
  exit 1
fi

config_value() {
  local key="$1"
  local env_value="${!key:-}"
  if [[ -n "$env_value" ]]; then
    printf '%s' "$env_value"
    return 0
  fi

  if [[ -f local.properties ]]; then
    local line
    line="$(grep -E "^${key}=" local.properties | tail -n 1 || true)"
    if [[ -n "$line" ]]; then
      printf '%s' "${line#*=}"
      return 0
    fi
  fi

  return 1
}

if ! api_base_url="$(config_value API_BASE_URL)" || [[ -z "$api_base_url" ]]; then
  echo "ERROR: API_BASE_URL is not configured in the environment or local.properties." >&2
  echo "A physical DTH acceptance run needs the tablet to reach the intended synthetic/test backend." >&2
  exit 1
fi

if ! wacom_license="$(config_value WACOM_SIGNATURE_LICENSE)" || [[ -z "$wacom_license" ]]; then
  echo "ERROR: WACOM_SIGNATURE_LICENSE is not configured in the environment or local.properties." >&2
  echo "The value is required for physical signature-capture acceptance. It will not be printed." >&2
  exit 1
fi
unset wacom_license

echo "Stage-7 branch: $branch"
echo "Exact commit:     $commit"
echo "API_BASE_URL:     configured (value intentionally not echoed by this helper)"
echo "Wacom license:    configured (value intentionally not echoed)"
echo

echo "Running the same test/lint/debug-assembly tasks as hosted CI..."
./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug

adb_cmd=""
if command -v adb >/dev/null 2>&1; then
  adb_cmd="$(command -v adb)"
elif [[ -n "${ANDROID_SDK_ROOT:-}" && -x "${ANDROID_SDK_ROOT}/platform-tools/adb" ]]; then
  adb_cmd="${ANDROID_SDK_ROOT}/platform-tools/adb"
elif [[ -n "${ANDROID_HOME:-}" && -x "${ANDROID_HOME}/platform-tools/adb" ]]; then
  adb_cmd="${ANDROID_HOME}/platform-tools/adb"
else
  echo "ERROR: adb was not found on PATH, ANDROID_SDK_ROOT, or ANDROID_HOME." >&2
  exit 1
fi

mapfile_supported=true
if ! type mapfile >/dev/null 2>&1; then
  mapfile_supported=false
fi

if [[ "$mapfile_supported" == true ]]; then
  mapfile -t device_serials < <("$adb_cmd" devices | awk 'NR>1 && $2=="device" {print $1}')
else
  device_serials=()
  while IFS= read -r serial; do
    [[ -n "$serial" ]] && device_serials+=("$serial")
  done < <("$adb_cmd" devices | awk 'NR>1 && $2=="device" {print $1}')
fi

if [[ ${#device_serials[@]} -ne 1 ]]; then
  echo "ERROR: expected exactly one authorized Android device, found ${#device_serials[@]}." >&2
  "$adb_cmd" devices -l
  exit 1
fi

serial="${device_serials[0]}"
model="$("$adb_cmd" -s "$serial" shell getprop ro.product.model | tr -d '\r')"
device="$("$adb_cmd" -s "$serial" shell getprop ro.product.device | tr -d '\r')"
android_version="$("$adb_cmd" -s "$serial" shell getprop ro.build.version.release | tr -d '\r')"
wm_size="$("$adb_cmd" -s "$serial" shell wm size | tr -d '\r')"
wm_density="$("$adb_cmd" -s "$serial" shell wm density | tr -d '\r')"

apk="$repo_root/app/build/outputs/apk/debug/app-debug.apk"
if [[ ! -f "$apk" ]]; then
  echo "ERROR: debug APK was not produced: $apk" >&2
  exit 1
fi

echo
echo_device_summary() {
  echo "Device serial:   $serial"
  echo "Device model:    $model"
  echo "Device codename: $device"
  echo "Android:         $android_version"
  echo "Display size:    $wm_size"
  echo "Display density: $wm_density"
}

echo_device_summary

echo
echo "Installing exact-head debug APK..."
"$adb_cmd" -s "$serial" install -r "$apk"

echo "Launching Stage-7 app..."
"$adb_cmd" -s "$serial" shell am force-stop com.steven.dynamicformdemo
"$adb_cmd" -s "$serial" shell am start -n com.steven.dynamicformdemo/.MainActivity

echo
echo "PASS: build/install/launch preflight completed."
echo
echo "PHYSICAL DTH-A116 STAGE-7 ACCEPTANCE CHECKLIST"
echo "Use SYNTHETIC test tenant/users/forms only. Do not use real customer or patient data."
echo "1. Login: verify labels, keyboard/input behavior, error announcement, password visibility, and no embedded/demo credentials."
echo "2. Work Home / Form Selection: verify compact/expanded layout, readable widths, navigation, form search and no clipped actions."
echo "3. Signing Requests: verify only Pending/In Progress are actionable; Completed/Failed/Cancelled are visibly terminal; no Retry Job appears for terminal records."
echo "4. Open a Pending request: verify it becomes authoritative In Progress before the form opens; if pickup fails, the form must not pretend it opened In Progress."
echo "5. Dynamic Form: verify scrolling, field focus, keyboard avoidance, validation, signature field handoff and Back behavior."
echo "6. Wacom capture: complete a synthetic handwritten signature and verify return to the form/review surface without exposing debug artifacts."
echo "7. Review: verify entered values/signature state are understandable and submission wording does not overclaim security or server success."
echo "8. Online receipt: verify the server-returned submission state and actions are truthful."
echo "9. Offline/local path: with backend unavailable or using the approved synthetic offline scenario, verify SavedOffline is shown as LOCAL/PENDING rather than server success and server-PDF action is unavailable."
echo "10. Drafts: create/resume/delete a synthetic draft and verify no state is lost or mislabeled."
echo "11. Pending Sync: verify local delivery items remain distinct from Signing Request lifecycle states; do not interpret Pending Sync as a server job status."
echo "12. Submission History: verify initial load, refresh failure with existing data retained, empty state, expanded layout, and PDF action behavior."
echo "13. Rotate/orient or resize where supported and check that compact/expanded layouts remain usable without overlap/clipping."
echo "14. Record PASS/FAIL, exact commit '$commit', model '$model', serial/asset reference '$serial', Android '$android_version', and any screenshots/log paths."
echo
echo "Useful evidence commands (run after the manual journey):"
echo "  $adb_cmd -s '$serial' logcat -d > stage7-android-logcat.txt"
echo "  $adb_cmd -s '$serial' shell dumpsys window displays > stage7-android-window.txt"
echo
echo "This helper does not declare Stage 7 complete by itself. Physical observations and independent review still gate formal acceptance."
