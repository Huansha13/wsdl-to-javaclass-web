#!/bin/bash
cd "$(dirname "$0")"
mvn clean generate-sources
echo "Clases generadas en: target/generated-sources/cxf/"
open target/generated-sources/cxf/