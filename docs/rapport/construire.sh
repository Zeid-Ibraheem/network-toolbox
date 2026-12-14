#!/usr/bin/env bash
# Construit le rapport PDF à partir de rapport.md.
#   bash construire.sh          brouillon : rapport-sae302-brouillon-AAAA-MM-JJ.pdf
#   bash construire.sh --final  version à rendre : refuse s'il reste des « À COMPLÉTER »
set -Eeuo pipefail
ICI="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ICI"

manque=()
command -v pandoc >/dev/null || manque+=(pandoc-cli)
command -v xelatex >/dev/null || manque+=(texlive-xetex)
if [ "${#manque[@]}" -gt 0 ]; then
  echo "Il manque des outils. Installe-les avec :"
  echo "  sudo pacman -S --needed pandoc-cli texlive-xetex texlive-latexextra texlive-langfrench texlive-fontsrecommended"
  exit 1
fi

# Les « À COMPLÉTER » du texte (la ligne qui définit la commande, dans l'en-tête, ne compte pas).
restants="$(grep -n 'acompleter{' rapport.md | grep -v 'newcommand' || true)"
if [ "${1:-}" = "--final" ]; then
  if [ -n "$restants" ]; then
    echo "Il reste des parties à compléter, pas de version finale :"
    echo "$restants"
    exit 1
  fi
  sortie="rapport-sae302-IBRAHEEM-$(date +%Y-%m-%d).pdf"
else
  sortie="rapport-sae302-brouillon-$(date +%Y-%m-%d).pdf"
fi

pandoc rapport.md --pdf-engine=xelatex --resource-path=. -o "$sortie"
echo "PDF : $ICI/$sortie"
[ -z "$restants" ] || echo "($(echo "$restants" | wc -l) partie(s) encore à compléter, en jaune dans le PDF)"
