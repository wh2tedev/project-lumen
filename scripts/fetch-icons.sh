#!/usr/bin/env bash
# Fetches the single-color Devicon (MIT) language logos and converts them to Android vector drawables.
# Logos are trademarks of their owners; see THIRD_PARTY_NOTICES.md.
set -euo pipefail
cd "$(dirname "$0")/.."
version=2.16.0
out=core/designsystem/src/main/res/drawable
tmp=$(mktemp -d); mkdir -p "$out"
names="kotlin java python javascript typescript html5 css3 sass markdown lua rust go c cplusplus csharp php ruby swift dart bash yaml gradle docker git react vuejs nodejs perl haskell scala elixir r julia groovy powershell mysql postgresql json"
for name in $names; do
  for variant in plain; do
    curl -fsSL "https://cdn.jsdelivr.net/npm/devicon@$version/icons/$name/$name-$variant.svg" -o "$tmp/$name.svg" 2>/dev/null || continue
    python3 scripts/svg-to-vector.py "$tmp/$name.svg" "$out/lang_$name.xml" && break
  done
done
echo "Icons: $(ls "$out" | wc -l)"
