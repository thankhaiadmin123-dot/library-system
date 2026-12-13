#!/usr/bin/env python3
"""Plot recorded snapshots; missing values are not converted to zero."""
import csv
from pathlib import Path
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

ROOT = Path(__file__).resolve().parent.parent / "docs" / "reports"

def read(name):
    with (ROOT / name).open(encoding="utf-8-sig", newline="") as f:
        return list(csv.DictReader(f))

rows = read("weekly-metrics.csv")
if not rows:
    raise ValueError("No weekly observations")
weeks = [r["week"] for r in rows]
rates = [100 * int(r["pass"]) / (int(r["pass"]) + int(r["fail"]))
         if int(r["pass"]) + int(r["fail"]) else float("nan") for r in rows]
coverage = [float(r["coverage"]) if r["coverage"] else float("nan") for r in rows]
open_count = [int(r["open_defects"]) if r["open_defects"].strip() else None for r in rows]
plt.rcParams.update({"font.family":"DejaVu Sans","font.size":11})
fig, axes = plt.subplots(1, 3, figsize=(13, 4.3), layout="constrained")
fig.suptitle("Hai mốc đánh giá chất lượng (13–14/12/2026)", fontsize=16)
for ax, data, title, color in [
    (axes[0], rates, "Tỷ lệ pass (%)", "#28765b"),
    (axes[1], coverage, "Line coverage (%)", "#275dad"),
]:
    ax.plot(weeks, data, marker="o", color=color, linewidth=2, markersize=8)
    ax.set_ylim(0, 110)
    ax.margins(x=.23)
    ax.set_title(title)
    ax.grid(axis="y", alpha=.2)
    for x,y in zip(weeks,data):
        if y == y:
            ax.annotate(f"{y:.2f}%", (x,y), xytext=(0,7), textcoords="offset points", ha="center")
ax = axes[2]
for idx, val in enumerate(open_count):
    if val is None:
        ax.text(idx, .72, "Chưa có\ndữ liệu", ha="center", color="#666666")
    else:
        ax.bar(idx, val, color="#b7791f", width=.5)
        ax.annotate(str(val), (idx,val), xytext=(0,8), textcoords="offset points", ha="center")
ax.set_xticks(range(len(weeks)), weeks)
ax.set_xlim(-.5,len(weeks)-.5)
ax.set_ylim(0,max(1,max((v for v in open_count if v is not None),default=0)+.5))
from matplotlib.ticker import MaxNLocator
ax.yaxis.set_major_locator(MaxNLocator(integer=True))
ax.set_title("Lỗi chức năng đang mở")
ax.set_xlabel("Không suy diễn dữ liệu thiếu")
fig.savefig(ROOT / "trend.png", dpi=180)
plt.close(fig)

history = read("ui-run-history.csv")
labels = [r["run"] for r in history]
passed = [int(r["pass"]) for r in history]
failed = [int(r["fail"]) for r in history]
fig,ax = plt.subplots(figsize=(12,4.6),layout="constrained")
x = range(len(labels))
ax.bar([i-.18 for i in x],passed,width=.36,color="#28765b",label="Pass")
ax.bar([i+.18 for i in x],failed,width=.36,color="#b94c44",label="Fail")
for i,a,b in zip(x,passed,failed):
    ax.text(i-.18,a+.35,str(a),ha="center")
    ax.text(i+.18,b+.35,str(b),ha="center")
ax.set_xticks(list(x),labels,rotation=10,ha="right")
ax.set_ylim(0,max(passed+failed)+4)
ax.set_ylabel("Số test")
ax.set_title("UI Test: khắc phục sự cố thiếu trình duyệt")
ax.legend()
ax.grid(axis="y",alpha=.2)
fig.savefig(ROOT/"ui-run-history.png",dpi=180)
plt.close(fig)
print("Created docs/reports/trend.png and docs/reports/ui-run-history.png")
