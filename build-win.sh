#!/bin/sh
# Windows (Git Bash) version of FireFrame's build.sh: same steps, Windows tool names and path separators.
set -e
cd /c/Users/Michael/Documents/FireTv/FireFrame
JH="/c/Program Files/Eclipse Adoptium/jdk-17.0.21.10002-hotspot"
export JAVA_HOME="C:\\Program Files\\Eclipse Adoptium\\jdk-17.0.21.10002-hotspot"
export PATH="$JH/bin:$PATH"
SDKW="C:/Users/Michael/AppData/Local/Android/Sdk"
BT=/c/Users/Michael/AppData/Local/Android/Sdk/build-tools/34.0.0
BTW=$SDKW/build-tools/34.0.0
JAR=$SDKW/platforms/android-34/android.jar

rm -rf out; mkdir -p out/classes out/dex
"$BT/aapt2.exe" compile --dir app/res -o out/res.zip
"$BT/aapt2.exe" link -o out/base.apk -I "$JAR" --manifest app/AndroidManifest.xml \
  --min-sdk-version 22 --target-sdk-version 34 out/res.zip
javac -nowarn -Xlint:-options -encoding UTF-8 -source 1.8 -target 1.8 -bootclasspath "$JAR;$BTW/core-lambda-stubs.jar" \
  -d out/classes $(find app/src -name "*.java")
cmd //c "$(cygpath -w "$BT/d8.bat")" --min-api 22 --release --lib "$JAR" --output out/dex $(find out/classes -name '*.class')
cp out/base.apk out/unsigned.apk
(cd out/dex && jar uf ../unsigned.apk classes.dex)
# Windows aapt2 -A writes asset paths with backslashes; jar writes them with forward slashes.
jar u0Mf out/unsigned.apk -C app assets
"$BT/zipalign.exe" -f 4 out/unsigned.apk out/aligned.apk
KS=key.jks; PASS=fireframe
[ -f "$KS" ] || keytool -genkeypair -keystore "$KS" -storepass "$PASS" -keypass "$PASS" -alias fireframe \
  -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=FireFrame" >/dev/null 2>&1
cmd //c "$(cygpath -w "$BT/apksigner.bat")" sign --ks "$KS" --ks-pass "pass:$PASS" --out out/fireframe.apk out/aligned.apk
echo "Built out/fireframe.apk ($(du -k out/fireframe.apk | cut -f1) KB)"
