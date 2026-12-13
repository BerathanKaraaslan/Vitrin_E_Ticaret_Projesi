#!/usr/bin/env sh
set -eu
if [ "$#" -ne 2 ]; then
    echo 'Kullanım: ./database/geri-yukle.sh "/yedek/dosyasi.zip" "./data-geri-yuklenen/vitrin"' >&2
    exit 2
fi
VITRIN_RESTORE_CWD=$(pwd)
case "$1" in /*) VITRIN_BACKUP="$1" ;; *) VITRIN_BACKUP="$VITRIN_RESTORE_CWD/$1" ;; esac
case "$2" in /*) VITRIN_TARGET="$2" ;; *) VITRIN_TARGET="$VITRIN_RESTORE_CWD/$2" ;; esac
cd "$(dirname "$0")/.."
. ./calistir/java-bul.sh
exec "$VITRIN_JAVA" -Dloader.main=com.ekip.eticaret.tools.DatabaseRestore -cp calistir/vitrin.jar org.springframework.boot.loader.launch.PropertiesLauncher "$VITRIN_BACKUP" "$VITRIN_TARGET"
