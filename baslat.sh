#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
. ./calistir/java-bul.sh
if [ ! -f calistir/vitrin.jar ]; then
  echo 'Hazır JAR bulunamadı. Kaynaktan çalıştırma: ./mvnw spring-boot:run'
  exit 1
fi
echo "Seçilen Java: $VITRIN_JAVA_VERSION ($VITRIN_JAVA)"
echo "Vitrin başlıyor. Started EticaretApplication yazısından sonra http://localhost:${PORT:-8080} adresini açın."
exec "$VITRIN_JAVA" -jar calistir/vitrin.jar "$@"
