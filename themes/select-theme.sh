#!/data/data/com.termux/files/usr/bin/bash
set -eu
names=('Neon Red' 'Cyber Blue' 'Matrix' 'Royal Purple' 'AMOLED' 'Gold' 'Ocean' 'Nord' 'Dracula' 'Solar Dark' 'Solar Light' 'Forest' 'Rose' 'Ice' 'Amber' 'Slate' 'Lavender' 'Mint' 'Copper' 'Cherry' 'Paper' 'Mono' 'Deep Sea' 'Sunset' 'Lime' 'Indigo' 'Sand' 'Graphite' 'Electric' 'Snow')
backgrounds=(100608 071321 020c04 150b25 000000 171208 081c29 2e3440 282a36 002b36 fdf6e3 102015 28121d 101e2a 201600 202832 211a30 09251e 24150e 290911 f5f1e8 161616 001b22 30151c 182000 151536 efe2c6 222222 10102a ffffff)
foregrounds=(ff3434 00d9ff 35ff68 bd83ff eeeeee ffc65b 79cfff eceff4 f8f8f2 93a1a1 586e75 a8e6a3 ffb5ce c7f4ff ffbf00 d6e2ef e0c6ff 9affd7 f1a575 ff8299 252525 d0d0d0 59e1dc ffad77 c9ff52 aabaff 493721 b9c5d0 8f8aff 222222)
PS3="Choose theme: "
select theme in "${names[@]}"; do
  if [[ -n "$theme" ]]; then
    i=$((REPLY-1))
    mkdir -p "$HOME/.termux"
    f="$HOME/.termux/colors.properties"
    if [[ -f "$f" ]]; then cp "$f" "$f.backup"; fi
    printf 'background=#%s\nforeground=#%s\ncursor=#%s\n' "${backgrounds[i]}" "${foregrounds[i]}" "${foregrounds[i]}" > "$f"
    termux-reload-settings
    break
  fi
done
