#!/usr/bin/env python3
"""Compile and run the unit tests of every module. Unchanged modules reuse their last result."""
from pathlib import Path
import argparse
import subprocess
import sys
import time
import xml.etree.ElementTree as ElementTree
import test_classpaths

ROOT = Path(__file__).resolve().parents[1]
RESULTS = ROOT / 'tests/build/out/test-results'
PYTHON_TESTS = ['tools/tests', 'modules/building/scripts']


def java_suites():
    return [test_classpaths.suite_name(directory) for directory in test_classpaths.tested_modules()]


def run_java(suites, pattern, rerun):
    if not test_classpaths.current():
        print('Build inputs changed. Refreshing the test classpaths once, about a minute.', flush=True)
        test_classpaths.refresh()
    options = ['-Ptests=' + pattern] if pattern else []
    options += ['-Prerun'] if rerun else []
    command = ['bash', './gradlew', '-p', 'tests', '--offline', '--console=plain', '-q', '--continue', *options, *suites]
    return subprocess.run(command, cwd=ROOT).returncode == 0


def count(suites, pattern):
    """A suite that ran nothing is a broken run, not a pass."""
    total = 0
    for suite in suites:
        reports = [ElementTree.parse(path).getroot() for path in (RESULTS / suite).glob('*.xml')]
        ran = sum(int(report.get('tests')) - int(report.get('skipped')) for report in reports)
        if not ran and not pattern:
            raise SystemExit(f'No tests ran in {suite}')
        total += ran
    if not total:
        raise SystemExit(f'No tests match {pattern}')
    return total


def run(suites=(), pattern=None, rerun=False):
    started = time.monotonic()
    java = [name for name in java_suites() if name in suites or not suites]
    python = [] if suites and 'python' not in suites or pattern else PYTHON_TESTS
    scripts = [subprocess.Popen([sys.executable, '-m', 'unittest', 'discover', '-q', '-s', folder], cwd=ROOT,
                                stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True) for folder in python]
    passed = run_java(java, pattern, rerun) if java else True
    for script in scripts:
        output, _ = script.communicate()
        if script.returncode:
            passed = False
            print(output)
    if not passed:
        raise SystemExit('Tests failed')
    summary = f'{count(java, pattern)} Java tests passed' if java else 'Passed'
    print(f'{summary}{" with the Python tests" if java and python else ""} in {time.monotonic() - started:.1f}s', flush=True)


def main():
    names = [*java_suites(), 'python']
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('suites', nargs='*', metavar='suite', help='default: all of ' + ', '.join(names))
    parser.add_argument('--tests', metavar='PATTERN', help="only matching Java tests, such as '*Map*'")
    parser.add_argument('--rerun', action='store_true', help='run unchanged modules again')
    args = parser.parse_args()
    unknown = set(args.suites) - set(names)
    if unknown:
        parser.error('unknown suite ' + ', '.join(sorted(unknown)))
    if args.tests and 'python' in args.suites:
        parser.error('--tests only filters Java tests')
    run(args.suites, args.tests, args.rerun)


if __name__ == '__main__':
    main()
