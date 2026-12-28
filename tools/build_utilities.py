#!/usr/bin/env python3
"""Compile the in-house utility modules against the pinned platform API."""
import argparse
import loom
from prepare_platform import main as prepare_platform


def main():
    folders = {name: directory for directory, name in loom.utilities().items()}
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('modules', nargs='*', metavar='module', help='default: all of ' + ', '.join(folders))
    parser.add_argument('--offline', action='store_true', help='Use cached Gradle dependencies')
    args = parser.parse_args()
    unknown = set(args.modules) - set(folders)
    if unknown:
        parser.error('unknown module ' + ', '.join(sorted(unknown)))
    prepare_platform()
    for name in args.modules or folders:
        loom.run(folders[name], *loom.package(folders[name]), offline=args.offline)


if __name__ == '__main__':
    main()
