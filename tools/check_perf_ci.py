#!/usr/bin/env python3
"""Validate real JMeter CSVs and enforce the thesis SLA at 100 users."""
import csv
import math
import sys
from pathlib import Path

LEVELS = (10, 50, 100, 200)
LABELS = ("T1_Tim_kiem_sach", "T2_Dat_muon", "T3_Tra_sach")
ITERATIONS = 30
FIELDS = (
    "Users", "PeakThreads", "Transaction", "Samples", "Expected",
    "AvgMs", "P95Ms", "P99Ms", "Throughput", "ErrorPercent", "Result",
)


def percentile(values, p):
    ordered = sorted(values)
    return ordered[math.ceil(len(ordered) * p) - 1]


def main(root):
    runs = list(root.glob("run_*"))
    if len(runs) != 1:
        print(f"Expected one JMeter run directory, found {len(runs)}", file=sys.stderr)
        return 1
    run = runs[0]
    report = []
    failures = []
    for n in LEVELS:
        directory = run / f"load_{n}"
        path = directory / "result.jtl"
        try:
            with path.open(encoding="utf-8-sig", newline="") as stream:
                rows = list(csv.DictReader(stream))
            if not rows:
                raise ValueError("No samples")
            business = [r for r in rows if r["label"] in LABELS]
            if not business:
                raise ValueError("No business samples")
            peak = max(int(r["allThreads"]) for r in rows)
            login = [r for r in rows if r["label"] == "00_Login"]
            login_ok = len(login) == n and all(r["success"].lower() == "true" for r in login)
            start = min(int(r["timeStamp"]) for r in business)
            end = max(int(r["timeStamp"]) + int(r["elapsed"]) for r in business)
            span = max((end - start) / 1000, 0.001)
            if not (directory / "report" / "index.html").is_file():
                failures.append(f"{n} users: HTML report missing")
            if not login_ok:
                failures.append(f"{n} users: login count or success is invalid")
            for label in LABELS:
                samples = [r for r in business if r["label"] == label]
                count = len(samples)
                expected = n * ITERATIONS
                row = dict(Users=n, PeakThreads=peak, Transaction=label,
                           Samples=count, Expected=expected)
                if count:
                    times = [int(r["elapsed"]) for r in samples]
                    errors = sum(r["success"].lower() != "true" for r in samples)
                    error_pct = 100 * errors / count
                    p95 = percentile(times, .95)
                    row.update(AvgMs=round(sum(times) / count, 2), P95Ms=p95,
                               P99Ms=percentile(times, .99), Throughput=round(count / span, 2),
                               ErrorPercent=round(error_pct, 4))
                else:
                    p95 = error_pct = float("inf")
                if count != expected or peak < n or not login_ok:
                    row["Result"] = "INCOMPLETE"
                    failures.append(f"{n} users {label}: incomplete data")
                elif p95 <= 2000 and error_pct <= 1:
                    row["Result"] = "PASS"
                else:
                    row["Result"] = "FAIL"
                    if n == 100:
                        failures.append(f"100 users {label}: p95={p95}ms errors={error_pct:.4f}%")
                report.append(row)
                print(row)
        except (OSError, ValueError, KeyError, TypeError) as error:
            failures.append(f"{n} users: {error}")
    with (run / "summary.csv").open("w", encoding="utf-8", newline="") as stream:
        writer = csv.DictWriter(stream, fieldnames=FIELDS)
        writer.writeheader()
        writer.writerows(report)
    for error in failures:
        print(f"ERROR: {error}", file=sys.stderr)
    if failures:
        return 1
    print("Performance gate PASSED: 100-user SLA and evidence completeness at all levels.")
    return 0


if __name__ == "__main__":
    sys.exit(main(Path(sys.argv[1])))
