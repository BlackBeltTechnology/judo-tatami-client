# Design: Zeta Transformation Architecture for ESM to UI

**Change ID**: `add-zeta-transformation`

## Overview

This document describes the architectural decisions and technical design for integrating Zeta Java-based transformations alongside existing ETL transformations in the judo-tatami-client project.

## Architecture Goals

1. **Parallel Execution**: Both ETL and Zeta transformations coexist and can be selected at runtime
2. **Output Equivalence**: Zeta transformations produce identical results to ETL
3. **Performance**: Zeta should provide improved performance characteristics
4. **Maintainability**: Java-based transformations are easier to maintain and test
5. **Migration Path**: Gradual migration with fallback to ETL if issues arise

See full design documentation for architectural diagrams, component details, and implementation patterns.

