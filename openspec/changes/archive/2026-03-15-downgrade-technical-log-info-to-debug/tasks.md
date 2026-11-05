## 1. Downgrade LOG.info to LOG.debug

- [x] 1.1 `OperationTransformations.java` — replace all `LOG.info(` with `LOG.debug(`
- [x] 1.2 `OperationFormCallOperationSelectorTransformations.java` — replace all `LOG.info(` with `LOG.debug(`
- [x] 1.3 `OperationFormInputTransformations.java` — replace all `LOG.info(` with `LOG.debug(`
- [x] 1.4 `OperationFormOutputTransformations.java` — replace all `LOG.info(` with `LOG.debug(`
- [x] 1.5 `TransferObjectFormTransformations.java` — replace all `LOG.info(` with `LOG.debug(`

## 2. Verify

- [x] 2.1 Confirm zero `LOG.info(` remain in the 5 files
- [x] 2.2 Run `Esm2UiExternalDiffTest` — all tests must pass
