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
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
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
 * Transformation rules for ESM OperationForm input pages.
 *
 * <p>ETL Source: transformations/ui/modules/ui/operationFormInput.etl</p>
 */
@TransformationContext(
    source = OperationForm.class,
    target = PageDefinition.class
)
public class OperationFormInputTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(OperationFormInputTransformations.class);

    public OperationFormInputTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Operation Unmapped Input Page Definition ====================

    @TransformRule(
        name = OPERATION_FORM_INPUT,
        description = "Transform ESM OperationForm to UI PageDefinition for unmapped input"
    )
    @Lazy
    @Greedy
    @Guard(method = "hasInputParameter")
    public TransformFunction<OperationForm, PageDefinition> operationUnmappedInputPageDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            PageDefinition target = ctx.createTarget(PageDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationUnmappedInputPageDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationUnmappedInputPageDefinition");

            LOG.debug("OperationUnmappedInputPageDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Unmapped Input Page Container ====================

    @TransformRule(
        name = "OperationUnmappedInputPageContainer",
        description = "Transform ESM OperationForm to UI PageContainer for unmapped input"
    )
    @Lazy
    @Greedy
    @Guard(method = "hasInputParameter")
    public TransformFunction<OperationForm, PageContainer> operationUnmappedInputPageContainer() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            PageContainer target = ctx.createTarget(PageContainer.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationUnmappedInputPageContainer");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::OperationUnmappedInputPageContainer");

            LOG.debug("OperationUnmappedInputPageContainer: {}", target.getName());
            return target;
        };
    }

    // ==================== Operation Unmapped Input Back Action Definition ====================

    @TransformRule(
        name = "OperationUnmappedInputBackActionDefinition",
        description = "Transform ESM OperationForm to UI BackActionDefinition for unmapped input"
    )
    @Lazy
    @Greedy
    @Guard(method = "hasInputParameter")
    public TransformFunction<OperationForm, BackActionDefinition> operationUnmappedInputBackActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            BackActionDefinition target = ctx.createTarget(BackActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/OperationUnmappedInputBackActionDefinition");
            target.setName(EsmVisualElementExtensions.fqName(source) + "::Back");

            LOG.debug("OperationUnmappedInputBackActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean hasInputParameter(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof OperationForm)) {
            return false;
        }
        OperationForm source = (OperationForm) eObject;
        return EsmOperationFormExtensions.hasInputParameter(source);
    }
}
