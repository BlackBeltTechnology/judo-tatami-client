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
import hu.blackbelt.judo.meta.esm.ui.TransferObjectView;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.BackActionDefinition;
import hu.blackbelt.judo.meta.ui.Button;
import hu.blackbelt.judo.meta.ui.ButtonGroup;
import hu.blackbelt.judo.meta.ui.CancelActionDefinition;
import hu.blackbelt.judo.meta.ui.DeleteActionDefinition;
import hu.blackbelt.judo.meta.ui.Flex;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.PageContainer;
import hu.blackbelt.judo.meta.ui.PageContainerType;
import hu.blackbelt.judo.meta.ui.RefreshActionDefinition;
import hu.blackbelt.judo.meta.ui.UpdateActionDefinition;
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
 * Transformation rules for ESM TransferObjectView to UI PageContainer and related elements.
 *
 * <p>ETL Source: transformations/ui/modules/visualelement/transferObjectView.etl</p>
 */
@TransformationContext(
    source = TransferObjectView.class,
    target = PageContainer.class
)
public class TransferObjectViewTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(TransferObjectViewTransformations.class);

    public TransferObjectViewTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Page Container ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_PAGE_CONTAINER,
        description = "Transform ESM TransferObjectView to UI PageContainer"
    )
    @Greedy
    @Guard(method = "viewGuard")
    public TransformFunction<TransferObjectView, PageContainer> transferObjectViewPageContainer() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            PageContainer target = ctx.createTarget(PageContainer.class, source, TRANSFER_OBJECT_VIEW_PAGE_CONTAINER);

            target.setName(fqName(source));
            target.setLabel(source.getLabel());
            target.setType(PageContainerType.VIEW);

            // ETL: t.dataElement = s.eContainer.equivalent("ClassType")
            ClassType classType = ctx.equivalent(getOwner(source), CLASS_TYPE);
            target.setDataElement(classType);

            // ETL: t.onInit = s.equivalent("TransferObjectViewRefreshActionDefinition")
            RefreshActionDefinition onInit = ctx.equivalent(source, TRANSFER_OBJECT_VIEW_REFRESH_ACTION_DEFINITION);
            target.setOnInit(onInit);

            // ETL: actorType.equivalent("Application").pageContainers.add(t)
            Application application = ctx.equivalent(actorType, APPLICATION);
            if (application != null) {
                application.getPageContainers().add(target);
            }

            // ETL: t.children.add(s.equivalent("TransferObjectViewVisualElement"))
            Flex flex = ctx.equivalent(source, TRANSFER_OBJECT_VIEW_VISUAL_ELEMENT);
            if (flex != null) {
                target.getChildren().add(flex);
            }

            // ETL: t.actionButtonGroups.add(s.equivalent("TransferObjectViewButtonGroup"))
            ButtonGroup buttonGroup = ctx.equivalent(source, TRANSFER_OBJECT_VIEW_BUTTON_GROUP);
            if (buttonGroup != null) {
                target.getActionButtonGroups().add(buttonGroup);
            }

            // Note: No need for viewContainerMap - consumers use ctx.equivalent(source, TRANSFER_OBJECT_VIEW_PAGE_CONTAINER)

            // ETL: t.generateVisualPropertiesHook = true (if defined)
            if (source.isGenerateVisualPropertiesHook()) {
                target.setGenerateVisualPropertiesHook(true);
            }

            // ETL: titleFrom handling
            if (source.getTitleFrom() == null || source.getTitleFrom() == hu.blackbelt.judo.meta.esm.ui.TitleFrom.LABEL) {
                target.setTitleFrom(hu.blackbelt.judo.meta.ui.TitleFrom.LABEL);
            } else {
                target.setTitleFrom(hu.blackbelt.judo.meta.ui.TitleFrom.ATTRIBUTE);
            }

            // ETL: if (t.titleFrom == ATTRIBUTE) t.titleAttribute = s.titleAttribute.getMember().mapAttributeType(s.titleAttribute.eContainer.equivalent("ClassType"))
            if (target.getTitleFrom() == hu.blackbelt.judo.meta.ui.TitleFrom.ATTRIBUTE && source.getTitleAttribute() != null) {
                hu.blackbelt.judo.meta.esm.structure.DataFeature titleDataFeature = source.getTitleAttribute();
                hu.blackbelt.judo.meta.esm.structure.DataMember member = titleDataFeature.getMember();
                if (member != null && titleDataFeature.eContainer() != null) {
                    hu.blackbelt.judo.meta.ui.data.ClassType titleClassType = ctx.equivalent(titleDataFeature.eContainer(), CLASS_TYPE);
                    if (titleClassType != null) {
                        String memberName = member.getName();
                        hu.blackbelt.judo.meta.ui.data.AttributeType attr = titleClassType.getAttributes().stream()
                                .filter(a -> memberName.equals(a.getName()))
                                .findFirst()
                                .orElse(null);
                        // ETL fallback: if not found in classType.attributes, use member.equivalent("AttributeType")
                        if (attr == null) {
                            attr = ctx.equivalent(member, ATTRIBUTE_TYPE);
                        }
                        if (attr != null) {
                            target.setTitleAttribute(attr);
                        }
                    }
                }
            }

            // ETL: for (dataFeature in s.additionalMaskFeatures) {
            //          var attributeType = dataFeature.getMember().mapAttributeType(s.eContainer.equivalent("ClassType"));
            //          t.additionalMaskAttributes.add(attributeType);
            //      }
            if (source.getAdditionalMaskFeatures() != null && classType != null) {
                LOG.debug("additionalMaskFeatures loop: view={}, classType={}, count={}",
                    source.getName(), classType.getName(), source.getAdditionalMaskFeatures().size());
                for (var dataFeatureRef : source.getAdditionalMaskFeatures()) {
                    hu.blackbelt.judo.meta.esm.structure.DataMember member = dataFeatureRef.getMember();
                    if (member != null) {
                        // ETL: dataFeature.getMember().mapAttributeType(s.eContainer.equivalent("ClassType"))
                        // Must use full mapAttributeType with clone logic for cross-ClassType members
                        hu.blackbelt.judo.meta.ui.data.AttributeType attr =
                                hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions
                                        .mapAttributeType(member, classType, ctx);
                        if (attr != null) {
                            target.getAdditionalMaskAttributes().add(attr);
                        }
                    }
                }
            }

            // ETL: t.annotations.addAll(s.getAnnotations())
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = ctx.equivalent(annotation, ANNOTATION);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });

            LOG.debug("TransferObjectViewPageContainer: {}", target.getName());
            return target;
        };
    }

    // ==================== Visual Element (Flex) ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_VISUAL_ELEMENT,
        description = "Transform TransferObjectView to Flex visual element",
        targetTypes = Flex.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectView, Flex> transferObjectViewVisualElement() {
        return (source, ctx) -> {
            Flex target = ctx.createTarget(Flex.class, source, TRANSFER_OBJECT_VIEW_VISUAL_ELEMENT);

            Integer applicationColumns = ctx.getAttribute("applicationColumns");
            if (applicationColumns == null) applicationColumns = 12;

            // ETL: extends AbstractContainerVisualElement
            target.setName(source.getName());
            target.setLabel(null);
            target.setSourceId(EsmVisualElementExtensions.getID(source));
            target.setCol(applicationColumns.doubleValue());
            target.setStretch(hu.blackbelt.judo.meta.ui.Stretch.BOTH);

            // Map layout direction
            if (source.getEffectiveLayout() == hu.blackbelt.judo.meta.esm.ui.Layout.HORIZONTAL) {
                target.setDirection(hu.blackbelt.judo.meta.ui.Axis.HORIZONTAL);
            } else if (source.getEffectiveLayout() == hu.blackbelt.judo.meta.esm.ui.Layout.VERTICAL) {
                target.setDirection(hu.blackbelt.judo.meta.ui.Axis.VERTICAL);
            }

            // Map justify -> mainAxisAlignment
            if (source.getEffectiveJustify() == hu.blackbelt.judo.meta.esm.ui.Justify.START) {
                target.setMainAxisAlignment(hu.blackbelt.judo.meta.ui.MainAxisAlignment.START);
            } else if (source.getEffectiveJustify() == hu.blackbelt.judo.meta.esm.ui.Justify.END) {
                target.setMainAxisAlignment(hu.blackbelt.judo.meta.ui.MainAxisAlignment.END);
            } else if (source.getEffectiveJustify() == hu.blackbelt.judo.meta.esm.ui.Justify.SPACE_AROUND) {
                target.setMainAxisAlignment(hu.blackbelt.judo.meta.ui.MainAxisAlignment.SPACEAROUND);
            } else if (source.getEffectiveJustify() == hu.blackbelt.judo.meta.esm.ui.Justify.SPACE_BETWEEN) {
                target.setMainAxisAlignment(hu.blackbelt.judo.meta.ui.MainAxisAlignment.SPACEBETWEEN);
            } else {
                target.setMainAxisAlignment(hu.blackbelt.judo.meta.ui.MainAxisAlignment.CENTER);
            }

            // Map align -> crossAxisAlignment
            if (source.getEffectiveAlign() == hu.blackbelt.judo.meta.esm.ui.Align.END) {
                target.setCrossAxisAlignment(hu.blackbelt.judo.meta.ui.CrossAxisAlignment.END);
            } else if (source.getEffectiveAlign() == hu.blackbelt.judo.meta.esm.ui.Align.STRETCH) {
                target.setCrossAxisAlignment(hu.blackbelt.judo.meta.ui.CrossAxisAlignment.STRETCH);
            } else if (source.getEffectiveAlign() == hu.blackbelt.judo.meta.esm.ui.Align.CENTER) {
                target.setCrossAxisAlignment(hu.blackbelt.judo.meta.ui.CrossAxisAlignment.CENTER);
            } else {
                target.setCrossAxisAlignment(hu.blackbelt.judo.meta.ui.CrossAxisAlignment.START);
            }

            // ETL container.etl lines 68-73: Override crossAxisAlignment to STRETCH
            if (source.getEffectiveLayout() == hu.blackbelt.judo.meta.esm.ui.Layout.HORIZONTAL
                    && !source.getComponents().isEmpty()
                    && source.getComponents().stream().allMatch(c -> c.isVerticalGrow())) {
                target.setCrossAxisAlignment(hu.blackbelt.judo.meta.ui.CrossAxisAlignment.STRETCH);
            }
            if (source.getEffectiveLayout() == hu.blackbelt.judo.meta.esm.ui.Layout.VERTICAL
                    && !source.getComponents().isEmpty()
                    && source.getComponents().stream().allMatch(c -> c.isHorizontalGrow())) {
                target.setCrossAxisAlignment(hu.blackbelt.judo.meta.ui.CrossAxisAlignment.STRETCH);
            }

            // Frame
            if (source.isFrame()) {
                hu.blackbelt.judo.meta.ui.Frame frame = ctx.equivalent(source, "ContainerFrame");
                if (frame != null) {
                    target.setFrame(frame);
                }
            }

            LOG.debug("TransferObjectViewVisualElement: {}", target.getName());
            return target;
        };
    }

    // ==================== Back Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_BACK_ACTION_DEFINITION,
        description = "Transform TransferObjectView to BackActionDefinition",
        targetTypes = BackActionDefinition.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectView, BackActionDefinition> transferObjectViewBackActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            BackActionDefinition target = ctx.createTarget(BackActionDefinition.class, source, TRANSFER_OBJECT_VIEW_BACK_ACTION_DEFINITION);

            target.setName(fqName(source) + "::Back");
            target.setSourceId(EsmVisualElementExtensions.getID(source));

            LOG.debug("TransferObjectViewBackActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Refresh Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_REFRESH_ACTION_DEFINITION,
        description = "Transform TransferObjectView to RefreshActionDefinition",
        targetTypes = RefreshActionDefinition.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectView, RefreshActionDefinition> transferObjectViewRefreshActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            RefreshActionDefinition target = ctx.createTarget(RefreshActionDefinition.class, source, TRANSFER_OBJECT_VIEW_REFRESH_ACTION_DEFINITION);

            target.setName(fqName(source) + "::Refresh");
            target.setSourceId(EsmVisualElementExtensions.getID(source));

            LOG.debug("TransferObjectViewRefreshActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Update Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_UPDATE_ACTION_DEFINITION,
        description = "Transform TransferObjectView to UpdateActionDefinition",
        targetTypes = UpdateActionDefinition.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectView, UpdateActionDefinition> transferObjectViewUpdateActionDefinition() {
        return (source, ctx) -> {
            UpdateActionDefinition target = ctx.createTarget(UpdateActionDefinition.class, source, TRANSFER_OBJECT_VIEW_UPDATE_ACTION_DEFINITION);

            target.setName(fqName(source) + "::Update");
            target.setSourceId(EsmVisualElementExtensions.getID(source));

            // ETL: if (s.autoCloseOnSave.isDefined()) { t.autoCloseOnSave = s.autoCloseOnSave; }
            if (source.isAutoCloseOnSave()) {
                target.setAutoCloseOnSave(source.isAutoCloseOnSave());
            }

            LOG.debug("TransferObjectViewUpdateActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Cancel Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_CANCEL_ACTION_DEFINITION,
        description = "Transform TransferObjectView to CancelActionDefinition",
        targetTypes = CancelActionDefinition.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectView, CancelActionDefinition> transferObjectViewCancelActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            CancelActionDefinition target = ctx.createTarget(CancelActionDefinition.class, source, TRANSFER_OBJECT_VIEW_CANCEL_ACTION_DEFINITION);

            target.setName(fqName(source) + "::Cancel");
            target.setSourceId(EsmVisualElementExtensions.getID(source));

            LOG.debug("TransferObjectViewCancelActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Delete Action Definition ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_DELETE_ACTION_DEFINITION,
        description = "Transform TransferObjectView to DeleteActionDefinition",
        targetTypes = DeleteActionDefinition.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectView, DeleteActionDefinition> transferObjectViewDeleteActionDefinition() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");
            
            DeleteActionDefinition target = ctx.createTarget(DeleteActionDefinition.class, source, TRANSFER_OBJECT_VIEW_DELETE_ACTION_DEFINITION);

            target.setName(fqName(source) + "::Delete");
            target.setSourceId(EsmVisualElementExtensions.getID(source));

            LOG.debug("TransferObjectViewDeleteActionDefinition: {}", target.getName());
            return target;
        };
    }

    // ==================== Back Button Icon ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_BACK_BUTTON_ICON,
        description = "Transform TransferObjectView to Back Button Icon",
        targetTypes = Icon.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectView, Icon> transferObjectViewBackButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_VIEW_BACK_BUTTON_ICON);
            target.setIconName("arrow-left");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectViewBackButtonIcon: {}", target.getName());
            return target;
        };
    }

    // ==================== Back Button ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_BACK_BUTTON,
        description = "Transform TransferObjectView to Back Button",
        targetTypes = Button.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectView, Button> transferObjectViewBackButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_VIEW_BACK_BUTTON);
            target.setName(fqName(source) + "::Back");
            target.setLabel("Back");
            // ETL: t.buttonStyle = "text"
            target.setButtonStyle("text");

            // Set icon - ETL: s.equivalent("TransferObjectViewBackButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_VIEW_BACK_BUTTON_ICON);
            target.setIcon(icon);

            // Set action definition - ETL: s.equivalent("TransferObjectViewBackActionDefinition")
            BackActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_VIEW_BACK_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectViewBackButton: {}", target.getName());
            return target;
        };
    }

    // ==================== Refresh Button Icon ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_REFRESH_BUTTON_ICON,
        description = "Transform TransferObjectView to Refresh Button Icon",
        targetTypes = Icon.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectView, Icon> transferObjectViewRefreshButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_VIEW_REFRESH_BUTTON_ICON);
            target.setIconName("refresh");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectViewRefreshButtonIcon: {}", target.getName());
            return target;
        };
    }

    // ==================== Refresh Button ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_REFRESH_BUTTON,
        description = "Transform TransferObjectView to Refresh Button",
        targetTypes = Button.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectView, Button> transferObjectViewRefreshButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_VIEW_REFRESH_BUTTON);
            target.setName(fqName(source) + "::Refresh");
            target.setLabel("Refresh");
            // ETL: t.buttonStyle = "contained"
            target.setButtonStyle("contained");

            // Set icon - ETL: s.equivalent("TransferObjectViewRefreshButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_VIEW_REFRESH_BUTTON_ICON);
            target.setIcon(icon);

            // Set action definition - ETL: s.equivalent("TransferObjectViewRefreshActionDefinition")
            RefreshActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_VIEW_REFRESH_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectViewRefreshButton: {}", target.getName());
            return target;
        };
    }

    // ==================== Delete Button Icon ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_DELETE_BUTTON_ICON,
        description = "Transform TransferObjectView to Delete Button Icon",
        targetTypes = Icon.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectView, Icon> transferObjectViewDeleteButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_VIEW_DELETE_BUTTON_ICON);
            target.setIconName("delete_forever");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectViewDeleteButtonIcon: {}", target.getName());
            return target;
        };
    }

    // ==================== Delete Button ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_DELETE_BUTTON,
        description = "Transform TransferObjectView to Delete Button",
        targetTypes = Button.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectView, Button> transferObjectViewDeleteButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_VIEW_DELETE_BUTTON);
            target.setName(fqName(source) + "::Delete");
            target.setLabel("Delete");
            // ETL: t.buttonStyle = "contained"
            target.setButtonStyle("contained");

            // Set icon - ETL: s.equivalent("TransferObjectViewDeleteButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_VIEW_DELETE_BUTTON_ICON);
            target.setIcon(icon);

            // Set action definition - ETL: s.equivalent("TransferObjectViewDeleteActionDefinition")
            DeleteActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_VIEW_DELETE_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectViewDeleteButton: {}", target.getName());
            return target;
        };
    }

    // ==================== Cancel Button Icon ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_CANCEL_BUTTON_ICON,
        description = "Transform TransferObjectView to Cancel Button Icon",
        targetTypes = Icon.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectView, Icon> transferObjectViewCancelButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_VIEW_CANCEL_BUTTON_ICON);
            target.setIconName("cancel");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectViewCancelButtonIcon: {}", target.getName());
            return target;
        };
    }

    // ==================== Cancel Button ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_CANCEL_BUTTON,
        description = "Transform TransferObjectView to Cancel Button",
        targetTypes = Button.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectView, Button> transferObjectViewCancelButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_VIEW_CANCEL_BUTTON);
            target.setName(fqName(source) + "::Cancel");
            target.setLabel("Cancel");
            // ETL: t.buttonStyle = "text"
            target.setButtonStyle("text");

            // Set icon - ETL: s.equivalent("TransferObjectViewCancelButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_VIEW_CANCEL_BUTTON_ICON);
            target.setIcon(icon);

            // Set action definition - ETL: s.equivalent("TransferObjectViewCancelActionDefinition")
            CancelActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_VIEW_CANCEL_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectViewCancelButton: {}", target.getName());
            return target;
        };
    }

    // ==================== Update Button Icon ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_UPDATE_BUTTON_ICON,
        description = "Transform TransferObjectView to Update Button Icon",
        targetTypes = Icon.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectView, Icon> transferObjectViewUpdateButtonIcon() {
        return (source, ctx) -> {
            Icon target = ctx.createTarget(Icon.class, source, TRANSFER_OBJECT_VIEW_UPDATE_BUTTON_ICON);
            target.setIconName("content-save");
            target.setName(source.getName() + "::Icon");
            LOG.debug("TransferObjectViewUpdateButtonIcon: {}", target.getName());
            return target;
        };
    }

    // ==================== Update Button ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_UPDATE_BUTTON,
        description = "Transform TransferObjectView to Update Button",
        targetTypes = Button.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectView, Button> transferObjectViewUpdateButton() {
        return (source, ctx) -> {
            Button target = ctx.createTarget(Button.class, source, TRANSFER_OBJECT_VIEW_UPDATE_BUTTON);
            target.setName(fqName(source) + "::Update");
            target.setLabel("Save");
            // ETL: t.buttonStyle = "contained"
            target.setButtonStyle("contained");

            // Set icon - ETL: s.equivalent("TransferObjectViewUpdateButtonIcon")
            Icon icon = ctx.equivalent(source, TRANSFER_OBJECT_VIEW_UPDATE_BUTTON_ICON);
            target.setIcon(icon);

            // Set action definition - ETL: s.equivalent("TransferObjectViewUpdateActionDefinition")
            UpdateActionDefinition actionDef = ctx.equivalent(source, TRANSFER_OBJECT_VIEW_UPDATE_ACTION_DEFINITION);
            target.setActionDefinition(actionDef);

            addSourceAnnotations(target, source, ctx);
            LOG.debug("TransferObjectViewUpdateButton: {}", target.getName());
            return target;
        };
    }

    // ==================== Button Group ====================

    @TransformRule(
        name = TRANSFER_OBJECT_VIEW_BUTTON_GROUP,
        description = "Transform TransferObjectView to ButtonGroup for page actions",
        targetTypes = ButtonGroup.class
    )
    @Lazy
    @Greedy
    public TransformFunction<TransferObjectView, ButtonGroup> transferObjectViewButtonGroup() {
        return (source, ctx) -> {
            ButtonGroup target = ctx.createTarget(ButtonGroup.class, source, TRANSFER_OBJECT_VIEW_BUTTON_GROUP);

            target.setName(fqName(source) + "::PageActions");
            target.setLabel("Actions");

            // Add buttons via equivalent() - ETL pattern
            Button backButton = ctx.equivalent(source, TRANSFER_OBJECT_VIEW_BACK_BUTTON);
            if (backButton != null) target.getButtons().add(backButton);

            Button refreshButton = ctx.equivalent(source, TRANSFER_OBJECT_VIEW_REFRESH_BUTTON);
            if (refreshButton != null) target.getButtons().add(refreshButton);

            Button deleteButton = ctx.equivalent(source, TRANSFER_OBJECT_VIEW_DELETE_BUTTON);
            if (deleteButton != null) target.getButtons().add(deleteButton);

            Button cancelButton = ctx.equivalent(source, TRANSFER_OBJECT_VIEW_CANCEL_BUTTON);
            if (cancelButton != null) target.getButtons().add(cancelButton);

            Button updateButton = ctx.equivalent(source, TRANSFER_OBJECT_VIEW_UPDATE_BUTTON);
            if (updateButton != null) target.getButtons().add(updateButton);

            LOG.debug("TransferObjectViewButtonGroup: {} buttons={}", target.getName(), target.getButtons().size());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean viewGuard(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof TransferObjectView)) {
            return false;
        }
        TransferObjectView source = (TransferObjectView) eObject;
        // ETL guard: s.components.size() > 0 and s.eContainer.isGenerated()
        if (source.getComponents().isEmpty()) {
            return false;
        }
        ActorType actorType = ctx.getAttribute("actorType");
        TransferObjectType owner = getOwner(source);
        return owner != null && isGenerated(owner, actorType);
    }

    // ==================== Helper Methods ====================

    private TransferObjectType getOwner(TransferObjectView view) {
        // The view is contained in a TransferObjectType
        EObject container = view.eContainer();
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

    /**
     * Get the fully qualified name for a TransferObjectView.
     * This follows the ETL pattern: container.fqName() + "::" + self.name
     */
    private String fqName(TransferObjectView view) {
        TransferObjectType owner = getOwner(view);
        if (owner == null) {
            return view.getName();
        }
        return fqName(owner) + "::" + view.getName();
    }

    private String getUiLabel(TransferObjectView view) {
        if (view.getLabel() != null && !view.getLabel().isEmpty()) {
            return view.getLabel();
        }
        return view.getName();
    }

    /**
     * ETL: AbstractVisualElement abstract rule propagates t.annotations.addAll(s.getAnnotations()).
     * Zeta button rules don't use @Extends, so we propagate manually.
     */
    private void addSourceAnnotations(Button target, TransferObjectView source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        source.getAppliedAnnotations().forEach(annotation -> {
            hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = ctx.equivalent(annotation, ANNOTATION);
            if (uiAnnotation != null) {
                target.getAnnotations().add(uiAnnotation);
            }
        });
    }

}
