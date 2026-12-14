#!/usr/bin/env bash
# Publie une nouvelle version : tools/release.sh patch|minor|major
#   patch : 0.1.0 → 0.1.1 (corrections)   minor : 0.1.0 → 0.2.0 (nouveautés)   major : 0.1.0 → 1.0.0
# Change la version (un seul endroit : app/build.gradle.kts), date le CHANGELOG, commit, étiquette vX.Y.Z.
# Ensuite, « git push origin main vX.Y.Z » : GitHub construit l'APK signé et le publie (Obtainium le voit).
set -euo pipefail
cd "$(git rev-parse --show-toplevel)"

type="${1:-}"
case "$type" in patch|minor|major) ;; *) echo "Usage : tools/release.sh patch|minor|major"; exit 2 ;; esac
[ -z "$(git status --porcelain)" ] || { echo "Modifications non enregistrées : commit d'abord."; exit 1; }
[ "$(git branch --show-current)" = main ] || { echo "Il faut être sur la branche main."; exit 1; }

GRADLE=app/build.gradle.kts
actuelle="$(sed -n 's/^val versionApp = "\([0-9]*\.[0-9]*\.[0-9]*\)".*/\1/p' "$GRADLE")"
[ -n "$actuelle" ] || { echo "Version introuvable dans $GRADLE (ligne « val versionApp = \"X.Y.Z\" »)."; exit 1; }
IFS=. read -r ma mi pa <<< "$actuelle"
case "$type" in
  patch) pa=$((pa + 1)) ;;
  minor) mi=$((mi + 1)); pa=0 ;;
  major) ma=$((ma + 1)); mi=0; pa=0 ;;
esac
nouvelle="$ma.$mi.$pa"
! git rev-parse -q --verify "refs/tags/v$nouvelle" >/dev/null || { echo "L'étiquette v$nouvelle existe déjà."; exit 1; }

sed -i "s/^val versionApp = \".*\"/val versionApp = \"$nouvelle\"/" "$GRADLE"
# CHANGELOG : ce qui est sous « Pas encore publié » devient la version $nouvelle
if grep -q '^## \[Pas encore publié\]' CHANGELOG.md; then
  sed -i "s/^## \[Pas encore publié\]$/## [Pas encore publié]\n\n## [$nouvelle] - $(date +%Y-%m-%d)/" CHANGELOG.md
fi

git commit -q -am "Version $nouvelle"
git tag -a "v$nouvelle" -m "Version $nouvelle"
echo "Version $nouvelle prête (commit + étiquette v$nouvelle)."
echo "Pour publier : git push origin main v$nouvelle"
