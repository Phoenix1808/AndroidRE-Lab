"""Check a CipherNest flag without spoilers.

    python check_flag.py "FLAG{...}"
"""
import hashlib
import pathlib
import sys

HASHES = pathlib.Path(__file__).parent / "dist" / "flags.sha256"

if len(sys.argv) != 2:
    sys.exit(__doc__)
if not HASHES.exists():
    sys.exit("dist/flags.sha256 not found - build the challenge first (project/build.sh)")

digest = hashlib.sha256(sys.argv[1].strip().encode()).hexdigest()
for line in HASHES.read_text().splitlines():
    h, level = line.split()
    if h == digest:
        print(f"correct - {level} solved")
        break
else:
    print("nope")
