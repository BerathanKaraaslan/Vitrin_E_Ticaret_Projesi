#!/usr/bin/env sh
# Kaynak dosya: . calistir/java-bul.sh. Yalnız mevcut süreç için Java seçer.
VITRIN_JAVA=''
VITRIN_JAVA_VERSION=''
vitrin_try_java() {
    [ -z "$VITRIN_JAVA" ] || return 0
    [ -x "$1" ] || return 0
    VITRIN_CANDIDATE_VERSION=$("$1" -version 2>&1 | awk -F '"' '/version/ {print $2; exit}')
    VITRIN_CANDIDATE_MAJOR=$(printf '%s' "$VITRIN_CANDIDATE_VERSION" | cut -d . -f 1 | cut -d - -f 1)
    case "$VITRIN_CANDIDATE_MAJOR" in ''|*[!0-9]*) return 0 ;; esac
    if [ "$VITRIN_CANDIDATE_MAJOR" -ge 17 ] && [ "$VITRIN_CANDIDATE_MAJOR" -le 25 ]; then
        VITRIN_JAVA="$1"
        VITRIN_JAVA_VERSION="$VITRIN_CANDIDATE_VERSION"
    fi
}
if [ -n "${VITRIN_JAVA_HOME:-}" ]; then vitrin_try_java "$VITRIN_JAVA_HOME/bin/java"; fi
if [ -n "${JAVA_HOME:-}" ]; then vitrin_try_java "$JAVA_HOME/bin/java"; fi
if command -v java >/dev/null 2>&1; then vitrin_try_java "$(command -v java)"; fi
for VITRIN_JDK_DIR in "$HOME"/.jdks/* /usr/lib/jvm/* /Library/Java/JavaVirtualMachines/*/Contents/Home; do
    vitrin_try_java "$VITRIN_JDK_DIR/bin/java"
done
if [ -z "$VITRIN_JAVA" ]; then
    echo 'Java 17–25 bulunamadı. JDK kurun veya VITRIN_JAVA_HOME ile mevcut JDK klasörünüzü belirtin.' >&2
    return 1
fi
