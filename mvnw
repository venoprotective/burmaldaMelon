#!/bin/sh
set -eu

BASE_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
WRAPPER_DIR="$BASE_DIR/.mvn/wrapper"
PROPERTIES_FILE="$WRAPPER_DIR/maven-wrapper.properties"

if [ ! -f "$PROPERTIES_FILE" ]; then
    echo "Maven Wrapper settings were not found: $PROPERTIES_FILE" >&2
    exit 1
fi

distribution_url=""
while IFS='=' read -r key value; do
    if [ "$key" = "distributionUrl" ]; then
        distribution_url="$value"
        break
    fi
done < "$PROPERTIES_FILE"

if [ -z "$distribution_url" ]; then
    echo "distributionUrl is missing in $PROPERTIES_FILE" >&2
    exit 1
fi

archive_name=${distribution_url##*/}
maven_dir=${archive_name%-bin.tar.gz}
maven_home="$WRAPPER_DIR/$maven_dir"

if [ ! -x "$maven_home/bin/mvn" ]; then
    archive_path="$WRAPPER_DIR/$archive_name"
    mkdir -p "$WRAPPER_DIR"
    echo "Downloading Maven for this project..."
    curl --fail --location --silent --show-error "$distribution_url" --output "$archive_path"
    tar -xzf "$archive_path" -C "$WRAPPER_DIR"
    rm -f "$archive_path"
fi

exec "$maven_home/bin/mvn" "$@"
