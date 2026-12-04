#!/bin/zsh
# Render the ShutterPilot icons from Design/*.svg.
#
# - Play icon: opaque white background, since store icons must not carry an
#   alpha channel and the template frame assumes white corners.
# - Adaptive foreground: transparent, one PNG per density, inside the safe zone.
# - No legacy mipmap-*/ic_launcher.png and no round icon: minSdk is 31, so every
#   launcher uses the adaptive icon in res/mipmap-anydpi.
set -e
cd "$(dirname "$0")/.."

render() {  # svg w h out [bg]
  local svg="$1" w="$2" h="$3" out="$4" bg="$5"
  mkdir -p "$(dirname "$out")"
  if [[ -n "$bg" ]]; then
    rsvg-convert -w "$w" -h "$h" -b "$bg" "$svg" -o "$out"
  else
    rsvg-convert -w "$w" -h "$h" "$svg" -o "$out"
  fi
  echo "  $(basename "$svg") -> $out (${w}x${h})"
}

echo "-- Play Store icon (512, opaque)"
render Design/app-icon.svg 512 512 Marketing/app-icon-512.png white

echo "-- Adaptive foreground (108dp, transparent)"
typeset -A fg=(mdpi 108 hdpi 162 xhdpi 216 xxhdpi 324 xxxhdpi 432)
for d in mdpi hdpi xhdpi xxhdpi xxxhdpi; do
  s=${fg[$d]}
  render Design/ic_launcher_foreground.svg "$s" "$s" \
    "app/src/main/res/drawable-$d/ic_launcher_foreground.png"
done

echo "-- Placeholder image for the preview area"
render Design/placeholder.svg 384 384 app/src/main/res/drawable-nodpi/placeholder_camera.png

echo "-- Verifying no alpha channel on the store icon"
if sips -g hasAlpha Marketing/app-icon-512.png | grep -q "hasAlpha: yes"; then
  echo "  ERROR: app-icon-512.png still has an alpha channel" >&2
  exit 1
fi
echo "  ok: app-icon-512.png"

echo "-- Icons done."
