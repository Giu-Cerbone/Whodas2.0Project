#!/bin/sh
#
# Maven Wrapper Script
#

set -e

# Determine the location of this script
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

# Maven wrapper properties
MAVEN_VERSION="3.9.6"
MAVEN_WRAPPER_JAR="${SCRIPT_DIR}/.mvn/wrapper/maven-wrapper.jar"
MAVEN_WRAPPER_URL="https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/${MAVEN_VERSION}/maven-wrapper-${MAVEN_VERSION}.jar"

# Download wrapper if not present
if [ ! -f "${MAVEN_WRAPPER_JAR}" ]; then
    mkdir -p "$(dirname "${MAVEN_WRAPPER_JAR}")"
    echo "Downloading Maven wrapper..."
    curl -fsSL "${MAVEN_WRAPPER_URL}" -o "${MAVEN_WRAPPER_JAR}" || {
        echo "Failed to download Maven wrapper"
        exit 1
    }
fi

# Run Maven
exec java -jar "${MAVEN_WRAPPER_JAR}" "$@"