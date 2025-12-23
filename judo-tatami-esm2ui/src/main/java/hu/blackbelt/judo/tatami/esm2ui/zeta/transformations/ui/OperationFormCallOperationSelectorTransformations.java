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
import hu.blackbelt.judo.meta.esm.ui.OperationForm;
import hu.blackbelt.judo.meta.ui.CallOperationActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageDefinition;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmOperationFormExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.Lazy;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM OperationForm call operation selector.
 *
 * <p>ETL Source: transformations/ui/modules/ui/operationFormCallOperationSelector.etl</p>
 */
@TransformationContext(
    source = OperationForm.class,
    target = PageDefinition.class
)
public class OperationFormCallOperationSelectorTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(OperationFormCallOperationSelectorTransformations.class);

    public OperationFormCallOperationSelectorTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Operation Form Mapped Input Selector Call Operation Page Definition ====================

    @TransformRule(
        name = OPERATION_FORM_CALL_OPERATION_SELECTOR,
        description = "Transform ESM OperationForm to UI PageDefinition for selector"
    )
    @Lazy
    @Greedy
    @Guard(method = "hasSelectorInput")
    public TransformFunction<OperationForm, PageDefinition> operationFormMappedInputSelectorCallOperationPageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            PageDefinition target = ctx.createTarget(PageDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputSelectorCallOperationPageDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::SelectorPage");

            LOG.debug("OperationFormMappedInputSelectorCallOperationPageDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Form Mapped Input Selector Call Operation Page Container ====================

    @TransformRule(
        name = "OperationFormMappedInputSelectorCallOperationPageContainer",
        description = "Transform ESM OperationForm to UI PageContainer for selector"
    )
    @Lazy
    @Greedy
    @Guard(method = "hasSelectorInput")
    public TransformFunction<OperationForm, PageContainer> operationFormMappedInputSelectorCallOperationPageContainer() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            PageContainer target = ctx.createTarget(PageContainer.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputSelectorCallOperationPageContainer");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::SelectorPageContainer");

            LOG.debug("OperationFormMappedInputSelectorCallOperationPageContainer: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Form Mapped Input Call Selector Call Operation Action Definition ====================

    @TransformRule(
        name = "OperationFormMappedInputCallSelectorCallOperationActionDefinition",
        description = "Transform ESM OperationForm to UI CallOperationActionDefinition for selector"
    )
    @Lazy
    @Greedy
    @Guard(method = "hasSelectorInput")
    public TransformFunction<OperationForm, CallOperationActionDefinition> operationFormMappedInputCallSelectorCallOperationActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            CallOperationActionDefinition target = ctx.createTarget(CallOperationActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationFormMappedInputCallSelectorCallOperationActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::SelectorCallOperation");

            LOG.debug("OperationFormMappedInputCallSelectorCallOperationActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean hasSelectorInput(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OperationForm)) {
            return false;
        }
        OperationForm source = (OperationForm) eObject;
        return EsmOperationFormExtensions.hasSelectorInput(source);
    }
}
