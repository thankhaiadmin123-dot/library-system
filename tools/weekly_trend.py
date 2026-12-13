#!/usr/bin/env python3
"""Vẽ biểu đồ xu hướng theo tuần từ docs/reports/weekly-metrics.csv (tuần,pass,fail,coverage,open_defects).
Mỗi tuần ghi MỘT dòng lấy từ báo cáo công cụ của lần chạy cuối tuần đó."""
import csv, os
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
ROOT = os.path.join(os.path.dirname(__file__), "..", "docs", "reports")
rows = list(csv.DictReader(open(os.path.join(ROOT, "weekly-metrics.csv"), encoding="utf-8")))
wk = [r["week"] for r in rows]
fig, ax = plt.subplots(1, 3, figsize=(13, 3.6))
ax[0].plot(wk, [100 * int(r["pass"]) / max(1, int(r["pass"]) + int(r["fail"])) for r in rows], marker="o"); ax[0].set_title("Tỷ lệ pass (%)")
ax[1].plot(wk, [float(r["coverage"]) for r in rows], marker="o"); ax[1].set_title("Line coverage (%)")
ax[2].bar(wk, [int(r["open_defects"]) for r in rows]); ax[2].set_title("Lỗi đang mở")
plt.tight_layout(); plt.savefig(os.path.join(ROOT, "trend.png"), dpi=150); print("Đã ghi docs/reports/trend.png")
