package hu.blackbelt.judo.tatami.esm2ui.zeta.transformations.visualelement;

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
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.namespace.Package;
import hu.blackbelt.judo.meta.esm.structure.Class;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.ui.TransferObjectForm;
import hu.blackbelt.judo.meta.ui.ActionDefinition;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.CreateActionDefinition;
import hu.blackbelt.judo.meta.ui.GetTemplateActionDefinition;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageContainerType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmActorTypeExtensions;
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
 * Transformation rules for ESM TransferObjectForm to UI PageContainer and related elements.
 *
 * <p>ETL Source: transformations/ui/modules/visualelement/transferObjectForm.etl</p>
 */
@TransformationContext(
    source = TransferObjectForm.class,
    target = PageContainer.class
)
public class TransferObjectFormTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(TransferObjectFormTransformations.class);

    public TransferObjectFormTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Page Container ====================

    @TransformRule(
        name = TRANSFER_OBJECT_FORM_PAGE_CONTAINER,
        description = "Transform ESM TransferObjectForm to UI PageContainer"
    )
    @Guard(method = "formGuard")
    public TransformFunction<TransferObjectForm, PageContainer> transferObjectFormPageContainer() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            PageContainer target = ctx.createTarget(PageContainer.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectFormPageContainer");
            target.setName(fqName(getOwner(source)) + "::Form");
            target.setLabel(getUiLabel(source));
            target.setType(PageContainerType.FORM);

            // Set data element
            ClassType classType = ctx.equivalent(getOwner(source), ClassType.class);
            target.setDataElement(classType);

            // Add to application
            Application application = ctx.equivalent(actorType, Application.class);
            if (application != null) {
                application.getPageContainers().add(target);
            }

            LOG.debug("TransferObjectFormPageContainer: {}", target.getName());
            return target;
        };
    }

    // ==================== Back Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_FORM_BACK_ACTION_DEFINITION,
        description = "Transform TransferObjectForm to BackActionDefinition"
    )
    @Lazy
    @Greedy
    @Guard(method = "formGuard")
    public TransformFunction<TransferObjectForm, BackActionDefinition> transferObjectFormBackActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            BackActionDefinition target = ctx.createTarget(BackActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectFormBackActionDefinition");
            target.setName(fqName(getOwner(source)) + "::Form::Back");

            LOG.debug("TransferObjectFormBackActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Create Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_FORM_CREATE_ACTION_DEFINITION,
        description = "Transform TransferObjectForm to CreateActionDefinition"
    )
    @Lazy
    @Greedy
    @Guard(method = "formGuard")
    public TransformFunction<TransferObjectForm, CreateActionDefinition> transferObjectFormCreateActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            CreateActionDefinition target = ctx.createTarget(CreateActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectFormCreateActionDefinition");
            target.setName(fqName(getOwner(source)) + "::Form::Create");

            LOG.debug("TransferObjectFormCreateActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Get Template Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_FORM_GET_TEMPLATE_ACTION_DEFINITION,
        description = "Transform TransferObjectForm to GetTemplateActionDefinition"
    )
    @Lazy
    @Greedy
    @Guard(method = "formGuard")
    public TransformFunction<TransferObjectForm, GetTemplateActionDefinition> transferObjectFormGetTemplateActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            GetTemplateActionDefinition target = ctx.createTarget(GetTemplateActionDefinition.class);

            IdExtensions.setId(target, actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/TransferObjectFormGetTemplateActionDefinition");
            target.setName(fqName(getOwner(source)) + "::Form::GetTemplate");

            LOG.debug("TransferObjectFormGetTemplateActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean formGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof TransferObjectForm)) {
            return false;
        }
        TransferObjectForm source = (TransferObjectForm) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        TransferObjectType owner = getOwner(source);
        return owner != null && isGenerated(owner, actorType);
    }

    // ==================== Helper Methods ====================

    private TransferObjectType getOwner(TransferObjectForm form) {
        // The form is contained in a TransferObjectType
        EObject container = form.eContainer();
        if (container instanceof TransferObjectType) {
            return (TransferObjectType) container;
        }
        return null;
    }

    private boolean isGenerated(TransferObjectType type, ActorType actorType) {
        // Check if this transfer object type is part of the actor type's exposed types
        return EsmActorTypeExtensions.getTransferObjects(actorType).contains(type);
    }

    private String fqName(NamespaceElement element) {
        StringBuilder fqName = new StringBuilder(element.getName());
        EObject container = element.eContainer();
        while (container instanceof Package) {
            fqName.insert(0, ((Package) container).getName() + "::");
            container = container.eContainer();
        }
        return fqName.toString();
    }

    private String getUiLabel(TransferObjectForm form) {
        if (form.getLabel() != null && !form.getLabel().isEmpty()) {
            return form.getLabel();
        }
        return form.getName();
    }
}
