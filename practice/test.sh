#!/usr/bin/env bash
# Run the self-check tests for practice problems.
#   ./test.sh designcar    one problem
#   ./test.sh              every problem that has tests
set -u
cd "$(dirname "$0")"

if [ $# -gt 0 ]; then
    problems=("$@")
else
    problems=()
    for dir in */code; do
        compgen -G "$dir/*Test.java" > /dev/null && problems+=("${dir%/code}")
    done
fi

status=0
for p in "${problems[@]}"; do
    p="${p%/}"
    if [ ! -d "$p/code" ]; then
        echo "No such problem: $p (expected a folder $p/code/)"
        status=1; continue
    fi

    # Pasted starter code has no package line, and javac's error for that is confusing.
    missing=0
    for f in "$p"/code/*.java; do
        if ! grep -q "^package $p\.code;" "$f"; then
            echo "$f is missing its first line:  package $p.code;"
            missing=1
        fi
    done
    if [ $missing -ne 0 ]; then
        echo "Add it back above the starter code, then run the tests again."
        status=1; continue
    fi

    rm -rf "out/$p"
    if ! javac -d out testkit/*.java "$p"/code/*.java; then
        echo "Compilation failed for $p."
        status=1; continue
    fi

    for t in "$p"/code/*Test.java; do
        java -cp out "$p.code.$(basename "$t" .java)" || status=1
    done
done
exit $status
