package hu.blackbelt.judo.tatami.esm2ui;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Ui
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationKind;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.InputFormCallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.OpenOperationInputFormActionDefinition;
import hu.blackbelt.judo.meta.ui.PageDefinition;

import org.junit.jupiter.api.Test;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newAccessBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newActorTypeBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.useActorType;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newInheritedOperationReferenceBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newParameterBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newDataMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newEntityTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newOneWayRelationMemberBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.newTransferObjectTypeBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.useEntityType;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.useTransferObjectType;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newDataColumnBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newDataFieldBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newGroupBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newOperationFormBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTableOperationBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTabularReferenceFieldBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTransferObjectFormBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTransferObjectTableBuilder;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.newTransferObjectViewBuilder;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Reproduces a bug where {@code Esm2UiWork} drops {@code targetPageDefinition} on
 * {@code OperationFormCallAction} instances emitted into self-referential page
 * contexts (e.g. {@code Entity_A.previous -> Entity_A}) when the action's
 * input/output transfer-object type differs from the page's data type.
 * <p>
 * Minimal shape:
 * <pre>
 *   Entity_A --previous (0..1, self)--> Entity_A
 *   Entity_A exposes OperationForm "doX" (output: Entity_B  -- cross-type)
 *   Entity_A exposes OperationForm "doY" (input:  InputDTO  -- cross-type)
 *   No postCallAccessNavigation is set on either OperationForm.
 * </pre>
 * <p>
 * Expected: every emitted {@code OperationFormCallAction} for {@code doX} / {@code doY}
 * — including the discriminator copy living on {@code Entity_A.previous}'s
 * {@code RelationFeatureView} page — has a non-null {@code targetPageDefinition}.
 * <p>
 * Bug symptom: the copy living on the self-referential {@code RelationFeatureView}
 * (and on the operation's own output-view self-loop) carries a null TPD, which later
 * triggers an NPE in {@code judo-ui-react}'s Handlebars templates that unconditionally
 * dereference {@code action.targetPageDefinition.name}.
 */
public class Esm2UiSelfReferentialOperationActionTest extends AbstractModelTest {

    @Override
    public String getModelName() {
        return "Model";
    }

    @Test
    void testCrossTypeOperationFormActionTargetPageDefinitionInSelfReferentialView() throws Exception {
        final String MODEL_NAME = "Model";
        final String ACTOR_TYPE_NAME = "Actor";

        StringType str = newStringTypeBuilder().withName("string").withMaxLength(64).build();

        // ----- Input DTO (cross-type for input parameter) -----
        DataMember inputName = newDataMemberBuilder()
                .withName("name")
                .withDataType(str)
                .withMemberType(MemberType.TRANSIENT)
                .build();
        final TransferObjectType inputDto = newTransferObjectTypeBuilder()
                .withName("InputDTO")
                .withAttributes(inputName)
                .withForm(newTransferObjectFormBuilder()
                        .withName("InputDTOForm")
                        .withComponents(newGroupBuilder()
                                .withName("g")
                                .withComponents(newDataFieldBuilder()
                                        .withName("name")
                                        .withDataFeature(inputName)
                                        .build())
                                .build())
                        .build())
                .withTable(newTransferObjectTableBuilder()
                        .withName("InputDTOTable")
                        .withColumns(newDataColumnBuilder()
                                .withName("name")
                                .withLabel("NAME")
                                .withDataFeature(inputName)
                                .withVisible(true)
                                .build())
                        .build())
                .build();

        // ----- Entity_B (cross-type for output parameter) -----
        DataMember bLabel = newDataMemberBuilder()
                .withName("label")
                .withDataType(str)
                .withMemberType(MemberType.STORED)
                .build();
        bLabel.setBinding(bLabel);
        final EntityType entityB = newEntityTypeBuilder()
                .withName("Entity_B")
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(bLabel)
                .withView(newTransferObjectViewBuilder()
                        .withName("Entity_BView")
                        .withComponents(newGroupBuilder()
                                .withName("g")
                                .withComponents(newDataFieldBuilder()
                                        .withName("label")
                                        .withDataFeature(bLabel)
                                        .build())
                                .build())
                        .build())
                .withTable(newTransferObjectTableBuilder()
                        .withName("Entity_BTable")
                        .withColumns(newDataColumnBuilder()
                                .withName("label")
                                .withLabel("LABEL")
                                .withDataFeature(bLabel)
                                .withVisible(true)
                                .build())
                        .build())
                .build();
        useEntityType(entityB).withMappedEntity(entityB).build();

        // ----- Operations on Entity_A (cross-type I/O) -----
        // doX is the cross-type output operation (Entity_A -> Entity_B). INSTANCE/MAPPED works as a row operation.
        Operation doX = newOperationBuilder().withName("doX")
                .withOutput(newParameterBuilder()
                        .withName("output")
                        .withTarget(entityB)
                        .withLower(1).withUpper(1)
                        .build())
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("doX")
                .build();

        // doY is the cross-type input operation (Entity_A.doY input: InputDTO).
        Operation doY = newOperationBuilder().withName("doY")
                .withInput(newParameterBuilder()
                        .withName("input")
                        .withTarget(inputDto)
                        .withLower(1).withUpper(1)
                        .build())
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("doY")
                .build();

        // doZ is a parameterless operation used as the BULK table operation
        // (ESM!TableOperation EVL constraint TabularBulkTableOperationDoesntHaveInputAndOutput).
        Operation doZ = newOperationBuilder().withName("doZ")
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("doZ")
                .build();

        // doXStatic is the STATIC variant required for non-bulk TransferObjectTable operations
        // (EVL constraint TransferObjectTableHasStaticTableOperation).
        Operation doXStatic = newOperationBuilder().withName("doXStatic")
                .withOperationType(hu.blackbelt.judo.meta.esm.operation.OperationType.STATIC)
                .withOutput(newParameterBuilder()
                        .withName("output")
                        .withTarget(entityB)
                        .withLower(1).withUpper(1)
                        .build())
                .withInherited(newInheritedOperationReferenceBuilder().build())
                .withBinding("doXStatic")
                .build();

        // ----- Entity_A: self-referential + exposes both operations on its view -----
        DataMember aName = newDataMemberBuilder()
                .withName("name")
                .withDataType(str)
                .withMemberType(MemberType.STORED)
                .build();
        aName.setBinding(aName);

        final EntityType entityA = newEntityTypeBuilder()
                .withName("Entity_A")
                .withCreateable(false)
                .withUpdateable(false)
                .withDeleteable(false)
                .withAttributes(aName)
                .build();
        useEntityType(entityA).withMappedEntity(entityA).build();

        // Self-relation: Entity_A.previous -> Entity_A  (THE TRIGGER)
        OneWayRelationMember previous = newOneWayRelationMemberBuilder()
                .withName("previous")
                .withLower(0).withUpper(1)
                .withTarget(entityA)
                .withMemberType(MemberType.STORED)
                .withRelationKind(RelationKind.ASSOCIATION)
                .build();
        previous.setBinding(previous);
        useEntityType(entityA).withRelations(previous).build();
        useEntityType(entityA).withOperations(doX, doY, doZ, doXStatic).build();

        // Entity_A.view exposes BOTH the self-relation AND the operation buttons (no postCallAccessNavigation).
        useEntityType(entityA).withView(newTransferObjectViewBuilder()
                .withName("Entity_AView")
                .withComponents(
                        newGroupBuilder()
                                .withName("g")
                                .withComponents(
                                        newDataFieldBuilder()
                                                .withName("name")
                                                .withDataFeature(aName)
                                                .build(),
                                        newTabularReferenceFieldBuilder()
                                                .withName("previous")
                                                .withLabel("PREVIOUS")
                                                .withRelationFeature(previous)
                                                .withColumns(newDataColumnBuilder()
                                                        .withName("name")
                                                        .withLabel("NAME")
                                                        .withDataFeature(aName)
                                                        .withVisible(true)
                                                        .build())
                                                .build(),
                                        newOperationFormBuilder()
                                                .withName("doX")
                                                .withLabel("Do X")
                                                .withOperation("doX")
                                                .build(),
                                        newOperationFormBuilder()
                                                .withName("doY")
                                                .withLabel("Do Y")
                                                .withOperation("doY")
                                                .build())
                                .build())
                .build()).build();

        // Entity_A also needs a table so it can be reached via Access list / previous TabularReferenceField.
        // Add ROW + TABLE (BULK) operations carrying the same cross-type doX / doY, so the Esm2Ui
        // transformation also exercises Site E (TabularReferenceField rowOperations / tableOperations)
        // -- these go through OperationFormTableRowCallAction / OperationFormTableBulkCallAction
        // discriminator copies, which are the variants the bug report's bulk template path
        // (BulkCallOperationAction.fragment.hbs) NPEs on when targetPageDefinition is null.
        useEntityType(entityA).withTable(newTransferObjectTableBuilder()
                .withName("Entity_ATable")
                .withColumns(newDataColumnBuilder()
                        .withName("name")
                        .withLabel("NAME")
                        .withDataFeature(aName)
                        .withVisible(true)
                        .build())
                .withRowOperations(
                        newTableOperationBuilder()
                                .withName("doXRow")
                                .withOperationForm(newOperationFormBuilder()
                                        .withName("doXRow")
                                        .withLabel("Do X Row")
                                        .withOperation("doX")
                                        .build())
                                .withOperation(doX)
                                .build())
                .withTableOperations(
                        newTableOperationBuilder()
                                .withName("doZBulk")
                                .withIsBulk(true)
                                .withOperationForm(newOperationFormBuilder()
                                        .withName("doZBulk")
                                        .withLabel("Do Z Bulk")
                                        .withOperation("doZ")
                                        .build())
                                .withOperation(doZ)
                                .build(),
                        newTableOperationBuilder()
                                .withName("doXTable")
                                .withIsBulk(false)
                                .withOperationForm(newOperationFormBuilder()
                                        .withName("doXTable")
                                        .withLabel("Do X Table")
                                        .withOperation("doXStatic")
                                        .build())
                                .withOperation(doXStatic)
                                .build())
                .build()).build();

        // ----- Actor / access -----
        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm("sandbox")
                .build();
        Access accessA = newAccessBuilder().withName("entityAs")
                .withTarget(entityA)
                .withLower(0).withUpper(-1)
                .withCreateable(false)
                .build();
        useActorType(actor).withAccesses(accessA).build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor, entityA, entityB, inputDto, str)
                .build();

        esmModel.addContent(model);

        transform();

        final Application application = allUi(Application.class)
                .filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny().orElseThrow();

        // ===== 1. Self-referential RelationFeatureView for Entity_A.previous must exist =====
        final PageDefinition previousRelationView = application.getPages().stream()
                .filter(p -> p.getName() != null
                        && p.getName().contains(entityA.getName())
                        && p.getName().contains(previous.getName())
                        && p.getName().endsWith("RelationViewPage"))
                .findAny()
                .orElseThrow(() -> new AssertionError(
                        "Self-referential RelationFeatureView for Entity_A.previous was not generated. "
                                + "Existing pages: "
                                + application.getPages().stream().map(PageDefinition::getName).toList()));

        // ===== 2. The view must carry OperationFormCallAction copies for doX and doY =====
        //
        //   The canonical action is built by the OperationFormCallAction rule in
        //   judo-tatami-esm2ui/src/main/epsilon/transformations/ui/modules/ui/operationForm.etl
        //   (Site A). relationFeatureView.etl then asks for a per-page *discriminator copy*
        //   of that canonical action via equivalentDiscriminated("OperationFormCallAction", id).
        //
        //   Both copies are expected to inherit a non-null targetPageDefinition from the
        //   canonical action — but in the bug scenario the copies on the recursive page
        //   come out with targetPageDefinition == null.

        // doX action — Path A from the bug report (output-only, no postCallAccessNavigation)
        final Action doXCallAction = previousRelationView.getActions().stream()
                .filter(a -> a.getName() != null && a.getName().contains("doX::OperationFormCallAction"))
                .findAny()
                .orElseThrow(() -> new AssertionError(
                        "OperationFormCallAction copy for Entity_A.doX is missing from the "
                                + "self-referential RelationFeatureView. Actions present: "
                                + previousRelationView.getActions().stream()
                                        .map(Action::getName).toList()));

        // doY action — Path B from the bug report (input-only, OpenOperationInputForm template path)
        final Action doYCallAction = previousRelationView.getActions().stream()
                .filter(a -> a.getName() != null && a.getName().contains("doY::OperationFormCallAction"))
                .findAny()
                .orElseThrow(() -> new AssertionError(
                        "OperationFormCallAction copy for Entity_A.doY is missing from the "
                                + "self-referential RelationFeatureView."));

        // sanity: discriminator types are what the React generator paths expect
        assertTrue(doYCallAction.getActionDefinition() instanceof OpenOperationInputFormActionDefinition,
                "doY's actionDefinition should be OpenOperationInputFormActionDefinition (form-input op)");
        // (doX with output-only is an InputFormCallOperationActionDefinition variant or a
        // simple call ActionDefinition depending on rule wiring — assertion is intentionally
        // light here; the focus is on TPD presence.)

        // ===== 3. THE BUG: targetPageDefinition must be non-null on both =====
        assertNotNull(doXCallAction.getTargetPageDefinition(),
                "BUG: OperationFormCallAction for Entity_A.doX (output-only, cross-type) "
                        + "has null targetPageDefinition on the self-referential "
                        + "RelationFeatureView for Entity_A.previous. "
                        + "This produces NPE in ParameterlessCallOperationAction.fragment.hbs:77.");

        assertNotNull(doYCallAction.getTargetPageDefinition(),
                "BUG: OperationFormCallAction for Entity_A.doY (input-only, cross-type) "
                        + "has null targetPageDefinition on the self-referential "
                        + "RelationFeatureView for Entity_A.previous. "
                        + "This produces NPE in OpenOperationInputFormAction.fragment.hbs:3.");

        // ===== 4. The targetPageDefinition should be a real PageDefinition reachable
        //          from the actor's application graph (sanity: not a stale dangling proxy). =====
        assertTrue(application.getPages().contains(doXCallAction.getTargetPageDefinition()),
                "doX target page must be one of the application's generated pages");
        assertTrue(application.getPages().contains(doYCallAction.getTargetPageDefinition()),
                "doY target page must be one of the application's generated pages");

        // ===== 5. Regression guard — the SAME wiring on the top-level AccessViewPage
        //          must keep working (this is the 'control' case that already works today). =====
        final PageDefinition accessView = application.getPages().stream()
                .filter(p -> p.getName() != null
                        && p.getName().contains(accessA.getName())
                        && p.getName().endsWith("AccessViewPage"))
                .findAny().orElseThrow();

        final Action accessViewDoX = accessView.getActions().stream()
                .filter(a -> a.getName() != null && a.getName().contains("doX::OperationFormCallAction"))
                .findAny().orElseThrow();
        assertNotNull(accessViewDoX.getTargetPageDefinition(),
                "control: doX on top-level AccessView should already have a target page today");

        // ===== 6. THE BUG (table variants) — every OperationFormTableRowCallAction and
        //          OperationFormTableTableCallAction copy MUST carry a non-null TPD.
        //          (OperationFormTableBulkCallAction copies MAY be null when the underlying
        //          OperationForm is parameterless — per the EVL constraint
        //          TabularBulkTableOperationDoesntHaveInputAndOutput a bulk op has no I/O,
        //          and React's bulk template path does not dereference TPD for that shape.)
        //          Before the fix, the canonical rule for OperationFormTableBulkCallAction did
        //          NOT set TPD at all (see operationFormTableBulkOperationCall.etl), so e.g.
        //          doXRow / doXTable copies inherited TPD via EMF copy whereas doZBulk could not.
        final java.util.List<Action> allTableVariantActions = allUi(Action.class)
                .filter(a -> a.getName() != null
                        && (a.getName().contains("::OperationFormTableRowCallAction")
                                || a.getName().contains("::OperationFormTableBulkCallAction")
                                || a.getName().contains("::OperationFormTableTableCallAction")))
                .toList();
        assertTrue(allTableVariantActions.size() > 0,
                "expected at least one OperationFormTable{Row,Bulk,Table}CallAction copy in the model; "
                        + "the test wires doXRow/doZBulk/doXTable into Entity_A's table");
        for (Action a : allTableVariantActions) {
            // doZ (the bulk op) is parameterless by design — TPD null is acceptable for that shape.
            boolean isParameterlessBulk = a.getName().contains("::doZBulk::");
            if (isParameterlessBulk) {
                continue;
            }
            assertNotNull(a.getTargetPageDefinition(),
                    "BUG: " + a.getName() + " has null targetPageDefinition. "
                            + "This triggers NPE in the React BulkCallOperationAction / "
                            + "InputFormCallOperationAction template paths.");
        }
    }
}
