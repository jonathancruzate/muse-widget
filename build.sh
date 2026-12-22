#!/bin/bash
# Build the One UI 9 Meta Muse Widget APK from source.
# Toolchain: tools/sdk (build-tools 35.0.0, platform android-35) + Temurin JDK 21.
set -euo pipefail
cd "$(dirname "$0")"

export JAVA_HOME="$HOME/workspace/custom-skills/local-rea/tools/jdk"
export PATH="$JAVA_HOME/bin:$PATH"
BT="${ANDROID_SDK_ROOT:-tools/sdk}/build-tools/35.0.0"
ANDROID_JAR="${ANDROID_SDK_ROOT:-tools/sdk}/platforms/android-36/android.jar"
KS="keystore/metamuse.keystore"
KS_PASS_FILE="keystore/keystore-password.txt"

rm -rf build/classes build/dex build/gen
mkdir -p build/gen build/classes build/dex keystore

if [ ! -f "$KS" ]; then
  PASS="$(openssl rand -base64 24 | tr -d '/+=' | head -c 24)"
  echo "$PASS" > "$KS_PASS_FILE"
  chmod 600 "$KS_PASS_FILE"
  keytool -genkeypair -keystore "$KS" -alias onemuse -keyalg RSA -keysize 2048 \
    -validity 10000 -storepass "$PASS" -keypass "$PASS" \
    -dname "CN=Meta Muse Widget, O=JonathanCruzate, C=US" 2>/dev/null
  echo "keystore created"
fi
PASS="$(cat "$KS_PASS_FILE")"

echo "== aapt2 compile =="
find res -type f | sort > build/res-files.txt
"$BT/aapt2" compile --dir res -o build/res.zip

echo "== aapt2 link =="
"$BT/aapt2" link -o build/unsigned.apk \
  -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml \
  --java build/gen \
  --min-sdk-version 24 --target-sdk-version 35 \
  --version-code 57 --version-name "5.5.0" \
  build/res.zip

echo "== panel data lane: deleted (2026-12-15) =="
# The panel data lane was retired 2026-11-29 and deleted from the
# app on 2026-12-15 at Jonathan's order: no endpoint setting, no
# feed client, no producer. The no-secrets guard below keeps the
# baked-artifact patterns as a regression check.
echo "== shizuku libs guard (v5.5.0) =="
# Optional Shizuku boost tier: vendored official dev.rikka.shizuku
# 13.1.5 api/provider/aidl/shared from Maven Central, house
# pattern (AAR+POM in libs-src/, extracted classes.jar in libs/,
# local-only build input like the keystore). Provenance and
# hashes: docs/v5.5.0-shizuku-boost-2026-12-22.md. No AndroidX:
# the jars reference none at runtime (annotation is a runtime
# scope POM entry only), and the dex guard below enforces it.
for pair in \
  "libs/shizuku-api-13.1.5.jar 4315fcd853f487321548be5a997749fe43105fa29aaaa6f6e7a8cdc958a38357" \
  "libs/shizuku-provider-13.1.5.jar 35aee86b938cb8d06b315c9d73c30f41ec7cfdc10009a5de83733bc5c4db5051" \
  "libs/shizuku-aidl-13.1.5.jar 584945c98f21b0c4e3ccdb74b51528f89852174c30bb2a4786c43a8ca456e496" \
  "libs/shizuku-shared-13.1.5.jar 8557b8c715d374f8da18e148ca5b971d1c7435e91447e6d4f7664403c7328760"; do
  set -- $pair
  if [ ! -f "$1" ]; then
    echo "SHIZUKU LIBS GUARD FAILED: $1 missing (refetch per docs/v5.5.0-shizuku-boost-2026-12-22.md)"
    exit 1
  fi
  ACTUAL="$(sha256sum "$1" | cut -d' ' -f1)"
  if [ "$ACTUAL" != "$2" ]; then
    echo "SHIZUKU LIBS GUARD FAILED: $1 hash $ACTUAL != recorded $2"
    exit 1
  fi
done
LIB_JARS="$(ls libs/shizuku-*.jar)"
LIB_CP="$(echo "$LIB_JARS" | tr '\n' ':' | sed 's/:$//')"
echo "shizuku libs guard passed"

echo "== javac =="
find src build/gen -name "*.java" > build/sources.txt
javac -source 8 -target 8 -bootclasspath "$ANDROID_JAR" -cp "$LIB_CP" -d build/classes @build/sources.txt

echo "== d8 =="
"$BT/d8" --release --min-api 24 --lib "$ANDROID_JAR" --output build/dex $(find build/classes -name "*.class") $LIB_JARS

echo "== shizuku dex guard (v5.5.0) =="
"$BT/dexdump" -f build/dex/classes.dex > build/dexdump.txt
for cls in "Lrikka/shizuku/Shizuku;" "Lrikka/shizuku/ShizukuProvider;" \
           "Lcom/jonathancruzate/metamusewidget/ShizukuBoost;" \
           "Lcom/jonathancruzate/metamusewidget/BoostUserService;"; do
  if ! grep -q "Class descriptor.*$cls" build/dexdump.txt; then
    echo "SHIZUKU DEX GUARD FAILED: $cls missing from dex"
    exit 1
  fi
done
if grep "Class descriptor  : 'Landroidx/" build/dexdump.txt > /dev/null; then
  echo "SHIZUKU DEX GUARD FAILED: androidx class defined in dex (none allowed)"
  exit 1
fi
echo "shizuku dex guard passed"

echo "== package dex =="
# classes.dex must sit at the APK root, not under dex/
(cd build/dex && zip -q ../unsigned.apk classes.dex)

echo "== render guard (v4.6.2, extended v4.8.0; REA-RENDER-DIFF-431) =="
# The 4.3.2->4.5.2 render break was a plain <View> (iv_logo_hit) in the
# widget layout: android.view.View is not a RemoteViews-supported type, so
# One UI Home fails inflation and shows "Couldn't add widget". v4.8.0
# extends the guard from the one search-bar layout to EVERY widget
# layout: everything referenced by any widget-info file
# (initialLayout + previewLayout) plus every res/layout/widget_*.xml
# (the panel widget's density layouts are referenced from provider
# code via the responsive RemoteViews map, not from widget-info):
# each compiled layout is scanned and EVERY element in it must be a
# RemoteViews-supported (@RemoteView) view class. The iv_logo_hit
# resource-name check stays as well.
RV_SUPPORTED="FrameLayout LinearLayout RelativeLayout GridLayout AnalogClock Button Chronometer ImageButton ImageView ProgressBar TextClock TextView ViewFlipper ListView GridView StackView AdapterViewFlipper"
WIDGET_LAYOUTS="$( { grep -hoE '@layout/[A-Za-z0-9_]+' res/xml/widget_info*.xml | sed 's,^@layout/,,'; ls res/layout/widget_*.xml | sed -e 's,^res/layout/,,' -e 's,\.xml$,,'; } | sort -u )"
if [ -z "$WIDGET_LAYOUTS" ]; then
  echo "RENDER GUARD FAILED: no widget layouts found in res/xml/widget_info*.xml"
  exit 1
fi
for L in $WIDGET_LAYOUTS; do
  echo "render guard: scanning compiled res/layout/$L.xml"
  ELEMENTS="$("$BT/aapt2" dump xmltree build/unsigned.apk --file "res/layout/$L.xml" | grep -oE 'E: [A-Za-z][A-Za-z0-9_.]*' | sed 's,^E: ,,' | sort -u)"
  for E in $ELEMENTS; do
    case " $RV_SUPPORTED " in
      *" $E "*) ;;
      *) echo "RENDER GUARD FAILED: res/layout/$L.xml contains non-RemoteViews element <$E>"; exit 1 ;;
    esac
  done
done
if "$BT/aapt2" dump resources build/unsigned.apk | grep -q "iv_logo_hit"; then
  echo "RENDER GUARD FAILED: iv_logo_hit present in resources.arsc"
  exit 1
fi
echo "render guard passed"

echo "== no-secrets guard (v4.7.0) =="
# No secrets in the APK, ever. Fail the build if source or the
# compiled dex contains either Worker secret's VALUE, the
# MacroDroid webhook URL, or the webhook host pattern. Secret
# values are read from their 0600 files into shell variables
# for the comparison only, never printed. The panel-data
# artifact patterns below stay as a regression check after
# the lane's deletion on 2026-12-15.
DEX="build/dex/classes.dex"
secret_guard_check() {
  # $1 = literal value (may be empty), $2 = label
  local v="$1"
  [ "${#v}" -ge 8 ] || return 0
  if grep -qF "$v" "$DEX" || grep -rqF "$v" src res AndroidManifest.xml; then
    echo "NO-SECRETS GUARD FAILED: $2 found in dex or source"
    exit 1
  fi
}
POLL_SECRET_FILE="$HOME/workspace/goals/manage-my-smart-home/hidden_files/st-webhook-poll-secret.txt"
PHONE_SECRET_FILE="$HOME/workspace/goals/phone-notification-tray-management/hidden_files/phone_push_secret.txt"
WEBHOOKS_FILE="$HOME/workspace/goals/manage-my-smart-home/hidden_files/macrodroid-webhooks.json"
[ -f "$POLL_SECRET_FILE" ] && secret_guard_check "$(cat "$POLL_SECRET_FILE")" "POLL_SECRET value"
[ -f "$PHONE_SECRET_FILE" ] && secret_guard_check "$(cat "$PHONE_SECRET_FILE")" "PHONE_PUSH_SECRET value"
if [ -f "$WEBHOOKS_FILE" ]; then
  WEBHOOK_URL="$(python3 -c 'import json,sys; print(json.load(open(sys.argv[1]))["muse"])' "$WEBHOOKS_FILE" 2>/dev/null || true)"
  secret_guard_check "$WEBHOOK_URL" "MacroDroid webhook URL"
fi
if grep -qa "panel-data" "$DEX" || grep -qa "PanelConfig" "$DEX"; then
  echo "NO-SECRETS GUARD FAILED: deleted panel data lane artifact in dex"
  exit 1
fi
if grep -q "trigger.macrodroid.com" "$DEX" || grep -rq "trigger.macrodroid.com" src res; then
  echo "NO-SECRETS GUARD FAILED: MacroDroid webhook host pattern in dex or source"
  exit 1
fi
echo "no-secrets guard passed"

echo "== zipalign + sign =="
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk
"$BT/apksigner" sign --ks "$KS" --ks-pass "pass:$PASS" --key-pass "pass:$PASS" \
  --out Meta-Muse-Widget-5.5.0.apk build/aligned.apk

echo "== verify =="
"$BT/apksigner" verify --print-certs Meta-Muse-Widget-5.5.0.apk
ls -lh Meta-Muse-Widget-5.5.0.apk
