#!/usr/bin/env bash
# Downloads the icons and the typeface. Run once from the repo root, then commit the results.
set -euo pipefail
res=app/src/main/res
mkdir -p "$res/drawable" "$res/font" licenses

base=https://raw.githubusercontent.com/google/material-design-icons/master
for name in arrow_back search more_vert archive unarchive content_copy edit delete close check keyboard_arrow_down share; do
  curl -fsSL "$base/symbols/android/$name/materialsymbolsrounded/${name}_24px.xml" |
    sed 's/ *android:tint="[^"]*"//' > "$res/drawable/ic_$name.xml"
done
curl -fsSL "$base/symbols/android/send/materialsymbolsrounded/send_fill1_24px.xml" |
  sed 's/ *android:tint="[^"]*"//' > "$res/drawable/ic_send.xml"
curl -fsSL "$base/LICENSE" -o licenses/MaterialSymbols-Apache-2.0.txt

fonts=https://raw.githubusercontent.com/google/fonts/main/ofl/googlesans
work=$(mktemp -d)
curl -fsSL "$fonts/GoogleSans%5BGRAD,opsz,wght%5D.ttf" -o "$work/full.ttf"
curl -fsSL "$fonts/OFL.txt" -o licenses/GoogleSans-OFL.txt
python3 -m pip install --quiet fonttools 2>/dev/null ||
  python3 -m pip install --quiet --break-system-packages fonttools
# Subset first, then pin the axes. The other order takes many minutes.
python3 -m fontTools.subset "$work/full.ttf" --output-file="$work/latin.ttf" --name-IDs='*' \
  --layout-features='kern,liga,ccmp,locl,mark,mkmk,tnum,case' \
  --unicodes="U+0020-007E,U+00A0-024F,U+0259,U+02BB-02BC,U+02C6-02DC,U+1E00-1EFF,U+2010-2027,U+2030-203A,U+2044,U+20A0-20BF,U+2122,U+2190-2193,U+2212,U+2248,U+2260,U+2264-2265"
python3 -m fontTools.varLib.instancer "$work/latin.ttf" opsz=18 GRAD=0 -o "$res/font/google_sans.ttf"
ls -l "$res/font" "$res/drawable"
