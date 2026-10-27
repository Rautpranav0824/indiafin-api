import csv
from collections import Counter

rows = list(csv.DictReader(open('src/main/resources/data/pincodes.csv', encoding='utf-8')))
n = len(rows)
EMPTY = {'', 'na', 'nan', 'null', 'none', 'n/a'}

missing = unparseable = out_of_india = ok = 0
bad_examples = []
pairs = Counter()

for r in rows:
    lat, lon = (r['latitude'] or '').strip(), (r['longitude'] or '').strip()
    if lat.lower() in EMPTY or lon.lower() in EMPTY:
        missing += 1
        continue
    try:
        la, lo = float(lat), float(lon)
    except ValueError:
        unparseable += 1
        if len(bad_examples) < 5:
            bad_examples.append((r['officename'], lat, lon))
        continue
    pairs[(lat, lon)] += 1
    if not (6 <= la <= 38 and 68 <= lo <= 98):
        out_of_india += 1
    else:
        ok += 1

print(f"total rows:            {n}")
print(f"missing coordinates:   {missing} ({100*missing/n:.2f}%)")
print(f"unparseable (not a number): {unparseable} ({100*unparseable/n:.2f}%)")
print(f"numeric but outside India bounds: {out_of_india} ({100*out_of_india/n:.2f}%)")
print(f"usable coordinates:    {ok} ({100*ok/n:.2f}%)")
print("unparseable examples:", bad_examples)
print("most repeated (lat, lon) pairs:", pairs.most_common(5))
