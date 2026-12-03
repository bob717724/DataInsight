#!/usr/bin/env python3
"""在专用实验库中运行完整验证；凭据只存在于子进程环境中。"""
import argparse
import json
import os
from pathlib import Path
import subprocess


def run_suite(project, environment, output, reset=False):
    if not reset:
        raise ValueError("完整验证会清空两张演示表，必须显式指定 --reset")
    output.mkdir(parents=True, exist_ok=True)
    logs = {}
    for mode in ("reset", "demo", "network", "security", "query", "check"):
        result = subprocess.run(["sh", "run.sh", mode], cwd=project,
                                env=environment, text=True, capture_output=True, timeout=40)
        text = "$ sh run.sh " + mode + "\n" + result.stdout + result.stderr
        text += "\nExit code: " + str(result.returncode) + "\n"
        (output / (mode + "_output.txt")).write_text(text, encoding="utf-8")
        logs[mode] = text
        if result.returncode != 0:
            raise RuntimeError("验证失败：" + mode + "；检查对应日志")
    return logs


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--connection", type=Path,
                        help="可选外部私有 JSON：DB_URL/DB_USER/DB_PASSWORD；不可放入提交包")
    parser.add_argument("--output", type=Path, default=Path(__file__).resolve().parent)
    parser.add_argument("--reset", action="store_true",
                        help="确认只对指定专用实验库初始化/清空 score_record 和 tx_probe")
    args = parser.parse_args()
    environment = os.environ.copy()
    if args.connection:
        connection = json.loads(args.connection.read_text(encoding="utf-8"))
        for name in ("DB_URL", "DB_USER", "DB_PASSWORD"):
            environment[name] = connection[name]
    project = Path(__file__).resolve().parents[1]
    logs = run_suite(project, environment, args.output, args.reset)
    for mode, text in logs.items():
        print(text)
    print("完整验证通过：整合流程、三个并发客户端、JDBC 查询、注入对比、事务对比、模型测试。")


if __name__ == "__main__":
    main()
