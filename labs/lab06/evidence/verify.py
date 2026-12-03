"""Compile and run lab 6. Needs JDK 17 and Python 3 only."""
from pathlib import Path
import os
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[1]

def verify():
    jdk = Path(os.environ["JAVA_HOME"]) / "bin" if "JAVA_HOME" in os.environ else None
    javac = str(jdk / "javac") if jdk else "javac"
    java = str(jdk / "java") if jdk else "java"
    logs = {}
    with tempfile.TemporaryDirectory(prefix="lab6-check-") as build:
        sources = sorted(str(p) for p in (ROOT / "source/lab6").glob("*.java"))
        command = [javac, "-encoding", "UTF-8", "-Xlint:all", "-d", build,
                   *sources, str(ROOT / "evidence/CollectionChecks.java")]
        compiled = subprocess.run(command, cwd=ROOT, capture_output=True,
                                  text=True, encoding="utf-8", timeout=30)
        if compiled.returncode:
            raise RuntimeError(compiled.stdout + compiled.stderr)
        for suite, args in {
            "csv": ["lab6.GroupAgg", "csv"],
            "aggregate": ["lab6.GroupAgg", "aggregate"],
            "checks": ["lab6.CollectionChecks"],
        }.items():
            result = subprocess.run([java, "-cp", build, *args], cwd=ROOT,
                                    capture_output=True, text=True,
                                    encoding="utf-8", timeout=30)
            if result.returncode:
                raise RuntimeError(result.stdout + result.stderr)
            logs[suite] = ("$ javac -encoding UTF-8 -Xlint:all -d <临时目录> "
                           "source/lab6/*.java evidence/CollectionChecks.java\n"
                           "$ java -cp <临时目录> " + " ".join(args) + "\n"
                           + compiled.stdout + compiled.stderr + result.stdout + result.stderr)
            (ROOT / "evidence" / (suite + "_output.txt")).write_text(
                logs[suite] + "\nExit code: 0\n", encoding="utf-8")
    return logs

if __name__ == "__main__":
    for suite, log in verify().items():
        print(log)
