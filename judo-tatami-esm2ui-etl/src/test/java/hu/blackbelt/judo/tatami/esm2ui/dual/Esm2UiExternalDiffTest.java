package hu.blackbelt.judo.tatami.esm2ui.dual;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Ui
 * %%
 * Copyright (C) 2018 - 2025 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.ui.Column;
import hu.blackbelt.judo.meta.ui.Pin;
import java.util.Map;
import java.util.Spliterators;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.junit.jupiter.api.*;

/**
 * Regression tests for the 4 ETL/Zeta parity failures found in the rackinspect
 * external model STRICT comparison.
 *
 * <p>Each test uses a minimal isolated ESM model that reproduces one failure
 * category. Tests are {@code @Disabled} (RED state) until the corresponding
 * Zeta rule is fixed; remove {@code @Disabled} after the fix is applied and
 * the test passes.
 *
 * <ul>
 *   <li>PROB-1: Missing Create::Open action on AddSelectorPage when target has a form</li>
 *   <li>PROB-3: VIRTUAL ActionButton missing actionDefinition and buttonStyle</li>
 *   <li>PROB-4: Non-bulk static TableOperation Button.icon — Zeta incorrectly produces OperationFormTableNonBulkCallOperationButtonIcon; ETL produces null</li>
 * </ul>
 */
@Tag("external-diff")
@Tag("dual")
class Esm2UiExternalDiffTest extends AbstractDualTest {

    // ---- PROB-1: Missing Create::Open action on AddSelectorPage ----

    @Test
    @DisplayName("PROB-1: Create::Open action present on AddSelectorPage when target has form (correctness test)")
    void testProb01_createOpenActionMissing(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildRelationWithCreateSupportedModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- PROB-3: VIRTUAL ActionButton missing actionDefinition and buttonStyle ----

    @Test
    @DisplayName("PROB-3: VIRTUAL ActionButton produces CustomActionDefinition and buttonStyle=contained")
    void testProb03_virtualActionButton(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildVirtualActionButtonModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- PROB-4: Non-bulk TableOperation button icon mismatch ----

    @Test
    @DisplayName("PROB-4: Non-bulk static TableOperation Button.icon is null (ETL/Zeta parity)")
    void testProb04_orphanNonBulkCallActionDefinition(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildNonBulkTableOperationModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- PROB-5: LinkSetSelector Create::Open action missing in Zeta ----

    @Test
    @DisplayName("PROB-5: LinkSetSelectorPage carries Create::Open action when isCreateSupported (ETL/Zeta parity)")
    void testProb05_linkSetSelectorCreateOpenActionMissing(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildLinkSetSelectorCreateSupportedModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- BUG-A: Icon ClassCastException (IconIcon rule) ----

    @Test
    @DisplayName("BUG-A: Icon visual element with iconName produces IconImage with nested Icon (no ClassCastException)")
    void testBugA_iconClassCastException(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildIconWithIconNameModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- BUG-B: additionalMaskAttributes duplicated ----

    @Test
    @DisplayName("BUG-B: Table with additionalMaskFeatures produces exactly 1 additionalMaskAttribute (no duplication)")
    void testBugB_additionalMaskAttributesMissing(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildTableWithAdditionalMaskFeaturesModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- Column pinning: ETL and Zeta emit the same pinned values ----

    @Test
    @DisplayName("PIN: Table with LEFT, RIGHT and unpinned columns is identical in ETL and Zeta")
    void testPinnedColumns(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildPinnedColumnsModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);

        // The diff alone would also pass if both engines dropped the value.
        Map<String, Pin> pinnedByColumn = StreamSupport.stream(Spliterators.spliteratorUnknownSize(
                        result.zetaUiModel().getResourceSet().getAllContents(), 0), false)
                .filter(Column.class::isInstance)
                .map(Column.class::cast)
                .collect(Collectors.toMap(Column::getName, Column::getPinned, (a, b) -> a));
        Assertions.assertEquals(Pin.LEFT, pinnedByColumn.get("code"));
        Assertions.assertEquals(Pin.NONE, pinnedByColumn.get("note"));
        Assertions.assertEquals(Pin.RIGHT, pinnedByColumn.get("name"));
    }

    // ---- BUG-C: Unreachable ClassType emitted ----

    @Test
    @DisplayName("BUG-C: Unreachable TransferObjectType (T2) does NOT produce ClassType in dataElements")
    void testBugC_unreachableClassTypeEmitted(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildUnreachableTransferObjectTypeModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- BUG-D: Annotations not propagated to PageContainer ----

    @Test
    @DisplayName("BUG-D: Annotations on TransferObjectTable/View/Form are propagated to PageContainer")
    void testBugD_annotationNotPropagatedToContainer(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildAnnotatedTableViewModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- BUG-E: BulkCallAction.actionDefinition null ----

    @Test
    @DisplayName("BUG-E: Bulk TableOperation action carries actionDefinition (ETL/Zeta parity)")
    void testBugE_bulkCallActionDefinitionNull(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildBulkTableOperationModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- BUG-F: Orphan NonBulkCallActionDefinition at resource root ----

    @Test
    @DisplayName("BUG-F: Mixed bulk/non-bulk ops - no orphan ActionDefinitions at resource root (ETL/Zeta parity)")
    void testBugF_orphanNonBulkCallActionDefinition(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildOrphanNonBulkActionDefinitionModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- CROSS-1: Cross-service relation view — transitively exposed entity ----

    @Test
    @DisplayName("CROSS-1: RelationFeatureView guard passes for transitively exposed entities (cross-service)")
    void testCross01_crossServiceRelationViewTargetPage(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildCrossServiceRelationViewModel();
        DualResult result = runDual(model, testInfo);
        assertDualEquivalent(result);
    }

    // ---- DIFF-1: NavigationItem label fallback divergence ----

    @Test
    @DisplayName("DIFF-1: NavigationItem label uses VisualElement.getName() fallback, not Access name")
    void testDiff01_navigationItemLabelFallback(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildNavigationItemLabelModel();
        DualResult result = runDual(model, testInfo);
        // GREEN: Zeta now uses EsmVisualElementExtensions.getUiLabel(source)
        assertDualEquivalent(result);
    }

    // ---- DIFF-2: ActionButton stretch not mapped ----

    @Test
    @DisplayName("DIFF-2: ActionButton stretch=HORIZONTAL mapped in Zeta (not defaulting to BOTH)")
    void testDiff02_actionButtonStretchMapping(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildActionButtonStretchModel();
        DualResult result = runDual(model, testInfo);
        // GREEN: Zeta now maps stretch via asUiStretch()
        assertDualEquivalent(result);
    }

    // ---- DIFF-3: Inherited operation faults missing on cloned OperationType ----

    @Test
    @DisplayName("DIFF-3: Inherited operation faults mapped on child's cloned OperationType")
    void testDiff03_inheritedOperationFaultPlacement(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildInheritedOperationFaultModel();
        DualResult result = runDual(model, testInfo);
        // RED: Zeta's mapOperationType() maps input/output but never maps faults
        assertDualDiffers(result);
    }

    // ---- DIFF-4: Operation form page dataElement for inherited operations ----

    @Test
    @DisplayName("DIFF-4: PageDefinition.dataElement correct for inherited operation form pages")
    void testDiff04_operationFormPageDataElement(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildOperationFormPageDataElementModel();
        DualResult result = runDual(model, testInfo);
        // RED: Zeta sets dataElement to OperationParameterType on inherited op pages; ETL sets null
        assertDualDiffers(result);
    }

    // ---- DIFF-5: OperationFormCallAction.targetDataElement null for inherited ops ----

    @Test
    @DisplayName("DIFF-5: OperationFormCallAction.targetDataElement set for inherited operations")
    void testDiff05_operationFormCallActionTargetDataElement(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildOperationFormCallActionTargetDataElementModel();
        DualResult result = runDual(model, testInfo);
        // RED: Zeta leaves targetDataElement null for inherited operation call actions
        assertDualDiffers(result);
    }

    // ---- DIFF-6: Full inherited operation parity (integration) ----

    @Test
    @DisplayName("DIFF-6: Full inherited operation parity — input, output, faults, dataElement, targetDataElement")
    void testDiff06_inheritedOperationFullParity(TestInfo testInfo) throws Exception {
        Model model = TestModelBuilders.buildInheritedOperationFullParityModel();
        DualResult result = runDual(model, testInfo);
        // RED: Combines all inherited operation parameter mapping issues
        assertDualDiffers(result);
    }
}
