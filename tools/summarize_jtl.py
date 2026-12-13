#!/usr/bin/env python3
"""Tóm tắt tệp .jtl (CSV) của JMeter: avg, p95, p99, throughput, tỷ lệ lỗi cho từng luồng T1/T2/T3.
Số liệu lấy trực tiếp từ tệp .jtl thật; không có giá trị nào được nhập tay."""
import argparse, csv, math

def pct(sorted_vals, p):
    if not sorted_vals:
        return 0
    k = max(0, math.ceil(p / 100 * len(sorted_vals)) - 1)
    return sorted_vals[k]

ap = argparse.ArgumentParser()
ap.add_argument("jtl")
ap.add_argument("--users", default="?")
args = ap.parse_args()

rows = {}
t_min, t_max = None, None
with open(args.jtl, newline="", encoding="utf-8") as f:
    for r in csv.DictReader(f):
        label = r["label"]
        if not label.startswith(("T1_", "T2_", "T3_")):
            continue
        ts, el = int(r["timeStamp"]), int(r["elapsed"])
        t_min = ts if t_min is None else min(t_min, ts)
        t_max = ts + el if t_max is None else max(t_max, ts + el)
        rows.setdefault(label, []).append((el, r["success"].lower() == "true"))

print(f"\n### {args.users} người dùng đồng thời\n")
print("| Luồng | Số mẫu | Avg (ms) | p95 (ms) | p99 (ms) | Throughput (req/s) | Lỗi (%) | Đạt p95≤2000 & lỗi≤1% |")
print("|---|---|---|---|---|---|---|---|")
span = max((t_max - t_min) / 1000, 1e-9) if t_min is not None else 1
for label in sorted(rows):
    els = sorted(e for e, _ in rows[label])
    errs = sum(1 for _, ok in rows[label] if not ok)
    n = len(els)
    err_pct = errs / n * 100
    p95 = pct(els, 95)
    print(f"| {label} | {n} | {sum(els)/n:.0f} | {p95} | {pct(els, 99)} | {n/span:.2f} | {err_pct:.2f} | "
          f"{'Đạt' if p95 <= 2000 and err_pct <= 1 else 'Chưa đạt'} |")
