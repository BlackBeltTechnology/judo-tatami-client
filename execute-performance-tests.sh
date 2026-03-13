#!/usr/bin/env bash
#
# Execute ESM2UI performance comparison tests.
#
# Usage:
#   ./execute-performance-tests.sh [options]
#
# Options:
#   --test TEST           Test to run: default (tatami-tests + rackinspect), benchmark, external,
#                         rackinspect, correctness, all
#   --iterations N        Number of ZETA iterations per model (default: 3)
#   --models-dir PATH     Additional directory to discover models
#   --no-warmup           Disable warmup phase
#   --comparison-mode M   ModelComparator mode: STRICT (default), STRUCTURAL, LENIENT
#   --no-profiler         Disable JVM profiling (profiling is ON by default)
#   --profiler-event E    async-profiler event: cpu (default), wall, alloc, lock
#                         Use wall on macOS without SIP disabled (no kernel access needed)
#   -h, --help            Show this help
#

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

TEST=default
ITERATIONS=3
WARMUP=true
COMPARISON_MODE=STRICT
MODELS_DIR=""
PROFILER_ENABLED=true
# Default to wall-clock on macOS (cpu mode requires SIP disabled); override with --profiler-event
if [[ "$(uname)" == "Darwin" ]]; then
    PROFILER_EVENT=wall
else
    PROFILER_EVENT=cpu
fi

# Accumulated result files for final summary
RESULT_FILES=()
RUN_NAMES=()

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
        --no-profiler)
            PROFILER_ENABLED=false
            shift
            ;;
        --profiler-event)
            PROFILER_EVENT="$2"
            shift 2
            ;;
        -h|--help)
            head -20 "$0" | tail -17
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
    default|benchmark|external|rackinspect|correctness|all) ;;
    *)
        echo "Invalid test: $TEST (must be default, benchmark, external, rackinspect, correctness, or all)"
        exit 1
        ;;
esac

# Auto-detect tatami-tests models directory
TATAMI_TESTS_DIR=""
CANDIDATE="${SCRIPT_DIR}/../judo-tatami-tests/models"
if [[ -d "$CANDIDATE" ]]; then
    TATAMI_TESTS_DIR="$(cd "$CANDIDATE" && pwd)"
fi

run_test() {
    local test_name="$1"
    local test_class="$2"
    local tag="${3:-performance}"
    local extra_basedir="${4:-}"

    echo "=== ESM2UI ${test_name} Tests ==="
    echo "  Test class:      $test_class"
    echo "  Tag:             $tag"
    echo "  Iterations:      $ITERATIONS"
    echo "  Warmup:          $WARMUP"
    echo "  Comparison mode: $COMPARISON_MODE"
    echo "  JVM profiling:   $PROFILER_ENABLED"
    [ -n "$extra_basedir" ] && echo "  Models dir:      $extra_basedir"
    [ -n "$MODELS_DIR" ] && echo "  Extra dir:       $MODELS_DIR"
    echo ""

    MVN_ARGS=(
        test
        -pl judo-tatami-esm2ui
        "-Dtest=$test_class"
        "-Djudo.test.zeta.iterations=$ITERATIONS"
        "-Djudo.test.warmup=$WARMUP"
        "-Djudo.test.comparison.mode=$COMPARISON_MODE"
        "-Djudo.test.profiler.enabled=${PROFILER_ENABLED}"
        "-Djudo.test.profiler.event=${PROFILER_EVENT}"
        "-Djudo.test.profiler.format=collapsed"
        "-Djudo.test.profiler.thresholdMs=0"
        "-Dgroups=$tag"
        "-DexcludedGroups="
    )

    local effective_basedir="${extra_basedir:-${MODELS_DIR}}"
    if [ -n "$effective_basedir" ]; then
        MVN_ARGS+=("-Djudo.test.discovery.basedir=$effective_basedir")
    fi

    ./mvnw "${MVN_ARGS[@]}"

    # Save results file with unique name per run
    local results_src="${SCRIPT_DIR}/judo-tatami-esm2ui/target/comparison-results.json"
    local results_dst="${SCRIPT_DIR}/judo-tatami-esm2ui/target/comparison-results-${test_class}.json"
    if [ -f "$results_src" ]; then
        cp "$results_src" "$results_dst"
        RESULT_FILES+=("$results_dst")
        RUN_NAMES+=("$test_name")
        echo ""
        echo "Results written to: $results_dst"
    fi

    if [[ "${PROFILER_ENABLED}" == true ]]; then
        local profiler_dir="${SCRIPT_DIR}/judo-tatami-esm2ui/target/profiler-output"
        if [[ -d "$profiler_dir" ]] && compgen -G "${profiler_dir}/*.txt" > /dev/null 2>&1; then
            # Directory exists and has output — profiler worked
            local txt_count
            txt_count=$(find "$profiler_dir" -name "*.txt" | wc -l | tr -d ' ')
            echo "[INFO] Profiler: ${txt_count} file(s) in ${profiler_dir}"
        elif [[ ! -d "$profiler_dir" ]]; then
            # Directory never created — no test executed (all skipped) or profiler never initialized
            echo "[INFO] Profiler: no output (tests may have been skipped — model file not found?)"
        else
            # Directory exists but empty — tests ran but profiler produced no samples
            echo "[WARN] Profiler (${PROFILER_EVENT} mode) ran but produced no .txt output"
            if [[ "$(uname)" == "Darwin" ]]; then
                if [[ "$PROFILER_EVENT" == "cpu" ]]; then
                    echo "[WARN] macOS + cpu mode requires SIP to be partially disabled."
                    echo "[WARN]   To disable: boot to Recovery Mode → Terminal → csrutil enable --without-debug"
                    echo "[WARN]   To check:   csrutil status"
                    echo "[WARN]   Switch to wall-clock mode: --profiler-event wall"
                else
                    echo "[WARN] Unexpected: wall mode should work without SIP on macOS."
                    echo "[WARN]   Check async-profiler initialization logs in the test output."
                fi
            else
                echo "[WARN] Linux: echo 1 | sudo tee /proc/sys/kernel/perf_event_paranoid"
                echo "[WARN] Or skip profiling entirely: --no-profiler"
            fi
        fi
    fi
}

# ================================================================
# SUMMARY PRINTING
# ================================================================

print_summary() {
    if [[ ${#RESULT_FILES[@]} -eq 0 ]]; then
        return
    fi

    echo ""
    echo "════════════════════════════════════════════════════════════════════"
    echo " ESM2UI PERFORMANCE SUMMARY"
    echo "════════════════════════════════════════════════════════════════════"
    printf " %-28s │ %8s │ %8s │ %8s │ %s\n" \
        "Model" "ETL(ms)" "ZETA(ms)" "Speedup" "Comparison"
    echo " ────────────────────────────┼──────────┼──────────┼──────────┼────────────"

    local grand_etl=0
    local grand_zeta=0
    local grand_pass=0
    local grand_total=0

    for json_file in "${RESULT_FILES[@]}"; do
        if [[ ! -f "$json_file" ]]; then
            continue
        fi

        # Parse per-model results array from JSON using awk
        # Each result: model, etlTimeMs, zetaTimeMs, speedup, comparisonResult
        while IFS='|' read -r model etl_ms zeta_ms speedup comparison; do
            [[ -z "$model" ]] && continue
            local speedup_fmt="${speedup}x"
            printf " %-28s │ %8s │ %8s │ %8s │ %s\n" \
                "$model" "$etl_ms" "$zeta_ms" "$speedup_fmt" "$comparison"

            etl_ms="${etl_ms:-0}"
            zeta_ms="${zeta_ms:-0}"
            grand_etl=$((grand_etl + etl_ms))
            grand_zeta=$((grand_zeta + zeta_ms))
            grand_total=$((grand_total + 1))
            if [[ "$comparison" == "EQUIVALENT" || "$comparison" == "PASS" ]]; then
                grand_pass=$((grand_pass + 1))
            fi
        done < <(awk '
            /"model":/     { gsub(/[", ]/, "", $2); model=$2 }
            /"etlTimeMs":/ { gsub(/[^0-9]/, "", $2); etl=$2 }
            /"zetaTimeMs":/ { gsub(/[^0-9]/, "", $2); zeta=$2 }
            /"speedup":/   { gsub(/[^0-9.]/, "", $2); speedup=$2 }
            /"comparisonResult":/ { gsub(/[", ]/, "", $2); comp=$2; print model "|" etl "|" zeta "|" speedup "|" comp; model=""; etl=""; zeta=""; speedup=""; comp="" }
        ' "$json_file")
    done

    # TOTAL row
    echo " ────────────────────────────┼──────────┼──────────┼──────────┼────────────"
    local avg_speedup="N/A"
    if [[ $grand_zeta -gt 0 ]]; then
        avg_speedup=$(awk "BEGIN { printf \"%.2fx\", ${grand_etl}/${grand_zeta} }")
    fi
    printf " %-28s │ %8s │ %8s │ %8s │ %d/%d PASS\n" \
        "TOTAL" "$grand_etl" "$grand_zeta" "$avg_speedup" "$grand_pass" "$grand_total"
    echo "════════════════════════════════════════════════════════════════════"

    print_hotspot_analysis
}

print_hotspot_analysis() {
    echo ""
    echo "════════════════════════════════════════════════════════════════════"
    echo " CPU HOTSPOT ANALYSIS (JUDO/Zeta packages)"
    echo "════════════════════════════════════════════════════════════════════"

    local profiler_dir="${SCRIPT_DIR}/judo-tatami-esm2ui/target/profiler-output"
    local all_txt_files=()
    if [[ -d "$profiler_dir" ]]; then
        while IFS= read -r -d '' f; do
            all_txt_files+=("$f")
        done < <(find "$profiler_dir" -name "*.txt" -print0 2>/dev/null)
    fi

    if [[ ${#all_txt_files[@]} -eq 0 ]]; then
        echo " [INFO] No profiler output found — profiling may have failed silently"
        if [[ "$(uname)" == "Darwin" ]]; then
            echo " [INFO] macOS wall mode should work without SIP; try --profiler-event cpu"
            echo " [INFO] for higher fidelity after: csrutil enable --without-debug (Recovery Mode)"
        else
            echo " [INFO] Linux: echo 1 | sudo tee /proc/sys/kernel/perf_event_paranoid"
        fi
        echo "════════════════════════════════════════════════════════════════════"
        return
    fi

    echo " Analyzing ${#all_txt_files[@]} profile file(s)..."
    echo ""

    local hotspot_data
    hotspot_data=$(
        cat "${all_txt_files[@]}" | \
        awk '
            NF >= 2 {
                n = split($1, stack, ";")
                leaf = stack[n]
                count = $NF + 0
                if (count > 0) {
                    samples[leaf] += count
                    total += count
                }
            }
            END {
                for (m in samples) {
                    pct = (total > 0) ? (samples[m] * 100.0 / total) : 0
                    printf "%.2f\t%s\t%d\n", pct, m, samples[m]
                }
            }
        ' | \
        grep -E "(hu\.blackbelt|judo)" | \
        sort -rn | \
        head -20
    )

    if [[ -z "$hotspot_data" ]]; then
        echo " [INFO] No JUDO/Zeta methods found in profiler output"
        echo "════════════════════════════════════════════════════════════════════"
        return
    fi

    printf " %-4s │ %-60s │ %6s │ %9s\n" "Rank" "Method" "CPU%" "Samples"
    echo " ─────┼──────────────────────────────────────────────────────────────┼────────┼───────────"

    local rank=0
    local high_items=()
    local medium_items=()

    while IFS=$'\t' read -r pct method samples; do
        rank=$((rank + 1))
        local short_method="${method:0:60}"
        if [[ ${#method} -gt 60 ]]; then
            short_method="${method:0:57}..."
        fi
        printf " %-4d │ %-60s │ %6.2f │ %9d\n" "$rank" "$short_method" "$pct" "$samples"
        local pct_int
        pct_int=$(echo "$pct" | awk '{printf "%d", $1}')
        if [[ $pct_int -ge 15 ]]; then
            high_items+=("HIGH   | ${pct}% | ${method}")
        elif [[ $pct_int -ge 5 ]]; then
            medium_items+=("MEDIUM | ${pct}% | ${method}")
        fi
    done <<< "$hotspot_data"

    echo "════════════════════════════════════════════════════════════════════"

    if [[ ${#high_items[@]} -gt 0 || ${#medium_items[@]} -gt 0 ]]; then
        echo ""
        echo "════════════════════════════════════════════════════════════════════"
        echo " OPTIMIZATION CANDIDATES"
        echo "════════════════════════════════════════════════════════════════════"
        printf " %-8s │ %6s │ %s\n" "Priority" "CPU%" "Method"
        echo " ─────────┼────────┼────────────────────────────────────────────────"
        for item in "${high_items[@]}"; do
            IFS='|' read -r priority pct_label method_label <<< "$item"
            printf " %-8s │ %6s │ %s\n" "$(echo "$priority" | xargs)" "$(echo "$pct_label" | xargs)" "$(echo "$method_label" | xargs)"
        done
        for item in "${medium_items[@]}"; do
            IFS='|' read -r priority pct_label method_label <<< "$item"
            printf " %-8s │ %6s │ %s\n" "$(echo "$priority" | xargs)" "$(echo "$pct_label" | xargs)" "$(echo "$method_label" | xargs)"
        done
        echo "════════════════════════════════════════════════════════════════════"
        echo " Priority guide: HIGH ≥15% CPU  |  MEDIUM ≥5% CPU  |  LOW ≥1% CPU"
        echo "════════════════════════════════════════════════════════════════════"
    fi

    echo ""
    echo " Profile files written to:"
    for f in "${all_txt_files[@]}"; do
        echo "   ${f}"
    done
}

# ================================================================
# TEST DISPATCH
# ================================================================

case "$TEST" in
    default)
        if [[ -n "$TATAMI_TESTS_DIR" ]]; then
            run_test "Correctness (tatami-tests)" "Esm2UiCorrectnessTest" "external" "$TATAMI_TESTS_DIR"
        else
            echo "[WARN] tatami-tests models not found at ${SCRIPT_DIR}/../judo-tatami-tests/models"
            echo "[WARN] Skipping correctness test — use --models-dir to specify manually"
        fi
        echo ""
        echo "================================================================"
        echo ""
        run_test "RackInspect" "RackInspectBenchmarkTest"
        ;;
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
        local_basedir="${MODELS_DIR:-${TATAMI_TESTS_DIR}}"
        if [[ -z "$local_basedir" ]]; then
            echo "ERROR: No models directory found. Use --models-dir to specify."
            exit 1
        fi
        run_test "Correctness (tatami-tests)" "Esm2UiCorrectnessTest" "external" "$local_basedir"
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
        local_basedir="${MODELS_DIR:-${TATAMI_TESTS_DIR}}"
        if [[ -n "$local_basedir" ]]; then
            run_test "Correctness (tatami-tests)" "Esm2UiCorrectnessTest" "external" "$local_basedir"
        else
            echo "[WARN] tatami-tests models not found — skipping correctness test"
        fi
        ;;
esac

print_summary
