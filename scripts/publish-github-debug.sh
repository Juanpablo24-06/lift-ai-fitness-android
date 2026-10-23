#!/usr/bin/env bash
set -euo pipefail

readonly GITHUB_REPOSITORY="Juanpablo24-06/lift-ai-fitness-android"
readonly EXPECTED_CERT_SHA256="9D451F590BEF60F7A94FE9ADDD88F4C7415EB7B97D36D2C3A53F0210DFA7895D"
readonly KEYSTORE_PATH="${HOME}/.config/lift/lift-release.jks"
readonly PASSWORD_FILE="${HOME}/.config/lift/release-store.pass"

usage() {
    echo "Uso: $0 \"Notas de la versión\"" >&2
    exit 2
}

[[ $# -eq 1 && -n "$1" ]] || usage
release_notes="$1"

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$repo_root"

command -v java >/dev/null 2>&1 || { echo "Error: java no está disponible." >&2; exit 1; }
[[ -x ./gradlew ]] || { echo "Error: no se encontró ./gradlew o no es ejecutable." >&2; exit 1; }
command -v gh >/dev/null 2>&1 || { echo "Error: GitHub CLI no está instalada." >&2; exit 1; }
command -v sha256sum >/dev/null 2>&1 || { echo "Error: sha256sum no está disponible." >&2; exit 1; }
gh auth status >/dev/null 2>&1 || { echo "Error: GitHub CLI no está autenticada." >&2; exit 1; }
[[ -f "$KEYSTORE_PATH" ]] || { echo "Error: falta la firma estable en ~/.config/lift/lift-release.jks." >&2; exit 1; }
[[ -f "$PASSWORD_FILE" ]] || { echo "Error: falta ~/.config/lift/release-store.pass." >&2; exit 1; }

repository_visibility="$(gh api "repos/${GITHUB_REPOSITORY}" --jq '.visibility')"
[[ "$repository_visibility" == "public" ]] || {
    echo "Error: ${GITHUB_REPOSITORY} debe ser público para actualizar sin login ni token." >&2
    exit 1
}

version_file="version.properties"
[[ -f "$version_file" ]] || { echo "Error: falta version.properties." >&2; exit 1; }
current_version_code="$(awk -F= '$1 == "VERSION_CODE" { print $2 }' "$version_file")"
version_name="$(awk -F= '$1 == "VERSION_NAME" { print $2 }' "$version_file")"
[[ "$current_version_code" =~ ^[0-9]+$ ]] || { echo "Error: VERSION_CODE inválido." >&2; exit 1; }
[[ -n "$version_name" ]] || { echo "Error: VERSION_NAME inválido." >&2; exit 1; }

lock_dir="${TMPDIR:-/tmp}/lift-github-debug-publish.lock"
if ! mkdir "$lock_dir" 2>/dev/null; then
    echo "Error: ya hay otra publicación debug de Lift en curso." >&2
    exit 1
fi
version_tmp=""
asset_tmp_dir=""
cleanup() {
    [[ -z "$version_tmp" ]] || rm -f "$version_tmp"
    [[ -z "$asset_tmp_dir" ]] || rm -rf "$asset_tmp_dir"
    rmdir "$lock_dir" 2>/dev/null || true
}
trap cleanup EXIT

highest_remote_code=0
while IFS= read -r tag; do
    if [[ "$tag" =~ ^v.+-debug-([0-9]+)$ ]] && (( BASH_REMATCH[1] > highest_remote_code )); then
        highest_remote_code="${BASH_REMATCH[1]}"
    fi
done < <(gh api --paginate "repos/${GITHUB_REPOSITORY}/releases" --jq '.[].tag_name')

next_version_code=$((current_version_code + 1))
if (( next_version_code <= highest_remote_code )); then
    next_version_code=$((highest_remote_code + 1))
fi

version_tmp="$(mktemp)"
awk -F= -v new_code="$next_version_code" '
    $1 == "VERSION_CODE" { print "VERSION_CODE=" new_code; next }
    { print }
' "$version_file" >"$version_tmp"
mv "$version_tmp" "$version_file"
version_tmp=""

./gradlew test :app:assembleDebug -Plift.requireStableSigning=true --no-daemon

apk_path="app/build/outputs/apk/debug/app-debug.apk"
[[ -f "$apk_path" ]] || { echo "Error: no se generó $apk_path." >&2; exit 1; }

apksigner_bin="$(find "${ANDROID_HOME:-${HOME}/Android/Sdk}/build-tools" -maxdepth 2 -type f -name apksigner 2>/dev/null | sort -V | tail -1)"
[[ -x "$apksigner_bin" ]] || { echo "Error: no se encontró apksigner en Android SDK build-tools." >&2; exit 1; }

certificate_report="$($apksigner_bin verify --print-certs "$apk_path")"
certificate_sha256="$(awk -F': ' '/Signer #1 certificate SHA-256 digest/ { print toupper($2); exit }' <<<"$certificate_report")"
[[ -n "$certificate_sha256" ]] || { echo "Error: no se pudo leer el SHA-256 del APK." >&2; exit 1; }
[[ "$certificate_sha256" == "$EXPECTED_CERT_SHA256" ]] || {
    echo "Error: el APK no usa el certificado estable esperado." >&2
    exit 1
}
apk_sha256="$(sha256sum "$apk_path" | awk '{ print toupper($1) }')"

tag="v${version_name}-debug-${next_version_code}"
if gh release view "$tag" --repo "$GITHUB_REPOSITORY" >/dev/null 2>&1; then
    echo "Error: la release ${tag} ya existe; no se reutilizará ese versionCode." >&2
    exit 1
fi

asset_tmp_dir="$(mktemp -d)"
asset_name="lift-debug-v${version_name}-${next_version_code}.apk"
cp "$apk_path" "${asset_tmp_dir}/${asset_name}"

gh release create "$tag" "${asset_tmp_dir}/${asset_name}#Lift debug ${version_name} (${next_version_code})" \
    --repo "$GITHUB_REPOSITORY" \
    --target main \
    --title "Lift ${version_name} debug (${next_version_code})" \
    --notes "$release_notes"

release_url="$(gh release view "$tag" --repo "$GITHUB_REPOSITORY" --json url --jq '.url')"
echo "Publicación completada"
echo "Variante: debug"
echo "versionCode: $next_version_code"
echo "versionName: $version_name"
echo "APK local: $apk_path"
echo "SHA-256 del APK: $apk_sha256"
echo "SHA-256 del certificado: $certificate_sha256"
echo "Release: $release_url"
