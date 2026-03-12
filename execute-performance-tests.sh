#!/usr/bin/env bash
#
# Execute ESM2UI performance comparison tests.
#
# Usage:
#   ./execute-performance-tests.sh [options]
#
# Options:
#   --test TEST           Test to run: benchmark, external (default), rackinspect, correctness, all
#   --iterations N        Number of ZETA iterations per model (default: 3)
#   --models-dir PATH     Additional directory to discover models
#   --no-warmup           Disable warmup phase
#   --comparison-mode M   ModelComparator mode: STRICT (default), STRUCTURAL, LENIENT
#   -h, --help            Show this help
#

set -euo pipefail

TEST=external
ITERATIONS=3
WARMUP=true
COMPARISON_MODE=STRICT
MODELS_DIR=""

while [[ $# -gt 0 ]]; do
    case "$1" in
        --test)
            TEST="$2"
            shift 2
            ;;
        --iterations)
            ITERATIONS="$2"
            shift 2
            ;;
        --models-dir)
            MODELS_DIR="$2"
            shift 2
            ;;
        --no-warmup)
            WARMUP=false
            shift
            ;;
        --comparison-mode)
            COMPARISON_MODE="$2"
            shift 2
            ;;
        -h|--help)
            head -15 "$0" | tail -12
            exit 0
            ;;
        *)
            echo "Unknown option: $1"
            exit 1
            ;;
    esac
done

# Validate test selection
case "$TEST" in
    benchmark|external|rackinspect|correctness|all) ;;
    *)
        echo "Invalid test: $TEST (must be benchmark, external, rackinspect, correctness, or all)"
        exit 1
        ;;
esac

run_test() {
    local test_name="$1"
    local test_class="$2"
    local tag="${3:-performance}"

    echo "=== ESM2UI ${test_name} Tests ==="
    echo "  Test class:      $test_class"
    echo "  Tag:             $tag"
    echo "  Iterations:      $ITERATIONS"
    echo "  Warmup:          $WARMUP"
    echo "  Comparison mode: $COMPARISON_MODE"
    [ -n "$MODELS_DIR" ] && echo "  Models dir:      $MODELS_DIR"
    echo ""

    MVN_ARGS=(
        test
        -pl judo-tatami-esm2ui
        "-Dtest=$test_class"
        "-Djudo.test.zeta.iterations=$ITERATIONS"
        "-Djudo.test.warmup=$WARMUP"
        "-Djudo.test.comparison.mode=$COMPARISON_MODE"
        "-Dgroups=$tag"
        "-DexcludedGroups="
    )

    if [ -n "$MODELS_DIR" ]; then
        MVN_ARGS+=("-Djudo.test.discovery.basedir=$MODELS_DIR")
    fi

    ./mvnw "${MVN_ARGS[@]}"

    local results_file="judo-tatami-esm2ui/target/comparison-results.json"
    if [ -f "$results_file" ]; then
        echo ""
        echo "Results written to: $results_file"
    fi
}

case "$TEST" in
    benchmark)
        run_test "Benchmark" "Esm2UiBenchmarkTest"
        ;;
    external)
        run_test "External Model" "Esm2UiExternalModelTest"
        ;;
    rackinspect)
        run_test "RackInspect" "RackInspectBenchmarkTest"
        ;;
    correctness)
        run_test "Correctness (tatami-tests discovery)" "Esm2UiCorrectnessTest" "external"
        ;;
    all)
        run_test "Benchmark" "Esm2UiBenchmarkTest"
        echo ""
        echo "================================================================"
        echo ""
        run_test "External Model" "Esm2UiExternalModelTest"
        echo ""
        echo "================================================================"
        echo ""
        run_test "RackInspect" "RackInspectBenchmarkTest"
        echo ""
        echo "================================================================"
        echo ""
        run_test "Correctness (tatami-tests discovery)" "Esm2UiCorrectnessTest" "external"
        ;;
esac
