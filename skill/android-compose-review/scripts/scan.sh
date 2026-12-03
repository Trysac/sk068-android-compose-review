#!/bin/sh
# Scans .kt files with scan.awk and prints file:line: RULE message.
# Usage: scan.sh <file-or-folder>. Exit 0 no findings, 1 findings, 2 usage error.
if [ "$#" -ne 1 ]; then
  echo "usage: scan.sh <file-or-folder>" >&2
  exit 2
fi
target=$1
if [ ! -e "$target" ]; then
  echo "scan.sh: no such path: $target" >&2
  exit 2
fi
here=$(dirname "$0")
if [ -d "$target" ]; then
  files=$(find "$target" -type f -name '*.kt' | sort)
else
  files=$target
fi
if [ -z "$files" ]; then
  echo "scan.sh: no .kt files under $target" >&2
  exit 2
fi
findings=$(echo "$files" | while IFS= read -r file; do
  awk -f "$here/scan.awk" "$file"
done)
if [ -z "$findings" ]; then
  exit 0
fi
echo "$findings"
exit 1
