#!/usr/bin/env bash
set -euo pipefail

self_test=false
if [[ ${1:-} == "--self-test" ]]; then
    self_test=true
    shift
fi

if ! $self_test && (( $# < 1 || $# > 2 )); then
    echo "usage: $0 <aab> [apk] | $0 --self-test" >&2
    exit 2
fi

check_elf() {
    local lib=$1
    local aligns
    aligns=$(readelf -lW "$lib" | awk '$1 == "LOAD" { print $NF }')
    if [[ -z "$aligns" ]]; then
        echo "::error::$lib has no LOAD segments" >&2
        return 1
    fi

    local align
    local failed=0
    for align in $aligns; do
        if (( align < 0x4000 )); then
            echo "::error::$lib has LOAD alignment $align, expected at least 0x4000" >&2
            failed=1
        fi
    done
    if (( failed == 0 )); then
        echo "OK ${lib##*/} ($(echo "$aligns" | sort -u | tr '\n' ' '))"
    fi
    return "$failed"
}

if $self_test; then
    work=$(mktemp -d)
    trap 'rm -rf "$work"' EXIT

    python3 - "$work" <<'PY'
import struct
import sys

out = sys.argv[1]
for name, align in (("aligned.so", 0x4000), ("unaligned.so", 0x1000)):
    ident = b"\x7fELF" + bytes([2, 1, 1, 0]) + b"\0" * 8
    header = ident + struct.pack("<HHIQQQIHHHHHH", 3, 183, 1, 0, 64, 0, 0, 64, 56, 1, 0, 0, 0)
    segment = struct.pack("<IIQQQQQQ", 1, 5, 0, 0, 0, 64, 64, align)
    with open(f"{out}/{name}", "wb") as file:
        file.write(header + segment)
PY

    check_elf "$work/aligned.so"
    if check_elf "$work/unaligned.so" 2>/dev/null; then
        echo "::error::self-test: underaligned fixture was accepted" >&2
        exit 1
    fi
    echo "self-test passed"
    exit 0
fi

aab=$1
apk=${2:-}
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

python3 - "$aab" "$work" <<'PY'
import sys
import zipfile

bundle, out = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(bundle) as archive:
    for name in archive.namelist():
        if "/lib/" in name and name.endswith(".so"):
            archive.extract(name, out)
PY

mapfile -t libs < <(find "$work" -type f -name '*.so' | sort)
if (( ${#libs[@]} == 0 )); then
    echo "::error::No native libraries found in $aab" >&2
    exit 1
fi

checked=0
failed=0
for lib in "${libs[@]}"; do
    case $(readelf -h "$lib" | awk -F: '/Class:/ { gsub(/ /, "", $2); print $2 }') in
        ELF64)
            checked=$((checked + 1))
            check_elf "$lib" || failed=1
            ;;
        ELF32)
            echo "Skip 32-bit ${lib#"$work"/}"
            ;;
        *)
            echo "::error::Could not determine ELF class for $lib" >&2
            failed=1
            ;;
    esac
done

if (( checked == 0 )); then
    echo "::error::No 64-bit native libraries found in $aab" >&2
    exit 1
fi

if [[ -n "$apk" ]]; then
    if [[ ! -f "$apk" ]]; then
        echo "::error::APK not found: $apk" >&2
        exit 1
    fi
    sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}
    if [[ -z "$sdk" ]]; then
        echo "::error::Set ANDROID_HOME or ANDROID_SDK_ROOT to locate zipalign" >&2
        exit 1
    fi
    zipalign=$(find "$sdk/build-tools" -type f -name zipalign 2>/dev/null | sort -V | tail -1)
    if [[ -z "$zipalign" ]]; then
        echo "::error::zipalign not found under $sdk/build-tools" >&2
        exit 1
    fi
    if ! "$zipalign" -c -P 16 -v 4 "$apk" >/dev/null; then
        echo "::error::zipalign 16 KB check failed for $apk" >&2
        exit 1
    fi
    echo "zipalign 16 KB check passed"
fi

if (( failed != 0 )); then
    echo "::error::16 KB alignment check failed" >&2
    exit 1
fi

echo "16 KB alignment check passed for $checked 64-bit native libraries"
