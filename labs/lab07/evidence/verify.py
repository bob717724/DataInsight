"""Compile and execute all four lab 7 tasks; preserve the actual stdout."""
from pathlib import Path
import os
import subprocess

ROOT = Path(__file__).resolve().parents[1]


def verify():
    build = ROOT / "build/verification"
    build.mkdir(parents=True, exist_ok=True)
    jdk = Path(os.environ["JAVA_HOME"]) / "bin" if "JAVA_HOME" in os.environ else None
    javac = str(jdk / "javac") if jdk else "javac"
    java = str(jdk / "java") if jdk else "java"
    source = sorted(str(p) for p in (ROOT / "source/lab7").glob("*.java"))
    compile_result = subprocess.run(
        [javac, "-encoding", "UTF-8", "-Xlint:all", "-d", str(build), *source],
        cwd=ROOT, capture_output=True, text=True, encoding="utf-8", timeout=30)
    if compile_result.returncode:
        raise RuntimeError(compile_result.stdout + compile_result.stderr)
    logs = {}
    for suite, main in {"files": "FileAnalysisDemo", "race": "RaceDemo",
                        "safe": "SafeCounterDemo", "pool": "PoolStat"}.items():
        result = subprocess.run([java, "-cp", str(build), "lab7." + main],
                                cwd=ROOT, capture_output=True, text=True,
                                encoding="utf-8", timeout=40)
        if result.returncode:
            raise RuntimeError(result.stdout + result.stderr)
        logs[suite] = ("$ javac -encoding UTF-8 -Xlint:all -d build/verification source/lab7/*.java\n"
                       + "$ java -cp build/verification lab7." + main + "\n"
                       + compile_result.stdout + compile_result.stderr + result.stdout + result.stderr)
        (ROOT / "evidence" / (suite + "_output.txt")).write_text(
            logs[suite] + "\nExit code: 0\n", encoding="utf-8")
    return logs


if __name__ == "__main__":
    for name, output in verify().items():
        print("=== " + name + " ===\n" + output)
