#!/usr/bin/env bash
# Usage: curseforge-upload.sh <jar> <Fabric|NeoForge> <mod version> <minecraft version> <changelog file> <required project slugs...>
# Needs CURSEFORGE_TOKEN and CURSEFORGE_PROJECT_ID.
set -euo pipefail
shopt -s inherit_errexit

jar=$1 loader=$2 version=$3 minecraft=$4 changelog=$5
shift 5
api=${CURSEFORGE_API:-https://minecraft.curseforge.com/api}

get() {
  curl --fail-with-body -sS --retry 3 -H "X-Api-Token: $CURSEFORGE_TOKEN" "$api/$1"
}

# Kept in files because the version list is too long for a command-line argument.
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
get game/version-types > "$work/types.json"
get game/versions > "$work/versions.json"

# The same version name also exists for other games and for Bukkit, so match on the type as well.
version_id() {
  local id
  id=$(jq -rn --slurpfile types "$work/types.json" --slurpfile versions "$work/versions.json" --arg type "$1" --arg name "$2" '
    [$types[0][] | select(.slug | startswith($type)) | .id] as $ids
    | first($versions[0][] | select((.gameVersionTypeID | IN($ids[])) and (.name | ascii_downcase) == ($name | ascii_downcase)) | .id)')
  if [[ -z $id ]]; then
    echo "::error::CurseForge has no $1 version named $2" >&2
    return 1
  fi
  echo "$id"
}

minecraft_id=$(version_id minecraft "$minecraft")
loader_id=$(version_id modloader "$loader")
java_id=$(version_id java "Java 21")
client_id=$(version_id environment Client)
server_id=$(version_id environment Server)

metadata=$(jq -n --rawfile changelog "$changelog" --arg name "Galacticraft Nova $version ($loader)" \
  --argjson ids "[$minecraft_id,$loader_id,$java_id,$client_id,$server_id]" '{
    changelog: $changelog, changelogType: "markdown", displayName: $name, releaseType: "release", gameVersions: $ids,
    relations: {projects: [$ARGS.positional[] | {slug: ., type: "requiredDependency"}]}
  }' --args "$@")

# Not retried: a timed-out upload may still have gone through.
response=$(curl --fail-with-body -sS -H "X-Api-Token: $CURSEFORGE_TOKEN" \
  -F "file=@$jar;type=application/java-archive" --form-string "metadata=$metadata" \
  "$api/projects/$CURSEFORGE_PROJECT_ID/upload-file") || { echo "::error::CurseForge rejected the upload: $response"; exit 1; }
echo "Uploaded $(basename "$jar") as file $(jq -er .id <<< "$response")"
