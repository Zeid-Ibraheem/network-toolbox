# tools

`release.sh` : publie une nouvelle version.

```
tools/release.sh patch   # corrections : 0.0.1 → 0.0.2
tools/release.sh minor   # nouveautés  : 0.0.2 → 0.1.0
tools/release.sh major   # gros changement : 0.1.0 → 1.0.0
```

Il change la version (un seul endroit : `versionApp` dans `app/build.gradle.kts`), date la partie « Pas encore publié » du CHANGELOG, fait le commit « Version X » et l'étiquette `vX`. Il affiche ensuite la commande `git push` : une fois l'étiquette sur GitHub, `.github/workflows/release.yml` construit l'APK signé et le publie dans les Releases, où Obtainium le trouve.
