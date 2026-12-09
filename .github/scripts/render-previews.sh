#!/usr/bin/env bash
# Renders every Compose @Preview of every android-application Gradle module with the Android CLI.
#
# Output (relative to the repo root):
#   previews/<module>/...png   rendered images (this is what gets zipped)
#   previews-body.md           release description
#
# Requires: `android` CLI on PATH, JDK, the Gradle wrapper, and an installed Android SDK.
set -euo pipefail

OUT_DIR="previews"
BODY_FILE="previews-body.md"
TOML="gradle/libs.versions.toml"

# --- 1. Discover android-application modules -------------------------------------------------
# A module is an application if its build script applies `com.android.application`, either by id
# or through a version-catalog alias whose id is `com.android.application`.
patterns=("com\.android\.application")
if [ -f "$TOML" ]; then
  while IFS= read -r key; do
    ref="libs.plugins.$(printf '%s' "$key" | tr '_-' '..')"
    patterns+=("${ref//./\\.}([^A-Za-z0-9_.]|\$)")
  done < <(
    awk '/^\[plugins\]/{p=1;next} /^\[/{p=0} p' "$TOML" \
      | grep -E 'id[[:space:]]*=[[:space:]]*"com\.android\.application"' \
      | sed -E 's/^[[:space:]]*([A-Za-z0-9_-]+)[[:space:]]*=.*/\1/'
  )
fi
regex="$(IFS='|'; echo "${patterns[*]}")"

modules=()
while IFS= read -r script; do
  dir="$(dirname "$script")"
  [ "$dir" = "." ] && continue
  modules+=(":${dir#./}")
done < <(
  find . \( -name build -o -name .gradle -o -name node_modules \) -prune -o \
       \( -name build.gradle -o -name build.gradle.kts \) -print \
    | sort | while read -r f; do grep -Eq "$regex" "$f" && echo "$f"; done
)
modules=("${modules[@]//\//:}")

if [ "${#modules[@]}" -eq 0 ]; then
  echo "::error::No android-application Gradle modules found."
  exit 1
fi
echo "android-application modules: ${modules[*]}"

# --- 2. List and render previews per module --------------------------------------------------
rm -rf "$OUT_DIR"; mkdir -p "$OUT_DIR"
fqn_re='^[A-Za-z_][A-Za-z0-9_$]*(\.[A-Za-z0-9_$]+)+$'
rows=""
total=0

for module in "${modules[@]}"; do
  name="${module#:}"; name="${name//:/-}"
  echo "::group::android preview list $module"
  # --all also includes previews that live in modules this application depends on (e.g. :shared).
  android preview list "$module" --all | tee "$name.list.txt"
  echo "::endgroup::"

  mapfile -t fqns < <(grep -E "$fqn_re" "$name.list.txt" | sort -u)
  rm -f "$name.list.txt"
  if [ "${#fqns[@]}" -eq 0 ]; then
    echo "::warning::No @Preview functions found for $module"
    rows+="| \`$module\` | 0 | 0 |"$'\n'
    continue
  fi

  args=()
  for fqn in "${fqns[@]}"; do args+=("--fqn=$fqn"); done

  echo "::group::android preview render $module (${#fqns[@]} previews)"
  android preview render "$module" --output "$OUT_DIR/$name" "${args[@]}"
  echo "::endgroup::"

  images=$(find "$OUT_DIR/$name" -type f -name '*.png' | wc -l)
  total=$((total + images))
  rows+="| \`$module\` | ${#fqns[@]} | $images |"$'\n'
  printf '%s\n' "${fqns[@]}" > "$OUT_DIR/$name/previews.txt"
done

if [ "$total" -eq 0 ]; then
  echo "::error::No preview images were rendered."
  exit 1
fi

# --- 3. Release description ------------------------------------------------------------------
{
  echo "Rendered Compose previews for branch \`${BRANCH_NAME}\`."
  echo
  echo "| Module | Previews found | Images rendered |"
  echo "| --- | ---: | ---: |"
  printf '%s' "$rows"
  echo
  echo "- **Commit:** [\`${GITHUB_SHA:0:7}\`](${GITHUB_SERVER_URL}/${GITHUB_REPOSITORY}/commit/${GITHUB_SHA})"
  echo "- **Workflow run:** ${GITHUB_SERVER_URL}/${GITHUB_REPOSITORY}/actions/runs/${GITHUB_RUN_ID}"
  echo "- **Updated:** $(date -u '+%Y-%m-%d %H:%M UTC')"
  echo "- **Assets:** \`${ZIP_NAME}\` (rendered previews), \`${APK_NAME}\` (Android debug APK)"
} > "$BODY_FILE"

echo "Rendered $total preview image(s)."
