#!/bin/sh
set -eu

cd "$(dirname "$0")"
temp=$(mktemp -d)
trap 'rm -rf "$temp"' EXIT
maven=https://repo.maven.apache.org/maven2
sdk=https://raw.githubusercontent.com/Dahmalahi/J2ME-BUILDER-IDE/b9c06a8b9b695e54014ae8e3909815e79afdfaaa

curl -fsSL --retry 2 "$maven/org/eclipse/jdt/core/compiler/ecj/4.6.1/ecj-4.6.1.jar" -o "$temp/ecj.jar"
curl -fsSL --retry 2 "$maven/net/sf/proguard/proguard-base/6.2.2/proguard-base-6.2.2.jar" -o "$temp/proguard.jar"
curl -fsSL --retry 2 "$sdk/J2me%20Builder%20IDE%20v1.9.22%20source%20codes%20.zip" -o "$temp/sdk.zip"

(
    cd "$temp"
    sha256sum -c <<'CHECKSUMS'
9cddda75f4a1b4469e73f44e7b61a3e897d0f657df4797f9106ffe88c4eeade0  ecj.jar
7587a3a415d6aea1946f597f4babe710a245f085bac4dc5e7cda653acfc39b03  proguard.jar
93e45d838edff798e1d2d1654bc1f26b249efe9dc947b2786287ea745a50727f  sdk.zip
CHECKSUMS
    for api in cldcapi11 midpapi20; do
        unzip -p sdk.zip "src/main/assets/j2me/jars/$api.jar" > "$api.jar"
    done
)

jrt_commit=0822c2dcfb807a245ec84ab06006b59df7aedab6
git init -q "$temp/jrt"
git -C "$temp/jrt" fetch -q --depth 1 https://github.com/SymbianSource/oss.FCL.sf.app.JRT.git "$jrt_commit"
test "$(git -C "$temp/jrt" rev-parse FETCH_HEAD)" = "$jrt_commit"
git -C "$temp/jrt" checkout -q FETCH_HEAD -- javauis/eswt_qt \
    javacommons/utils/javasrc/com/nokia/mj/impl/rt/support/ApplicationUtils.java

./build.sh "$temp/ecj.jar" "$temp/proguard.jar" "$temp/cldcapi11.jar" "$temp/midpapi20.jar" "$temp/jrt"
