#!/bin/bash
# Scan the QR folder and create the QR codes of patients that do not have one yet.
# The app must be running (the patient list is read from its API).
# Usage: ./generate-qr.sh        (APP_CDN_PATIENT_ROOT=/abs/path overrides app.cdn.patient-root)
set -e
cd "$(dirname "$0")"
source ./java-env.sh
APP=target/medecin/WEB-INF
[ -d "$APP/classes" ] || mvn -q package
java -cp "$APP/classes:$APP/lib/*" com.consultation.medecin.service.PatientQrGenerator
