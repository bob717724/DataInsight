"""Reproduce the extension proof with JDK 17; no external Python packages."""
from pathlib import Path
import hashlib
import os
import shutil
import subprocess

ROOT = Path(__file__).resolve().parents[1]
BUILD = ROOT / "build" / "verification"


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def execute(args, label):
    proc = subprocess.run(args, cwd=ROOT, capture_output=True, text=True,
                          encoding="utf-8", timeout=30)
    output = label + "\n" + proc.stdout + proc.stderr
    if proc.returncode:
        raise RuntimeError(output)
    return output


def verify():
    # The generated build directory is dedicated to this verification only.
    if BUILD.exists():
        shutil.rmtree(BUILD)
    services = BUILD / "META-INF" / "services"
    services.mkdir(parents=True)
    jdk = Path(os.environ["JAVA_HOME"]) / "bin" if "JAVA_HOME" in os.environ else None
    javac = str(jdk / "javac") if jdk else "javac"
    java = str(jdk / "java") if jdk else "java"
    source = ROOT / "source" / "lab4"
    common = sorted(str(p) for p in source.glob("*.java")
                    if p.name != "DistributionAnalyzer.java")
    flags = [javac, "-encoding", "UTF-8", "-Xlint:all", "-d", str(BUILD)]
    base = execute(flags + common, "$ javac ... (基础类，不含 DistributionAnalyzer)")
    shutil.copyfile(ROOT / "config/analyzers-base.txt", services / "lab4.Analyzer")
    base += execute([java, "-cp", str(BUILD), "lab4.DataInsight"],
                    "$ java -cp build/verification lab4.DataInsight")
    assert "已加载分析器=3" in base and "等级分布 A=" not in base
    main_source = source / "DataInsight.java"
    main_class = BUILD / "lab4/DataInsight.class"
    source_before, class_before = digest(main_source), digest(main_class)

    full = execute(flags + ["-cp", str(BUILD), str(source / "DistributionAnalyzer.java")],
                   "$ javac ... DistributionAnalyzer.java (仅编译新增类)")
    shutil.copyfile(ROOT / "config/analyzers-full.txt", services / "lab4.Analyzer")
    full += execute([java, "-cp", str(BUILD), "lab4.DataInsight"],
                    "$ java -cp build/verification lab4.DataInsight")
    assert "已加载分析器=4" in full and "等级分布 A=2 B=1 C=1 D=1" in full
    assert source_before == digest(main_source)
    assert class_before == digest(main_class)
    proof = ("主程序源码 SHA-256（扩展前后相同）: " + source_before + "\n"
             "主程序字节码 SHA-256（扩展前后相同）: " + class_before + "\n"
             "[通过] 基础运行加载 3 个分析器；扩展运行加载 4 个分析器。\n"
             "[通过] 只编译新增类并更新服务配置，主程序源码和字节码均未改变。\n")
    checks = execute(flags + ["-cp", str(BUILD), str(ROOT / "evidence/AnalyzerChecks.java")],
                     "$ javac ... evidence/AnalyzerChecks.java")
    checks += execute([java, "-cp", str(BUILD), "lab4.AnalyzerChecks"],
                      "$ java -cp build/verification lab4.AnalyzerChecks")
    logs = {"base": base, "full": full, "checks": checks, "extension": proof}
    for name, output in logs.items():
        (ROOT / "evidence" / (name + "_output.txt")).write_text(
            output + "\nExit code: 0\n", encoding="utf-8")
    return logs


if __name__ == "__main__":
    result = verify()
    print(result["extension"] + result["checks"])
