# Sourced by deploy.sh and generate-qr.sh: make sure Java 17+ is used
# (the framework jar is compiled for Java 17; /usr/bin/java is Java 8 on this machine).
java_major() { "$1/bin/java" -version 2>&1 | head -1 | sed -E 's/.*version "(1\.)?([0-9]+).*/\2/'; }

if [ -z "$JAVA_HOME" ] || [ ! -x "$JAVA_HOME/bin/java" ] || [ "$(java_major "$JAVA_HOME")" -lt 17 ]; then
    JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
fi
if [ "$(java_major "$JAVA_HOME")" -lt 17 ] 2>/dev/null || [ ! -x "$JAVA_HOME/bin/java" ]; then
    echo "Java 17+ not found: set JAVA_HOME to a JDK 17 or newer" >&2
    exit 1
fi
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$PATH"
