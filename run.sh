#!/usr/bin/env bash
#
# ASMACS — Script de lancement (profil H2 en mémoire)
# Lance l'application ; les données de démonstration (seeds m01→m07)
# sont insérées automatiquement au démarrage.
#
# Usage :
#   ./run.sh            # démarre l'application (profil H2)
#   ./run.sh mysql      # démarre avec MySQL (profil par défaut, voir application.properties)
#
set -euo pipefail

# Se placer dans le dossier du script (racine du projet)
cd "$(dirname "$0")"

PROFILE="${1:-h2}"
PORT="8090"

# ── Couleurs ────────────────────────────────────────────────
VERT='\033[0;32m'; OR='\033[0;33m'; ROUGE='\033[0;31m'; GRAS='\033[1m'; FIN='\033[0m'

echo -e "${GRAS}╔══════════════════════════════════════════════╗${FIN}"
echo -e "${GRAS}║   ASMACS — All School Management Cameroon     ║${FIN}"
echo -e "${GRAS}╚══════════════════════════════════════════════╝${FIN}"
echo -e "Profil : ${GRAS}${PROFILE}${FIN}   ·   Port : ${GRAS}${PORT}${FIN}"
echo

# ── Libérer le port si une instance tourne déjà ─────────────
if command -v fuser >/dev/null 2>&1; then
  if fuser "${PORT}/tcp" >/dev/null 2>&1; then
    echo -e "${OR}→ Port ${PORT} occupé : arrêt de l'instance précédente…${FIN}"
    fuser -k "${PORT}/tcp" >/dev/null 2>&1 || true
    sleep 2
  fi
fi
pkill -9 -f AsmacsApplication >/dev/null 2>&1 || true

# ── Vérifs rapides ──────────────────────────────────────────
if [ ! -f "./mvnw" ]; then
  echo -e "${ROUGE}✗ mvnw introuvable. Lance ce script depuis la racine du projet ASMACS-.${FIN}"
  exit 1
fi
if ! command -v java >/dev/null 2>&1; then
  echo -e "${ROUGE}✗ Java introuvable. Installe un JDK 21+ (java -version).${FIN}"
  exit 1
fi

# ── Infos de connexion ──────────────────────────────────────
echo -e "${VERT}→ Démarrage en cours… (le 1er lancement compile, sois patient)${FIN}"
echo
echo -e "   Une fois « ${GRAS}Started AsmacsApplication${FIN} » affiché :"
echo -e "   ${GRAS}🌐 http://localhost:${PORT}${FIN}"
echo
echo -e "   Comptes de démonstration :"
echo -e "     • Admin       ${GRAS}admin${FIN} / ${GRAS}admin123${FIN}"
echo -e "     • Enseignant  ${GRAS}enseignant1${FIN} / ${GRAS}ens123${FIN}"
echo -e "     • Élève       ${GRAS}eleve1${FIN} / ${GRAS}elv123${FIN}"
echo -e "     • Parent      ${GRAS}parent1${FIN} / ${GRAS}par123${FIN}"
echo
echo -e "   (Ctrl + C pour arrêter)"
echo -e "──────────────────────────────────────────────────────"
echo

# ── Lancement ───────────────────────────────────────────────
if [ "${PROFILE}" = "h2" ]; then
  export SPRING_PROFILES_ACTIVE=h2
fi
exec sh mvnw -DskipTests spring-boot:run
