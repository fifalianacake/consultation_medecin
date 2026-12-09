#!/bin/bash
# QR program: waits for new patients on the RabbitMQ queue and writes their QR codes
# into app.cdn.patient-root. Leave it running; Ctrl+C to stop.
# Usage: ./qr-worker.sh        (APP_CDN_PATIENT_ROOT=/abs/path overrides app.cdn.patient-root)
set -e
cd "$(dirname "$0")"
source ./java-env.sh
APP=target/medecin/WEB-INF
[ -d "$APP/classes" ] || mvn -q package
exec java -cp "$APP/classes:$APP/lib/*" com.consultation.medecin.messaging.PatientQrWorker
