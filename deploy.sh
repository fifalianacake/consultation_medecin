#!/bin/bash
# Build the WAR and copy it into Tomcat 9's webapps folder.
# Usage: TOMCAT_HOME=/path/to/apache-tomcat-9 ./deploy.sh
set -e
TOMCAT_HOME="${TOMCAT_HOME:-$HOME/Musique/Documents/Documents/apache-tomcat-9.0.104}"

mvn -q clean package
rm -rf "$TOMCAT_HOME/webapps/medecin" "$TOMCAT_HOME/webapps/medecin.war"
cp target/medecin.war "$TOMCAT_HOME/webapps/"
echo "Deployed to $TOMCAT_HOME/webapps/medecin.war -> http://localhost:8080/medecin/api/patients"
