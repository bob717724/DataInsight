"""Compile and run all lab 5 demonstrations using JDK 17."""
from pathlib import Path
import os
import subprocess

ROOT = Path(__file__).resolve().parents[1]


def verify():
    build = ROOT / "build" / "verification"
    build.mkdir(parents=True, exist_ok=True)
    jdk = Path(os.environ["JAVA_HOME"]) / "bin" if "JAVA_HOME" in os.environ else None
    javac = str(jdk / "javac") if jdk else "javac"
    java = str(jdk / "java") if jdk else "java"
    sources = sorted(str(p) for p in (ROOT / "source/lab5").glob("*.java"))
    command = [javac, "-encoding", "UTF-8", "-Xlint:all", "-d", str(build),
               *sources, str(ROOT / "evidence/LoaderChecks.java")]
    compiled = subprocess.run(command, cwd=ROOT, capture_output=True,
                              text=True, encoding="utf-8", timeout=30)
    if compiled.returncode:
        raise RuntimeError(compiled.stdout + compiled.stderr)
    logs = {}
    for suite, args in {
        "exceptions": ["lab5.ExceptionDemo"],
        "sample": ["lab5.RobustLoader"],
        "extended": ["lab5.RobustLoader", "extended"],
        "checks": ["lab5.LoaderChecks"],
    }.items():
        result = subprocess.run([java, "-cp", str(build), *args], cwd=ROOT,
                                capture_output=True, text=True, encoding="utf-8", timeout=30)
        if result.returncode:
            raise RuntimeError(result.stdout + result.stderr)
        logs[suite] = ("$ javac -encoding UTF-8 -Xlint:all -d build/verification source/lab5/*.java"
                       " evidence/LoaderChecks.java\n"
                       "$ java -cp build/verification " + " ".join(args) + "\n"
                       + compiled.stdout + compiled.stderr + result.stdout + result.stderr)
        (ROOT / "evidence" / (suite + "_output.txt")).write_text(
            logs[suite] + "\nExit code: 0\n", encoding="utf-8")
    return logs


if __name__ == "__main__":
    print(verify()["checks"])
