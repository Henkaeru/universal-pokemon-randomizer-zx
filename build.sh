#!/bin/sh
# Builds PokeRandoZX.jar from source, GUI included, with no IDE:
#   1. fetches JetBrains' GUI form compiler with Maven (first run only, into build-tools/formc/lib)
#   2. compiles everything for Java 8
#   3. compiles the .form files into their GUI classes (what IntelliJ normally does)
#   4. packs classes + resources + the forms runtime into dist/PokeRandoZX.jar
# Needs: JDK 11+ and Maven. Run it from anywhere.
set -e
R=$(cd "$(dirname "$0")" && pwd)
F=$R/build-tools/formc
B=$R/build/classes
D=$R/dist
if ! ls "$F"/lib/java-gui-forms-rt-*.jar >/dev/null 2>&1; then
    echo "Fetching the form compiler (one time)..."
    (cd "$F" && mvn -q -B dependency:copy-dependencies -DoutputDirectory=lib)
fi
FORMS_RT=$(ls "$F"/lib/java-gui-forms-rt-*.jar)
FORMC_CP=$F/classes:$(ls "$F"/lib/*.jar | tr '\n' ':')
mkdir -p "$F/classes"
javac -nowarn -cp "$FORMC_CP" -d "$F/classes" "$F/src/FormCompiler.java"

rm -rf "$B" && mkdir -p "$B" "$D"
cd "$R"
find src -name '*.java' > "$R/build/sources.txt"
javac -nowarn --release 8 -encoding UTF-8 -cp "$FORMS_RT" -d "$B" @"$R/build/sources.txt" 2>&1 \
    | grep -v '^warning\|^Note\|^[0-9]* warning' || true
java -cp "$FORMC_CP" FormCompiler "$B" src "$FORMS_RT"
(cd src && find . -type f ! -name '*.java' ! -name '*.form' -exec cp --parents {} "$B" \;)
(cd "$B" && unzip -oq "$FORMS_RT" 'com/intellij/uiDesigner/core/*')
printf 'Manifest-Version: 1.0\nMain-Class: com.dabomstew.pkrandom.newgui.NewRandomizerGUI\n' > "$R/build/MANIFEST.MF"
rm -f "$D/PokeRandoZX.jar"
jar cfm "$D/PokeRandoZX.jar" "$R/build/MANIFEST.MF" -C "$B" .
cp launcher/* "$D/" 2>/dev/null || true
echo "Built $D/PokeRandoZX.jar"
