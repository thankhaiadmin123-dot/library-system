#!/usr/bin/env python3
"""Confirmed functional defects / KLOC of explicitly mapped production modules."""
import csv
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / "backend/src/main/java/vn/edu/ictu/library"
MODULES = {
    "auth": ["service/AuthService.java", "controller/AuthController.java", "security"],
    "book": ["service/BookService.java", "service/CoverService.java",
             "controller/BookController.java", "entity/Book.java", "entity/BookCover.java",
             "repository/BookRepository.java", "repository/BookCoverRepository.java"],
    "loan": ["service/LoanService.java", "controller/LoanController.java", "entity/Loan.java",
             "entity/LoanStatus.java", "repository/LoanRepository.java"],
    "user": ["service/UserService.java", "controller/UserController.java", "entity/User.java",
             "entity/Role.java", "repository/UserRepository.java"],
}

def count_loc(path):
    if not path.exists():
        raise FileNotFoundError(path)
    files = sorted(path.rglob("*.java")) if path.is_dir() else [path]
    return sum(
        sum(1 for line in p.read_text(encoding="utf-8-sig").splitlines()
            if line.strip() and not line.strip().startswith(("//", "*", "/*", "import ", "package ")))
        for p in files
    )

def main():
    with (ROOT / "docs/defects/defects.csv").open(encoding="utf-8-sig", newline="") as f:
        reader = csv.DictReader(f)
        required = {"ID", "Module", "Tính mật độ lỗi"}
        if not required.issubset(reader.fieldnames or []):
            raise ValueError("Missing required CSV columns")
        rows = list(reader)
    if len({r["ID"] for r in rows}) != len(rows):
        raise ValueError("Duplicate issue ID")
    counts = {m: 0 for m in MODULES}
    for row in rows:
        flag = row["Tính mật độ lỗi"].strip()
        if flag not in ("Có", "Không"):
            raise ValueError("Invalid classification in " + row["ID"])
        if flag == "Có":
            if row["Module"] not in counts:
                raise ValueError("Unmapped module in " + row["ID"])
            counts[row["Module"]] += 1

    print("| Module | LOC | Defects | Defects/KLOC |")
    print("|---|---:|---:|---:|")
    total_loc = total_defects = 0
    for module, parts in MODULES.items():
        loc = sum(count_loc(SRC / part) for part in parts)
        if loc <= 0:
            raise ValueError("No LOC for " + module)
        defects = counts[module]
        print(f"| {module} | {loc} | {defects} | {defects * 1000 / loc:.2f} |")
        total_loc += loc
        total_defects += defects
    print(f"| Total mapped scope | {total_loc} | {total_defects} | {total_defects * 1000 / total_loc:.2f} |")
    print()
    print("Scope: selected backend production modules only; shared code excluded.")
    print("Counts: recorded confirmed functional defects, open and closed; not all possible defects.")
    print("Excluded: CI/CD, static-analysis findings, security reviews and unverified advisories.")

if __name__ == "__main__":
    main()
