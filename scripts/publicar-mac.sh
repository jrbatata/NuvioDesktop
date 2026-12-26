#!/bin/sh
# Publica o DMG da versão em DesktopVersion.properties como release no GitHub.
# Antes: aumente VERSION_NAME e VERSION_CODE. O app instalado só atualiza para uma versão maior.
set -e
cd "$(dirname "$0")/.."
version=$(sed -n 's/^VERSION_NAME=//p' composeApp/Configuration/DesktopVersion.properties)
./gradlew :composeApp:packageReleaseDmg --max-workers=2
gh release create "$version" "composeApp/build/compose/release-dmgs/Kino-macOS-$(uname -m)-$version.dmg" \
  --repo jrbatata/NuvioDesktop --title "Kino $version" --notes "${1:-Melhorias e correções.}"
