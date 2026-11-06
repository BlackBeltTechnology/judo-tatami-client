#!/usr/bin/env bash
#
# Execute ESM2UI performance comparison tests.
#
# Usage:
#   ./execute-performance-tests.sh [options]
#
# Options:
#   --test TEST           Test to run: default (tatami-tests correctness), benchmark, external,
#                         correctness, all
#   --iterations N        Number of ZETA iterations per model (default: 3)
#   --models-dir PATH     Additional directory to discover models
#   --no-warmup           Disable warmup phase
#   --comparison-mode M   ModelComparator mode: STRICT (default), STRUCTURAL, LENIENT
#   --xmi-ids             Enable exact XMI ID comparison between ETL and ZETA output
#   --metrics             Enable ZETA transformation metrics report (OFF by default)
#   --profiler            Enable JVM profiling and hotspot analysis (OFF by default)
#   -h, --help            Show this help
#

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

TEST=default
ITERATIONS=3
WARMUP=true
COMPARISON_MODE=STRICT
MODELS_DIR=""
XMI_IDS=false
METRICS_ENABLED=false
PROFILER_ENABLED=false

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
        --xmi-ids)
            XMI_IDS=true
            shift
            ;;
        --metrics)
            METRICS_ENABLED=true
            shift
            ;;
        --profiler)
            PROFILER_ENABLED=true
            shift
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
    default|benchmark|external|correctness|all) ;;
    *)
        echo "Invalid test: $TEST (must be default, benchmark, external, correctness, or all)"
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
    echo "  Tag:             ${tag:-(all — no group filter)}"
    echo "  Iterations:      $ITERATIONS"
    echo "  Warmup:          $WARMUP"
    echo "  Comparison mode: $COMPARISON_MODE"
    echo "  XMI ID match:   $XMI_IDS"
    echo "  Profiling:       $PROFILER_ENABLED"
    [ -n "$extra_basedir" ] && echo "  Models dir:      $extra_basedir"
    echo ""

    MVN_ARGS=(
        test
        -pl judo-tatami-esm2ui
        "-Dtest=$test_class"
        "-Djudo.test.zeta.iterations=$ITERATIONS"
        "-Djudo.test.warmup=$WARMUP"
        "-Djudo.test.comparison.mode=$COMPARISON_MODE"
        "-Djudo.zeta.metrics=${METRICS_ENABLED}"
        "-Djudo.test.comparison.xmiIds=${XMI_IDS}"
        "-Dgroups=$tag"
        "-DexcludedGroups="
    )

    if [[ "${PROFILER_ENABLED}" == true ]]; then
        MVN_ARGS+=("-Pprofiling")
        # Clean previous profiler output so we don't mix runs
        rm -rf "${SCRIPT_DIR}/judo-tatami-esm2ui/target/profiler-output"
    fi

    # Only pass basedir when explicitly requested by the caller (4th arg).
    # Never fall back to MODELS_DIR here — callers that want it pass it explicitly.
    if [ -n "$extra_basedir" ]; then
        MVN_ARGS+=("-Djudo.test.discovery.basedir=$extra_basedir")
    fi

    local mvn_exit=0
    ./mvnw "${MVN_ARGS[@]}" || mvn_exit=$?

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
        if [[ -d "$profiler_dir" ]]; then
            local txt_count
            txt_count=$(find "$profiler_dir" -name "*.txt" 2>/dev/null | wc -l | tr -d ' ')
            local json_count
            json_count=$(find "$profiler_dir" -name "*.json" 2>/dev/null | wc -l | tr -d ' ')
            echo "[INFO] Profiler output: ${txt_count} collapsed stack file(s), ${json_count} JSON file(s)"
            echo "[INFO] Profiler dir: ${profiler_dir}"
        else
            echo "[WARN] Profiler: no output directory created — agent may not have loaded"
        fi
    fi

    return $mvn_exit
}

# ================================================================
# SUMMARY PRINTING
# ================================================================

print_summary() {
    if [[ ${#RESULT_FILES[@]} -eq 0 ]]; then
        return
    fi

    local grand_etl=0
    local grand_zeta=0
    local grand_pass=0
    local grand_fail=0
    local grand_skip=0
    local grand_total=0
    local model_rows=()

    for json_file in "${RESULT_FILES[@]}"; do
        [[ ! -f "$json_file" ]] && continue
        while IFS='|' read -r model etl_ms zeta_ms speedup comparison; do
            [[ -z "$model" ]] && continue
            model_rows+=("${model}|${etl_ms}|${zeta_ms}|${speedup}|${comparison}")
            local _etl="${etl_ms:-0}"
            local _zeta="${zeta_ms:-0}"
            grand_etl=$((grand_etl + _etl))
            grand_zeta=$((grand_zeta + _zeta))
            grand_total=$((grand_total + 1))
            if [[ "$comparison" == "EQUIVALENT" || "$comparison" == "PASS" ]]; then
                grand_pass=$((grand_pass + 1))
            elif [[ "$comparison" == "SKIPPED" ]]; then
                grand_skip=$((grand_skip + 1))
            else
                grand_fail=$((grand_fail + 1))
            fi
        done < <(awk '
            /"model":/     { gsub(/[", ]/, "", $2); model=$2 }
            /"etlTimeMs":/ { gsub(/[^0-9]/, "", $2); etl=$2 }
            /"zetaTimeMs":/ { gsub(/[^0-9]/, "", $2); zeta=$2 }
            /"speedup":/   { gsub(/[^0-9.]/, "", $2); speedup=$2 }
            /"comparisonResult":/ { gsub(/[", ]/, "", $2); comp=$2; print model "|" etl "|" zeta "|" speedup "|" comp; model=""; etl=""; zeta=""; speedup=""; comp="" }
        ' "$json_file")
    done

    echo ""
    echo "================================================================"
    printf "SUMMARY: ESM2UI (%d models, %d passed, %d failed, %d skipped)\n" \
        "$grand_total" "$grand_pass" "$grand_fail" "$grand_skip"
    echo "================================================================"
    printf "%-28s │ %8s │ %8s │ %8s │ %s\n" \
        "Model" "ETL(ms)" "Zeta(ms)" "Speedup" "Comparison"
    echo "─────────────────────────────┼──────────┼──────────┼──────────┼────────────"

    for row in "${model_rows[@]}"; do
        IFS='|' read -r model etl_ms zeta_ms speedup comparison <<< "$row"
        local speedup_fmt
        speedup_fmt=$(awk "BEGIN { printf \"%.2fx\", ${speedup:-0} }")
        printf "%-28s │ %8d │ %8d │ %8s │ %s\n" \
            "$model" "$etl_ms" "$zeta_ms" "$speedup_fmt" "$comparison"
    done

    echo "─────────────────────────────┼──────────┼──────────┼──────────┼────────────"
    local avg_speedup="N/A"
    if [[ $grand_zeta -gt 0 ]]; then
        avg_speedup=$(awk "BEGIN { printf \"%.2fx\", ${grand_etl}/${grand_zeta} }")
    fi
    printf "%-28s │ %8d │ %8d │ %8s │ %d/%d PASS\n" \
        "TOTAL" "$grand_etl" "$grand_zeta" "$avg_speedup" "$grand_pass" "$grand_total"
    echo "================================================================"

    if [[ "${PROFILER_ENABLED}" == true ]]; then
        print_hotspot_analysis
    fi
}

# ================================================================
# HOTSPOT ANALYSIS + ZETA AGENT PROMPT
# ================================================================

print_hotspot_analysis() {
    local profiler_dir="${SCRIPT_DIR}/judo-tatami-esm2ui/target/profiler-output"

    # Collect collapsed stack files (.txt produced by ProfilingExtension via stackcollapse.py)
    local all_txt_files=()
    if [[ -d "$profiler_dir" ]]; then
        while IFS= read -r -d '' f; do
            all_txt_files+=("$f")
        done < <(find "$profiler_dir" -name "*.txt" -print0 2>/dev/null)
    fi

    # Fallback: parse Stacktrace.json directly if no collapsed files yet
    local stacktrace_json="${profiler_dir}/Stacktrace.json"
    local use_json=false
    if [[ ${#all_txt_files[@]} -eq 0 && -f "$stacktrace_json" ]]; then
        use_json=true
    fi

    echo ""
    echo "================================================================"
    echo "CPU HOTSPOT ANALYSIS (JUDO/Zeta packages)"
    echo "================================================================"

    local hotspot_data=""

    # Patterns to EXCLUDE from agent prompt: test infrastructure, ETL dispatcher, epsilon runtime.
    # These are not actionable for ZETA optimization — only ZETA implementation methods matter.
    local EXCLUDE_PATTERN="Test\.|executeEtlTransformation|epsilon\.runtime|executeEsm2UiTransformation"

    if [[ ${#all_txt_files[@]} -gt 0 ]]; then
        echo "Analyzing ${#all_txt_files[@]} collapsed stack file(s)..."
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
            grep -vE "${EXCLUDE_PATTERN}" | \
            sort -rn | \
            head -20
        )
    elif [[ "$use_json" == true ]]; then
        echo "Parsing Stacktrace.json (no stackcollapse.py available)..."
        # jvm-profiler Stacktrace.json format: each line has startEpoch/endEpoch,
        # count (thread count), and stacktrace as array of "className.methodName" strings.
        hotspot_data=$(
            python3 -c "
import json, sys, collections, re
counts = collections.Counter()
total_samples = 0
exclude = re.compile(r'Test\.|executeEtlTransformation|epsilon\.runtime|executeEsm2UiTransformation')
with open('${stacktrace_json}') as f:
    for line in f:
        line = line.strip()
        if not line: continue
        try:
            obj = json.loads(line)
            count = obj.get('count', 1)
            total_samples += count
            for m in obj.get('stacktrace', []):
                counts[m] += count
        except: pass
total = total_samples or 1
for m, c in counts.most_common(200):
    if ('blackbelt' in m or 'judo' in m) and not exclude.search(m):
        print(f'{c*100/total:.2f}\t{m}\t{c}')
" 2>/dev/null | head -20
        )
    fi

    if [[ -z "$hotspot_data" ]]; then
        echo "[INFO] No profiler data available."
        echo "================================================================"
        return
    fi

    printf "%-4s │ %-60s │ %6s │ %9s\n" "Rank" "Method" "CPU%" "Samples"
    echo "─────┼──────────────────────────────────────────────────────────────┼────────┼───────────"

    local rank=0
    local high_items=()
    local medium_items=()

    while IFS=$'\t' read -r pct method samples; do
        rank=$((rank + 1))
        local short_method="${method:0:60}"
        if [[ ${#method} -gt 60 ]]; then
            short_method="${method:0:57}..."
        fi
        printf "%-4d │ %-60s │ %6.2f │ %9d\n" "$rank" "$short_method" "$pct" "$samples"
        local pct_int
        pct_int=$(echo "$pct" | awk '{printf "%d", $1}')
        if [[ $pct_int -ge 5 ]]; then
            high_items+=("${pct}%|${method}")
        elif [[ $pct_int -ge 1 ]]; then
            medium_items+=("${pct}%|${method}")
        fi
    done <<< "$hotspot_data"

    echo "================================================================"

    if [[ ${#high_items[@]} -gt 0 || ${#medium_items[@]} -gt 0 ]]; then
        print_zeta_agent_prompt "${high_items[@]+"${high_items[@]}"}" "${medium_items[@]+"${medium_items[@]}"}"
    fi

    echo ""
    echo "Profile files: ${profiler_dir}"
}

print_zeta_agent_prompt() {
    local all_items=("$@")

    echo ""
    echo "================================================================"
    echo "ZETA OPTIMIZATION — AGENT PROMPT"
    echo "================================================================"
    echo "The following methods are CPU hotspots in the ZETA ESM2UI"
    echo "transformation. Copy this prompt to the ZETA coding agent:"
    echo "----------------------------------------------------------------"

    local hotspot_list=""
    for item in "${all_items[@]}"; do
        local pct="${item%%|*}"
        local method="${item#*|}"
        hotspot_list+="  - ${method} (${pct} CPU)"$'\n'
    done

    cat <<PROMPT
Analyze and optimize the following CPU hotspots in the ZETA ESM2UI
transformation (judo-tatami-client project, module judo-tatami-esm2ui).
The transformation is in Esm2UiZetaTransformation.java and its rule
classes under judo-tatami-esm2ui/src/main/java/.../zeta/.

HOTSPOTS (from jvm-profiler sampling):
${hotspot_list}
For each hotspot:
1. Identify the call path from the transformation rule to this method
2. Determine if the cost is inherent or avoidable (e.g., repeated calls
   that could be cached, O(n²) traversals, unnecessary object creation)
3. Propose a concrete fix following the ZETA coding rules in AGENTS.md:
   - Use ctx.call() for @Cached extension methods (not direct static calls)
   - Use ctx.equivalent(source, RULE_NAME) with rule name constants
   - Use ctx.createTarget(T.class) not factory methods
   - Pre-compute expensive values once per actor via ctx.setAttribute()
4. Show the minimal code change needed

The relevant ZETA framework source is at:
  /Users/robson/Project/judo-ng/runtime/judo-zeta/

Key transformation files:
  Esm2UiZetaTransformation.java — main transformation orchestrator
  extensions/esm/EsmClassExtensions.java — ESM model traversal
  extensions/esm/EsmActorTypeExtensions.java — actor-level helpers
PROMPT

    echo "================================================================"
}

# Always print summary on exit (even if Maven returns non-zero due to test failures)
trap '_exit=$?; print_summary; exit $_exit' EXIT

# ================================================================
# TEST DISPATCH
# ================================================================

case "$TEST" in
    default)
        # Esm2UiCorrectnessTest discovers models via its own depth-1 scan of the hardcoded
        # relative path (../../judo-tatami-tests/models). Only pass basedir when the user
        # explicitly specified --models-dir (non-standard location); auto-detected TATAMI_TESTS_DIR
        # is redundant and triggers a slow unlimited Files.walk().
        if [[ -n "$MODELS_DIR" ]]; then
            run_test "Correctness (tatami-tests)" "Esm2UiCorrectnessTest" "external" "$MODELS_DIR"
        elif [[ -n "$TATAMI_TESTS_DIR" ]]; then
            run_test "Correctness (tatami-tests)" "Esm2UiCorrectnessTest" "external"
        else
            echo "[WARN] tatami-tests models not found at ${SCRIPT_DIR}/../judo-tatami-tests/models"
            echo "[WARN] Skipping correctness test — use --models-dir to specify manually"
        fi
        ;;
    benchmark)
        run_test "Benchmark" "Esm2UiBenchmarkTest"
        ;;
    external)
        run_test "External Model" "Esm2UiExternalModelTest"
        ;;
    correctness)
        if [[ -n "$MODELS_DIR" ]]; then
            run_test "Correctness (tatami-tests)" "Esm2UiCorrectnessTest" "external" "$MODELS_DIR"
        elif [[ -n "$TATAMI_TESTS_DIR" ]]; then
            run_test "Correctness (tatami-tests)" "Esm2UiCorrectnessTest" "external"
        else
            echo "ERROR: No models directory found. Use --models-dir to specify."
            exit 1
        fi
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
        if [[ -n "$MODELS_DIR" ]]; then
            run_test "Correctness (tatami-tests)" "Esm2UiCorrectnessTest" "external" "$MODELS_DIR"
        elif [[ -n "$TATAMI_TESTS_DIR" ]]; then
            run_test "Correctness (tatami-tests)" "Esm2UiCorrectnessTest" "external"
        else
            echo "[WARN] tatami-tests models not found — skipping correctness test"
        fi
        ;;
esac
