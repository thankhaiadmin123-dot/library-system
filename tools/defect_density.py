#!/usr/bin/env python3
"""Defect density theo module = số lỗi / KLOC (mã nguồn production của module).
Đầu vào: docs/defects/defects.csv (cột: ID,Module,Mô tả,Mức độ,Ưu tiên,Trạng thái,Commit sửa,Test case,Ngày tạo,Ngày đóng)."""
import csv, os, sys
ROOT = os.path.join(os.path.dirname(__file__), "..")
SRC = os.path.join(ROOT, "backend/src/main/java/vn/edu/ictu/library")
MODULES = {"auth": ["service/AuthService.java", "controller/AuthController.java", "security"],
           "book": ["service/BookService.java", "controller/BookController.java", "entity/Book.java", "repository/BookRepository.java"],
           "loan": ["service/LoanService.java", "controller/LoanController.java", "entity/Loan.java", "repository/LoanRepository.java"],
           "user": ["service/UserService.java", "controller/UserController.java", "entity/User.java", "repository/UserRepository.java"]}

def loc(path):
    p = os.path.join(SRC, path); files = []
    if os.path.isdir(p):
        files = [os.path.join(p, f) for f in os.listdir(p) if f.endswith(".java")]
    elif os.path.exists(p):
        files = [p]
    n = 0
    for f in files:
        with open(f, encoding="utf-8") as fh:
            n += sum(1 for l in fh if l.strip() and not l.strip().startswith(("//", "*", "/*", "import ", "package ")))
    return n

defects = {}
path = os.path.join(ROOT, "docs/defects/defects.csv")
if os.path.exists(path):
    with open(path, encoding="utf-8-sig") as f:
        for r in csv.DictReader(f):
            defects[r["Module"]] = defects.get(r["Module"], 0) + 1
print("| Module | LOC | Số lỗi | Defect density (lỗi/KLOC) |\n|---|---|---|---|")
for mod, parts in MODULES.items():
    k = sum(loc(p) for p in parts) / 1000
    d = defects.get(mod, 0)
    print(f"| {mod} | {int(k*1000)} | {d} | {d/k:.2f} |")
