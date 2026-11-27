#!/bin/sh
set -eu

if [ "$#" -ne 5 ]; then
    printf '%s\n' "Usage: $0 ECJ.jar ProGuard.jar cldcapi11.jar midpapi20.jar SYMBIAN_JRT_SOURCE" >&2
    exit 2
fi

ecj=$(realpath "$1")
proguard=$(realpath "$2")
cldc=$(realpath "$3")
midp=$(realpath "$4")
jrt=$(realpath "$5")
eswt="$jrt/javauis/eswt_qt"
jrt_support="$eswt/com.nokia.swt.extensions/extra_jars/cdc-compilation-support.jar"
jrt_cldc="$eswt/org.eclipse.swt.qt.linux.x86.me/java_signature_test.jar"
cd "$(dirname "$0")"
base=$(pwd)
temp=$(mktemp -d)
trap 'rm -rf "$temp"' EXIT
mkdir "$temp/classes" "$temp/optional" "$temp/eswt"
# Compile the original Symbian eSWT as a build-time API only.
for path in \
    'org.eclipse.swt/Eclipse_SWT_PI/s60' \
    'org.eclipse.swt/Eclipse_SWT_PI/qt' \
    'org.eclipse.swt/Eclipse_SWT_PI/webkit' \
    'org.eclipse.swt/Eclipse_SWT_PI/common_j2me' \
    'org.eclipse.swt/Eclipse SWT/qt' \
    'org.eclipse.swt/Eclipse SWT/common_j2me' \
    'org.eclipse.swt/Eclipse SWT/common' \
    'org.eclipse.swt/Eclipse SWT Drag and Drop/qt' \
    'org.eclipse.swt/Eclipse SWT Browser/qt' \
    'org.eclipse.swt/Eclipse SWT Browser/common' \
    'org.eclipse.swt/Eclipse SWT Custom Widgets/common' \
    'com.nokia.swt.extensions/extensions' \
    'com.nokia.swt.extensions/midp'
do
    find "$eswt/$path" -type f -name '*.java' ! -name CDCCompatibilityDelegate.java \
        -exec printf '"%s"\n' {} +
done > "$temp/eswt-sources"
printf '"%s"\n' "$jrt/javacommons/utils/javasrc/com/nokia/mj/impl/rt/support/ApplicationUtils.java" \
    >> "$temp/eswt-sources"
java -jar "$ecj" -1.4 -proc:none -nowarn -encoding UTF-8 \
    -bootclasspath "$cldc:$midp:$jrt_cldc:$jrt_support" \
    -d "$temp/eswt" @"$temp/eswt-sources"

java -jar "$ecj" -1.4 -proc:none -nowarn -encoding UTF-8 \
    -bootclasspath "$cldc:$midp" -d "$temp/optional" compile-only/com/nokia/mid/ui/Clipboard.java
java -jar "$ecj" -1.4 -proc:none -nowarn -encoding UTF-8 \
    -bootclasspath "$cldc:$midp" -classpath "$temp/optional:$temp/eswt" -d "$temp/classes" src

cp res/* LICENSE "$temp/classes/"
mkdir "$temp/classes/META-INF"
cp MANIFEST.MF "$temp/classes/META-INF/"
printf '\n' >> "$temp/classes/META-INF/MANIFEST.MF"
java -jar "$proguard" \
    -injars "$temp/classes" -outjars "$temp/15pmm01-Translate.jar" \
    -libraryjars "$cldc" -libraryjars "$midp" -libraryjars "$temp/optional" \
    -libraryjars "$temp/eswt" \
    -dontshrink -dontoptimize -dontobfuscate -microedition

cp "$temp/15pmm01-Translate.jar" "$base/15pmm01-Translate.jar"
