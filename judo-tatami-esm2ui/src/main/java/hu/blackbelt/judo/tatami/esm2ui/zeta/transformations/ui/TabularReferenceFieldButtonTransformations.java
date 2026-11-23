package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.ui;

/*-
 * #%L
 * Judo :: Tatami :: ESM2UI :: Zeta Transformations
 * %%
 * Copyright (C) 2018 - 2024 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.TabularReferenceField;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.esm.ui.VisualElement;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.ui.Action;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.OpenPageActionDefinition;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.meta.ui.PreFetchActionDefinition;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmTabularReferenceFieldExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.eclipse.emf.ecore.EObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM TabularReferenceField (BUTTON type) to UI Button.
 * Includes OpenPageActionDefinition and PreFetchActionDefinition for single-valued relations.
 *
 * <p>ETL Source: transformations/ui/modules/ui/tabularReferenceFieldButton.etl</p>
 */
@TransformationContext(
    source = TabularReferenceField.class,
    target = Button.class
)
public class TabularReferenceFieldButtonTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(TabularReferenceFieldButtonTransformations.class);

    public TabularReferenceFieldButtonTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Tabular Reference Field Button Visual Element ====================

    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_BUTTON,
        description = "Transform ESM TabularReferenceField (BUTTON type) to UI Button"
    )
    @Greedy
    @Guard(method = "isButtonType")
    public TransformFunction<TabularReferenceField, Button> tabularReferenceFieldButtonVisualElement() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            String baseId = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")";

            Button target = ctx.createTarget(Button.class, source, TABULAR_REFERENCE_FIELD_BUTTON);

            // Set visual properties (ETL: t.setVisualProperties(s))
            target.setName(source.getName());
            if (source.getLabel() != null) {
                target.setLabel(source.getLabel());
            }
            target.setCol((double) source.getCol());
            target.setRow((double) source.getRow());
            if (source.getFit() == hu.blackbelt.judo.meta.esm.ui.Fit.LOOSE) {
                target.setFit(hu.blackbelt.judo.meta.ui.Fit.LOOSE);
            } else if (source.getFit() == hu.blackbelt.judo.meta.esm.ui.Fit.TIGHT) {
                target.setFit(hu.blackbelt.judo.meta.ui.Fit.TIGHT);
            }
            // Set stretch — ETL: unset stretch defaults to NONE (first enum literal)
            switch (source.getStretch()) {
                case NONE: target.setStretch(hu.blackbelt.judo.meta.ui.Stretch.NONE); break;
                case HORIZONTAL: target.setStretch(hu.blackbelt.judo.meta.ui.Stretch.HORIZONTAL); break;
                case VERTICAL: target.setStretch(hu.blackbelt.judo.meta.ui.Stretch.VERTICAL); break;
                default: target.setStretch(hu.blackbelt.judo.meta.ui.Stretch.BOTH); break;
            }
            target.setIsInCard(EsmVisualElementExtensions.isInCard(source));
            if (source.isCustomImplementation()) {
                target.setCustomImplementation(true);
            }

            // Set conditional properties (enabledBy, hiddenBy) - ETL: t.setVisualProperties(s) includes these
            hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions.setConditionalProperties(
                    target, source, ctx);

            // Set button style (ETL: if (s.buttonStyle.isDefined()) - Epsilon isDefined() is false for null and "")
            if (source.getButtonStyle() != null && !source.getButtonStyle().isEmpty()) {
                target.setButtonStyle(source.getButtonStyle());
            }

            // Set icon
            if (source.getIconName() != null && !source.getIconName().isEmpty()) {
                Icon icon = createButtonIcon(source, actorType, ctx);
                target.setIcon(icon);
            }

            // Get relation info
            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement member = relationFeature != null ? relationFeature.getMember() : null;

            // Set relation name
            if (member != null) {
                target.setRelationName(member.getName());
            }

            // Create and set action definition using named rule lookup
            // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldButtonOpenPageActionDefinition")
            OpenPageActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_BUTTON_OPEN_PAGE_ACTION_DEFINITION);
            if (actionDef != null) {
                target.setActionDefinition(actionDef);
            }

            // Create and set pre-fetch action definition for single-valued relations (upper == 1)
            // ETL: t.preFetchActionDefinition = s.equivalent("TabularReferenceFieldButtonPreFetchActionDefinition")
            if (member != null && member.getUpper() == 1) {
                PreFetchActionDefinition preFetchActionDef = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_BUTTON_PRE_FETCH_ACTION_DEFINITION);
                if (preFetchActionDef != null) {
                    target.setPreFetchActionDefinition(preFetchActionDef);
                }
            }

            // Set disabled flag based on root type
            EObject root = getRoot(source);
            if (root instanceof TransferObjectForm) {
                target.setDisabled(true);
            }

            // Add to parent container
            addToContainer(source, target, ctx);

            LOG.debug("TabularReferenceFieldButton: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean isButtonType(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof TabularReferenceField)) {
            return false;
        }
        TabularReferenceField source = (TabularReferenceField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");

        // Must be button type
        if (!EsmTabularReferenceFieldExtensions.isButton(source)) {
            return false;
        }

        // Must be available
        if (!EsmTabularReferenceFieldExtensions.isAvailable(source)) {
            return false;
        }

        // Must have transfer object type
        var tot = EsmVisualElementExtensions.getTransferObjectType(source);
        if (tot == null) {
            return false;
        }

        // Must be generated for this actor
        if (!EsmClassExtensions.isGenerated(tot, actorType)) {
            return false;
        }

        return true;
    }

    // ==================== Icon Creation ====================

    private Icon createButtonIcon(TabularReferenceField source, ActorType actorType,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        String id = ctx.buildSourceBasedId(source, "ButtonIcon");
        Icon icon = ctx.createTarget(Icon.class, id);
        icon.setIconName(source.getIconName());
        icon.setName(source.getName() + "::Icon");
        return icon;
    }

    // ==================== Action Definition Transformation Rules ====================

    /**
     * ETL: rule TabularReferenceFieldButtonOpenPageActionDefinition
     *   transform s : ESM!TabularReferenceField to t : UI!OpenPageActionDefinition
     */
    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_BUTTON_OPEN_PAGE_ACTION_DEFINITION,
        description = "Create OpenPageActionDefinition for TabularReferenceField button"
    )
    @Lazy
    @Greedy
    @Guard(method = "isButtonType")
    public TransformFunction<TabularReferenceField, OpenPageActionDefinition> tabularReferenceFieldButtonOpenPageActionDefinition() {
        return (source, ctx) -> {
            OpenPageActionDefinition actionDef = ctx.createTarget(OpenPageActionDefinition.class, source, TABULAR_REFERENCE_FIELD_BUTTON_OPEN_PAGE_ACTION_DEFINITION);
            actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::OpenPage");
            actionDef.setSourceId(IdExtensions.getId(source));

            // Set target type from relation target
            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement member = relationFeature != null ? relationFeature.getMember() : null;
            if (member != null && member.getTarget() instanceof TransferObjectType) {
                TransferObjectType targetTot = (TransferObjectType) member.getTarget();
                ClassType classType = ctx.equivalent(targetTot, CLASS_TYPE);
                actionDef.setTargetType(classType);
            }

            LOG.debug("TabularReferenceFieldButtonOpenPageActionDefinition: {}", actionDef.getName());
            return actionDef;
        };
    }

    /**
     * ETL: rule TabularReferenceFieldButtonPreFetchActionDefinition
     *   transform s : ESM!TabularReferenceField to t : UI!PreFetchActionDefinition
     */
    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_BUTTON_PRE_FETCH_ACTION_DEFINITION,
        description = "Create PreFetchActionDefinition for TabularReferenceField button"
    )
    @Lazy
    @Greedy
    @Guard(method = "isButtonTypeWithSingleValuedRelation")
    public TransformFunction<TabularReferenceField, PreFetchActionDefinition> tabularReferenceFieldButtonPreFetchActionDefinition() {
        return (source, ctx) -> {
            PreFetchActionDefinition actionDef = ctx.createTarget(PreFetchActionDefinition.class, source, TABULAR_REFERENCE_FIELD_BUTTON_PRE_FETCH_ACTION_DEFINITION);
            actionDef.setName(EsmVisualElementExtensions.fqName(source) + "::PreFetch");
            actionDef.setSourceId(IdExtensions.getId(source));

            // Set target type from relation target
            var relationFeature = source.getRelationFeature();
            ReferenceTypedElement member = relationFeature != null ? relationFeature.getMember() : null;
            if (member != null && member.getTarget() instanceof TransferObjectType) {
                TransferObjectType targetTot = (TransferObjectType) member.getTarget();
                ClassType classType = ctx.equivalent(targetTot, CLASS_TYPE);
                actionDef.setTargetType(classType);
            }

            LOG.debug("TabularReferenceFieldButtonPreFetchActionDefinition: {}", actionDef.getName());
            return actionDef;
        };
    }

    // ==================== Lazy Action Rules (called via equivalentDiscriminated) ====================

    /**
     * ETL: rule TabularReferenceFieldButtonOpenPageAction
     *   @lazy @greedy
     *   transform s : ESM!TabularReferenceField to t : UI!Action
     *
     * Called via equivalentDiscriminated from calculateActions in accessView, relationFeatureView etc.
     */
    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_BUTTON_OPEN_PAGE_ACTION,
        description = "Create Action for TabularReferenceField button open page"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Action> tabularReferenceFieldButtonOpenPageAction() {
        return (source, ctx) -> {
            Action target = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_FIELD_BUTTON_OPEN_PAGE_ACTION);
            target.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldButtonOpenPageAction");

            // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldButtonOpenPageActionDefinition")
            OpenPageActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_BUTTON_OPEN_PAGE_ACTION_DEFINITION);
            if (actionDef != null) {
                target.setActionDefinition(actionDef);
            }

            // ETL: targetPageDefinition depends on cardinality
            ReferenceTypedElement member = source.getRelationFeature() != null ? source.getRelationFeature().getMember() : null;
            if (member instanceof RelationFeature) {
                RelationFeature relFeature = (RelationFeature) member;
                if (member.getUpper() == -1) {
                    // Collection: use RelationFeatureTablePageDefinition
                    PageDefinition tablePage = ctx.equivalent(relFeature, RELATION_FEATURE_TABLE);
                    if (tablePage != null) {
                        target.setTargetPageDefinition(tablePage);
                    }
                } else {
                    // Single: use RelationFeatureView
                    PageDefinition viewPage = ctx.equivalent(relFeature, RELATION_FEATURE_VIEW);
                    if (viewPage != null) {
                        target.setTargetPageDefinition(viewPage);
                    }
                }
            }

            LOG.debug("TabularReferenceFieldButtonOpenPageAction: {}", target.getName());
            return target;
        };
    }

    /**
     * ETL: rule TabularReferenceFieldButtonPreFetchAction
     *   @lazy @greedy
     *   transform s : ESM!TabularReferenceField to t : UI!Action
     *
     * Called via equivalentDiscriminated from calculateActions in accessView, relationFeatureView etc.
     */
    @TransformRule(
        name = TABULAR_REFERENCE_FIELD_BUTTON_PRE_FETCH_ACTION,
        description = "Create Action for TabularReferenceField button pre-fetch"
    )
    @Lazy
    @Greedy
    public TransformFunction<TabularReferenceField, Action> tabularReferenceFieldButtonPreFetchAction() {
        return (source, ctx) -> {
            Action target = ctx.createTarget(Action.class, source, TABULAR_REFERENCE_FIELD_BUTTON_PRE_FETCH_ACTION);
            target.setName(EsmVisualElementExtensions.fqName(source) + "::TabularReferenceFieldButtonPreFetchAction");

            // ETL: t.actionDefinition = s.equivalent("TabularReferenceFieldButtonPreFetchActionDefinition")
            PreFetchActionDefinition actionDef = ctx.equivalent(source, TABULAR_REFERENCE_FIELD_BUTTON_PRE_FETCH_ACTION_DEFINITION);
            if (actionDef != null) {
                target.setActionDefinition(actionDef);
            }

            LOG.debug("TabularReferenceFieldButtonPreFetchAction: {}", target.getName());
            return target;
        };
    }

    /**
     * Guard for PreFetchActionDefinition - only for button type with single-valued relation (upper == 1).
     */
    public boolean isButtonTypeWithSingleValuedRelation(EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!isButtonType(eObject, ctx)) {
            return false;
        }
        TabularReferenceField source = (TabularReferenceField) eObject;
        var relationFeature = source.getRelationFeature();
        ReferenceTypedElement member = relationFeature != null ? relationFeature.getMember() : null;
        return member != null && member.getUpper() == 1;
    }

    // ==================== Helper Methods ====================

    /**
     * Add TabularReferenceField button to its parent UI container.
     * ETL: s.eContainer.uiContainer().children.add(t)
     */
    private void addToContainer(TabularReferenceField source, Button target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        EObject parent = source.eContainer();
        if (parent instanceof hu.blackbelt.judo.meta.esm.ui.VisualElement) {
            hu.blackbelt.judo.meta.ui.VisualElement uiContainer =
                hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions.getUiContainer(
                    (hu.blackbelt.judo.meta.esm.ui.VisualElement) parent, ctx);
            if (uiContainer instanceof hu.blackbelt.judo.meta.ui.Container) {
                ((hu.blackbelt.judo.meta.ui.Container) uiContainer).getChildren().add(target);
            }
        }
    }

    /**
     * Get the root visual element.
     */
    private static EObject getRoot(VisualElement self) {
        EObject current = self;
        while (current.eContainer() instanceof VisualElement) {
            current = current.eContainer();
        }
        return current;
    }
}
