#!/usr/bin/env bash
# M0-6a / G6 基线生产者：由 Compose 编译器真实输出生成 baseline.json。
# 仅在 G6 因已知不稳定参数增长拦下时由 PR 作者运行；CI 不得自动调用。
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
GRADLE_BIN="${GRADLE_BIN:-/Users/chenweilun/.gradle/wrapper/dists/gradle-8.14.5-bin/690y85m0j9nfaub7xoiayko8a/gradle-8.14.5/bin/gradle}"
export GRADLE_USER_HOME="${GRADLE_USER_HOME:-$ROOT/.gradle-t6-home}"
METRICS="$ROOT/wisdom-ui/build/compose-metrics"

cd "$ROOT"
"$GRADLE_BIN" -I tools/compose-metrics.init.gradle --rerun-tasks :wisdom-ui:compileReleaseKotlin
# AGP 会按 variant 建子目录；把编译器原始产物摊平到 G6 约定目录。
python3 - "$METRICS" <<'PY'
import glob, os, shutil, sys
metrics_dir = sys.argv[1]
source = os.path.join(os.path.dirname(metrics_dir), "compose-metrics-merged-input")
for path in glob.glob(os.path.join(source, "**", "*-module.json"), recursive=True):
    target = os.path.join(metrics_dir, os.path.basename(path))
    shutil.copyfile(path, target)
PY
python3 - "$METRICS" <<'PY'
import glob
import json
import os
import sys

metrics_dir = sys.argv[1]
files = sorted(glob.glob(os.path.join(metrics_dir, "*-module.json")))
if not files:
    print("[baseline][FAIL] Compose 编译器未产出 *-module.json", file=sys.stderr)
    sys.exit(1)
total = 0
for path in files:
    with open(path, encoding="utf-8") as f:
        data = json.load(f)
    if int(data.get("inferredUnstableClasses", 0)) != 0:
        print(f"[baseline][FAIL] {path}: inferredUnstableClasses != 0", file=sys.stderr)
        sys.exit(1)
    known = data.get("knownUnstableArguments", {})
    total += sum(int(v) for v in known.values()) if isinstance(known, dict) else int(known)
baseline = {"knownUnstableArguments": {"total": total}}
target = os.path.join(metrics_dir, "baseline.json")
with open(target, "w", encoding="utf-8") as f:
    json.dump(baseline, f, ensure_ascii=False, indent=2)
    f.write("\n")
print(f"[baseline] PASS: {len(files)} 个模块，knownUnstableArguments.total={total} -> {target}")
PY
