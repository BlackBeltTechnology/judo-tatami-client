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
import hu.blackbelt.judo.meta.esm.measure.MeasuredType;
import hu.blackbelt.judo.meta.esm.structure.Class;
import hu.blackbelt.judo.meta.esm.structure.DataFeature;
import hu.blackbelt.judo.meta.esm.type.BinaryType;
import hu.blackbelt.judo.meta.esm.type.BooleanType;
import hu.blackbelt.judo.meta.esm.type.DateType;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.esm.type.PasswordType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.TimeType;
import hu.blackbelt.judo.meta.esm.type.TimestampType;
import hu.blackbelt.judo.meta.esm.ui.BooleanWidget;
import hu.blackbelt.judo.meta.esm.ui.DataField;
import hu.blackbelt.judo.meta.esm.ui.EnumWidget;
import hu.blackbelt.judo.meta.esm.ui.TextWidget;
import hu.blackbelt.judo.meta.ui.BinaryTypeInput;
import hu.blackbelt.judo.meta.ui.Checkbox;
import hu.blackbelt.judo.meta.ui.DateInput;
import hu.blackbelt.judo.meta.ui.DateTimeInput;
import hu.blackbelt.judo.meta.ui.EnumerationCombo;
import hu.blackbelt.judo.meta.ui.EnumerationRadio;
import hu.blackbelt.judo.meta.ui.EnumerationToggleButtonbar;
import hu.blackbelt.judo.meta.ui.Formatted;
import hu.blackbelt.judo.meta.ui.Icon;
import hu.blackbelt.judo.meta.ui.NumericInput;
import hu.blackbelt.judo.meta.ui.PasswordInput;
import hu.blackbelt.judo.meta.ui.Switch;
import hu.blackbelt.judo.meta.ui.Placement;
import hu.blackbelt.judo.meta.ui.TextArea;
import hu.blackbelt.judo.meta.ui.TextInput;
import hu.blackbelt.judo.meta.ui.TimeInput;
import hu.blackbelt.judo.meta.ui.TrinaryLogicCombo;
import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.meta.ui.VisualElement;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.IdExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmClassExtensions;
import hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.esm.EsmVisualElementExtensions;
import hu.blackbelt.judo.zeta.annotation.Abstract;
import hu.blackbelt.judo.zeta.annotation.Extends;
import hu.blackbelt.judo.zeta.annotation.Greedy;
import hu.blackbelt.judo.zeta.annotation.Guard;
import hu.blackbelt.judo.zeta.annotation.TransformRule;
import hu.blackbelt.judo.zeta.annotation.TransformationContext;
import hu.blackbelt.judo.zeta.transformation.core.TransformFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static hu.blackbelt.judo.tatami.esm2ui.zeta.Esm2UiConstraintNames.*;

/**
 * Transformation rules for ESM DataField to various UI input types.
 *
 * <p>ETL Source: transformations/ui/modules/ui/dataField.etl</p>
 */
@TransformationContext(
    source = DataField.class,
    target = VisualElement.class
)
public class DataFieldTransformations {

    private static final Logger LOG = LoggerFactory.getLogger(DataFieldTransformations.class);

    public DataFieldTransformations() {
        // No-arg constructor required by TransformationRegistry
    }

    // ==================== Abstract DataField Visual Element ====================

    @TransformRule(
        name = ABSTRACT_DATA_FIELD_VISUAL_ELEMENT,
        description = "Abstract base transformation for DataField to VisualElement"
    )
    @Abstract
    public TransformFunction<DataField, VisualElement> abstractDataFieldVisualElement() {
        return (source, ctx) -> {
            VisualElement target = ctx.createTarget(VisualElement.class, source, ABSTRACT_DATA_FIELD_VISUAL_ELEMENT);
            
            setVisualProperties(target, source);

            // ETL: t.icon = s.equivalent("VisualElementIcon")
            // Uses the lazy VisualElementIcon rule - guard checks hasIcon
            Icon icon = ctx.equivalent(source, VISUAL_ELEMENT_ICON);
            if (icon != null) {
                target.setIcon(icon);
            }
            target.setSourceId(IdExtensions.getId(source));
            
            // Set attribute type
            // Note: DataField.getDataFeature() returns DataFeatureReference
            // For now, comment out this functionality until proper API is available
            /*
            if (source.getDataFeature() != null) {
                DataFeature dataFeature = (DataFeature) source.getDataFeature();
                DataFeature member = getMember(dataFeature);
                Class transferObjectType = getTransferObjectType(source);
                if (transferObjectType != null && member != null) {
                    ClassType classType = ctx.equivalent(transferObjectType, CLASS_TYPE);
                    AttributeType attrType = mapAttributeType(member, classType, ctx);
                    // Note: setAttributeType may not exist on VisualElement base class
                    // This would need to be set on specific subclasses if needed
                    // target.setAttributeType(attrType);
                }
            }
            */
            
            // Add annotations
            source.getAppliedAnnotations().forEach(annotation -> {
                hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation = 
                    ctx.equivalent(annotation, ANNOTATION);
                if (uiAnnotation != null) {
                    target.getAnnotations().add(uiAnnotation);
                }
            });
            
            return target;
        };
    }

    // ==================== Binary Type Input ====================

    @TransformRule(
        name = BINARY_TYPE_INPUT,
        description = "Transform ESM DataField with BinaryType to UI BinaryTypeInput"
    )
    @Greedy
    @Extends(ABSTRACT_DATA_FIELD_VISUAL_ELEMENT)
    @Guard(method = "isBinaryTypeInput")
    public TransformFunction<DataField, BinaryTypeInput> binaryTypeInput() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            BinaryTypeInput target = ctx.createTarget(BinaryTypeInput.class, source, BINARY_TYPE_INPUT);

            // Apply abstract visual properties with icon
            setVisualPropertiesWithIcon(target, source, ctx);

            addToContainer(source, target, ctx);

            // Set attributeType
            AttributeType attrType = mapAttributeTypeForDataField(source, ctx);
            if (attrType != null) {
                target.setAttributeType(attrType);
            }

            if (source.getTooltipText() != null) {
                target.setTooltipText(source.getTooltipText());
            }

            LOG.debug("BinaryTypeInput: {}", target.getName());
            return target;
        };
    }

    // ==================== Boolean Type Trinary Logic Combo ====================

    @TransformRule(
        name = BOOLEAN_TYPE_TRINARY_LOGIC_COMBO,
        description = "Transform ESM DataField with BooleanType to UI TrinaryLogicCombo"
    )
    @Greedy
    @Extends(ABSTRACT_DATA_FIELD_VISUAL_ELEMENT)
    @Guard(method = "isBooleanTypeCombo")
    public TransformFunction<DataField, TrinaryLogicCombo> booleanTypeTrinaryLogicCombo() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            TrinaryLogicCombo target = ctx.createTarget(TrinaryLogicCombo.class, source, BOOLEAN_TYPE_TRINARY_LOGIC_COMBO);

            setVisualPropertiesWithIcon(target, source, ctx);
            addToContainer(source, target, ctx);

            // Set attributeType
            AttributeType attrType = mapAttributeTypeForDataField(source, ctx);
            if (attrType != null) {
                target.setAttributeType(attrType);
            }

            if (source.getTooltipText() != null) {
                target.setTooltipText(source.getTooltipText());
            }

            LOG.debug("BooleanTypeTrinaryLogicCombo: {}", target.getName());
            return target;
        };
    }

    // ==================== Boolean Type Checkbox ====================

    @TransformRule(
        name = BOOLEAN_TYPE_CHECKBOX,
        description = "Transform ESM DataField with BooleanType to UI Checkbox"
    )
    @Greedy
    @Extends(ABSTRACT_DATA_FIELD_VISUAL_ELEMENT)
    @Guard(method = "isBooleanTypeCheckbox")
    public TransformFunction<DataField, Checkbox> booleanTypeCheckbox() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Checkbox target = ctx.createTarget(Checkbox.class, source, BOOLEAN_TYPE_CHECKBOX);

            setVisualPropertiesWithIcon(target, source, ctx);
            addToContainer(source, target, ctx);
            target.setValueLabelPlacement(convertPlacement(source.getValueLabelPlacement()));

            // Set attributeType
            AttributeType attrType = mapAttributeTypeForDataField(source, ctx);
            if (attrType != null) {
                target.setAttributeType(attrType);
            }

            LOG.debug("BooleanTypeCheckbox: {}", target.getName());
            return target;
        };
    }

    // ==================== Boolean Type Switch ====================

    @TransformRule(
        name = BOOLEAN_TYPE_SWITCH,
        description = "Transform ESM DataField with BooleanType and SWITCH widget to UI Switch"
    )
    @Greedy
    @Extends(ABSTRACT_DATA_FIELD_VISUAL_ELEMENT)
    @Guard(method = "isBooleanTypeSwitch")
    public TransformFunction<DataField, Switch> booleanTypeSwitch() {
        return (source, ctx) -> {
            Switch target = ctx.createTarget(Switch.class, source, BOOLEAN_TYPE_SWITCH);

            setVisualPropertiesWithIcon(target, source, ctx);
            addToContainer(source, target, ctx);

            AttributeType attrType = mapAttributeTypeForDataField(source, ctx);
            if (attrType != null) {
                target.setAttributeType(attrType);
            }

            if (source.getTooltipText() != null) {
                target.setTooltipText(source.getTooltipText());
            }

            LOG.debug("BooleanTypeSwitch: {}", target.getName());
            return target;
        };
    }

    // ==================== Date Type Input ====================

    @TransformRule(
        name = DATE_TYPE_INPUT,
        description = "Transform ESM DataField with DateType to UI DateInput"
    )
    @Greedy
    @Extends(ABSTRACT_DATA_FIELD_VISUAL_ELEMENT)
    @Guard(method = "isDateTypeInput")
    public TransformFunction<DataField, DateInput> dateTypeInput() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            DateInput target = ctx.createTarget(DateInput.class, source, DATE_TYPE_INPUT);

            setVisualPropertiesWithIcon(target, source, ctx);
            addToContainer(source, target, ctx);

            // Set attributeType
            AttributeType attrType = mapAttributeTypeForDataField(source, ctx);
            if (attrType != null) {
                target.setAttributeType(attrType);
            }

            // Set min/max value by
            if (source.getMinValueBy() != null) {
                AttributeType minAttr = mapAttributeTypeForDataFeature(source.getMinValueBy(), source, ctx);
                if (minAttr != null) {
                    target.setMinValueBy(minAttr);
                }
            }
            if (source.getMaxValueBy() != null) {
                AttributeType maxAttr = mapAttributeTypeForDataFeature(source.getMaxValueBy(), source, ctx);
                if (maxAttr != null) {
                    target.setMaxValueBy(maxAttr);
                }
            }

            if (source.getTooltipText() != null) {
                target.setTooltipText(source.getTooltipText());
            }

            LOG.debug("DateTypeInput: {}", target.getName());
            return target;
        };
    }

    // ==================== Enumeration Type Radio ====================

    @TransformRule(
        name = ENUMERATION_TYPE_RADIO,
        description = "Transform ESM DataField with EnumerationType to UI EnumerationRadio"
    )
    @Greedy
    @Extends(ABSTRACT_DATA_FIELD_VISUAL_ELEMENT)
    @Guard(method = "isEnumerationTypeRadio")
    public TransformFunction<DataField, EnumerationRadio> enumerationTypeRadio() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            EnumerationRadio target = ctx.createTarget(EnumerationRadio.class, source, ENUMERATION_TYPE_RADIO);

            setVisualPropertiesWithIcon(target, source, ctx);
            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/EnumerationTypeRadio";

            // Set attributeType
            AttributeType attrType = mapAttributeTypeForDataField(source, ctx);
            if (attrType != null) {
                target.setAttributeType(attrType);
            }

            // Add options for enum members
            // ETL: for (m in s.dataFeature.getMember().getDataType().members) { t.options.add(m.equivalentDiscriminated("EnumerationMemberOption", id)); }
            DataFeature member = getMember(source);
            if (member != null && member.getDataType() instanceof EnumerationType) {
                EnumerationType enumType = (EnumerationType) member.getDataType();
                for (hu.blackbelt.judo.meta.esm.type.EnumerationMember m : enumType.getMembers()) {
                    hu.blackbelt.judo.meta.ui.Option option =
                        ctx.equivalentDiscriminated(m, hu.blackbelt.judo.meta.ui.Option.class,
                            ENUMERATION_MEMBER_OPTION, id);
                    if (option != null) {
                        target.getOptions().add(option);
                    }
                }
            }

            if (source.getTooltipText() != null) {
                target.setTooltipText(source.getTooltipText());
            }

            addToContainer(source, target, ctx);
            LOG.debug("EnumerationTypeRadio: {}", target.getName());
            return target;
        };
    }

    // ==================== Enumeration Type Combo ====================

    @TransformRule(
        name = ENUMERATION_TYPE_COMBO,
        description = "Transform ESM DataField with EnumerationType to UI EnumerationCombo"
    )
    @Greedy
    @Extends(ABSTRACT_DATA_FIELD_VISUAL_ELEMENT)
    @Guard(method = "isEnumerationTypeCombo")
    public TransformFunction<DataField, EnumerationCombo> enumerationTypeCombo() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            EnumerationCombo target = ctx.createTarget(EnumerationCombo.class, source, ENUMERATION_TYPE_COMBO);

            setVisualPropertiesWithIcon(target, source, ctx);
            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/EnumerationTypeCombo";

            // Set attributeType
            AttributeType attrType = mapAttributeTypeForDataField(source, ctx);
            if (attrType != null) {
                target.setAttributeType(attrType);
            }

            // Add options for enum members
            // ETL: for (m in s.dataFeature.getMember().getDataType().members) { t.options.add(m.equivalentDiscriminated("EnumerationMemberOption", id)); }
            DataFeature member = getMember(source);
            if (member != null && member.getDataType() instanceof EnumerationType) {
                EnumerationType enumType = (EnumerationType) member.getDataType();
                for (hu.blackbelt.judo.meta.esm.type.EnumerationMember m : enumType.getMembers()) {
                    hu.blackbelt.judo.meta.ui.Option option =
                        ctx.equivalentDiscriminated(m, hu.blackbelt.judo.meta.ui.Option.class,
                            ENUMERATION_MEMBER_OPTION, id);
                    if (option != null) {
                        target.getOptions().add(option);
                    }
                }
            }

            if (source.getTooltipText() != null) {
                target.setTooltipText(source.getTooltipText());
            }

            addToContainer(source, target, ctx);
            LOG.debug("EnumerationTypeCombo: {}", target.getName());
            return target;
        };
    }

    // ==================== Numeric Type Input ====================

    @TransformRule(
        name = NUMERIC_TYPE_VISUAL_INPUT,
        description = "Transform ESM DataField with NumericType to UI NumericInput"
    )
    @Greedy
    @Extends(ABSTRACT_DATA_FIELD_VISUAL_ELEMENT)
    @Guard(method = "isNumericTypeInput")
    public TransformFunction<DataField, NumericInput> numericTypeVisualInput() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            NumericInput target = ctx.createTarget(NumericInput.class, source, NUMERIC_TYPE_VISUAL_INPUT);

            setVisualPropertiesWithIcon(target, source, ctx);
            addToContainer(source, target, ctx);

            // Set attributeType
            AttributeType attrType = mapAttributeTypeForDataField(source, ctx);
            if (attrType != null) {
                target.setAttributeType(attrType);
            }

            // Set formatValue
            target.setFormatValue(source.isFormatValue());

            if (source.getTooltipText() != null) {
                target.setTooltipText(source.getTooltipText());
            }

            LOG.debug("NumericTypeVisualInput: {}", target.getName());
            return target;
        };
    }

    // ==================== Measured Type Input ====================

    @TransformRule(
        name = MEASURED_TYPE_INPUT,
        description = "Transform ESM DataField with MeasuredType to UI NumericInput"
    )
    @Greedy
    @Extends(ABSTRACT_DATA_FIELD_VISUAL_ELEMENT)
    @Guard(method = "isMeasuredTypeInput")
    public TransformFunction<DataField, NumericInput> measuredTypeInput() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            NumericInput target = ctx.createTarget(NumericInput.class, source, MEASURED_TYPE_INPUT);

            setVisualPropertiesWithIcon(target, source, ctx);
            addToContainer(source, target, ctx);

            // Set attributeType
            AttributeType attrType = mapAttributeTypeForDataField(source, ctx);
            if (attrType != null) {
                target.setAttributeType(attrType);
            }

            LOG.debug("MeasuredTypeInput: {}", target.getName());
            return target;
        };
    }

    // ==================== String Type Text Input ====================

    @TransformRule(
        name = STRING_TYPE_TEXT_INPUT,
        description = "Transform ESM DataField with StringType to UI TextInput"
    )
    @Greedy
    @Extends(ABSTRACT_DATA_FIELD_VISUAL_ELEMENT)
    @Guard(method = "isStringTypeTextInput")
    public TransformFunction<DataField, TextInput> stringTypeTextInput() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            TextInput target = ctx.createTarget(TextInput.class, source, STRING_TYPE_TEXT_INPUT);

            setVisualPropertiesWithIcon(target, source, ctx);
            addToContainer(source, target, ctx);

            // Set attributeType
            AttributeType attrType = mapAttributeTypeForDataField(source, ctx);
            if (attrType != null) {
                target.setAttributeType(attrType);
            }

            // Set onBlur - ETL only sets when true (leaves unset/null otherwise)
            if (source.isOnBlur()) {
                target.setOnBlur(true);
            }

            // Set typeahead
            target.setIsTypeAheadField(source.isIsTypeAheadField());

            if (source.getTooltipText() != null) {
                target.setTooltipText(source.getTooltipText());
            }
            if (source.getSubTheme() != null) {
                target.setSubTheme(source.getSubTheme());
            }

            LOG.debug("StringTypeTextInput: {}", target.getName());
            return target;
        };
    }

    // ==================== String Type Text Area ====================

    @TransformRule(
        name = STRING_TYPE_TEXT_AREA,
        description = "Transform ESM DataField with StringType (multiline) to UI TextArea"
    )
    @Greedy
    @Extends(ABSTRACT_DATA_FIELD_VISUAL_ELEMENT)
    @Guard(method = "isStringTypeTextArea")
    public TransformFunction<DataField, TextArea> stringTypeTextArea() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            TextArea target = ctx.createTarget(TextArea.class, source, STRING_TYPE_TEXT_AREA);

            setVisualPropertiesWithIcon(target, source, ctx);
            addToContainer(source, target, ctx);

            // Set attributeType
            AttributeType attrType = mapAttributeTypeForDataField(source, ctx);
            if (attrType != null) {
                target.setAttributeType(attrType);
            }

            if (source.getTooltipText() != null) {
                target.setTooltipText(source.getTooltipText());
            }

            LOG.debug("StringTypeTextArea: {}", target.getName());
            return target;
        };
    }

    // ==================== Timestamp Type DateTime Input ====================

    @TransformRule(
        name = TIMESTAMP_TYPE_DATE_TIME_INPUT,
        description = "Transform ESM DataField with TimestampType to UI DateTimeInput"
    )
    @Greedy
    @Extends(ABSTRACT_DATA_FIELD_VISUAL_ELEMENT)
    @Guard(method = "isTimestampTypeInput")
    public TransformFunction<DataField, DateTimeInput> timestampTypeDateTimeInput() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            DateTimeInput target = ctx.createTarget(DateTimeInput.class, source, TIMESTAMP_TYPE_DATE_TIME_INPUT);

            setVisualPropertiesWithIcon(target, source, ctx);
            addToContainer(source, target, ctx);

            // Set attributeType
            AttributeType attrType = mapAttributeTypeForDataField(source, ctx);
            if (attrType != null) {
                target.setAttributeType(attrType);
            }

            // Set min/max value by
            if (source.getMinValueBy() != null) {
                AttributeType minAttr = mapAttributeTypeForDataFeature(source.getMinValueBy(), source, ctx);
                if (minAttr != null) {
                    target.setMinValueBy(minAttr);
                }
            }
            if (source.getMaxValueBy() != null) {
                AttributeType maxAttr = mapAttributeTypeForDataFeature(source.getMaxValueBy(), source, ctx);
                if (maxAttr != null) {
                    target.setMaxValueBy(maxAttr);
                }
            }

            if (source.getTooltipText() != null) {
                target.setTooltipText(source.getTooltipText());
            }

            LOG.debug("TimestampTypeDateTimeInput: {}", target.getName());
            return target;
        };
    }

    // ==================== Time Type Input ====================

    @TransformRule(
        name = TIME_TYPE_TIME_INPUT,
        description = "Transform ESM DataField with TimeType to UI TimeInput"
    )
    @Greedy
    @Extends(ABSTRACT_DATA_FIELD_VISUAL_ELEMENT)
    @Guard(method = "isTimeTypeInput")
    public TransformFunction<DataField, TimeInput> timeTypeTimeInput() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            TimeInput target = ctx.createTarget(TimeInput.class, source, TIME_TYPE_TIME_INPUT);

            setVisualPropertiesWithIcon(target, source, ctx);
            addToContainer(source, target, ctx);

            // Set attributeType
            AttributeType attrType = mapAttributeTypeForDataField(source, ctx);
            if (attrType != null) {
                target.setAttributeType(attrType);
            }

            // Set min/max value by
            if (source.getMinValueBy() != null) {
                AttributeType minAttr = mapAttributeTypeForDataFeature(source.getMinValueBy(), source, ctx);
                if (minAttr != null) {
                    target.setMinValueBy(minAttr);
                }
            }
            if (source.getMaxValueBy() != null) {
                AttributeType maxAttr = mapAttributeTypeForDataFeature(source.getMaxValueBy(), source, ctx);
                if (maxAttr != null) {
                    target.setMaxValueBy(maxAttr);
                }
            }

            if (source.getTooltipText() != null) {
                target.setTooltipText(source.getTooltipText());
            }

            LOG.debug("TimeTypeTypeTimeInput: {}", target.getName());
            return target;
        };
    }

    // ==================== Password Type Input ====================

    @TransformRule(
        name = PASSWORD_TYPE_INPUT,
        description = "Transform ESM DataField with PasswordType to UI PasswordInput"
    )
    @Greedy
    @Extends(ABSTRACT_DATA_FIELD_VISUAL_ELEMENT)
    @Guard(method = "isPasswordTypeInput")
    public TransformFunction<DataField, PasswordInput> passwordTypeInput() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            PasswordInput target = ctx.createTarget(PasswordInput.class, source, PASSWORD_TYPE_INPUT);

            setVisualPropertiesWithIcon(target, source, ctx);
            addToContainer(source, target, ctx);

            // Set attributeType
            AttributeType attrType = mapAttributeTypeForDataField(source, ctx);
            if (attrType != null) {
                target.setAttributeType(attrType);
            }

            if (source.getTooltipText() != null) {
                target.setTooltipText(source.getTooltipText());
            }

            LOG.debug("PasswordTypeInput: {}", target.getName());
            return target;
        };
    }

    // ==================== String Type Formatted ====================

    @TransformRule(
        name = STRING_TYPE_FORMATTED,
        description = "Transform ESM DataField with StringType and TEXT widget to UI Formatted"
    )
    @Greedy
    @Extends(ABSTRACT_DATA_FIELD_VISUAL_ELEMENT)
    @Guard(method = "isStringTypeFormatted")
    public TransformFunction<DataField, Formatted> stringTypeFormatted() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            Formatted target = ctx.createTarget(Formatted.class, source, STRING_TYPE_FORMATTED);

            setVisualPropertiesWithIcon(target, source, ctx);
            addToContainer(source, target, ctx);
            target.setFormat("%s");
            target.setIsMultiLine(source.isTextMultiLine());

            // Set attributeType
            AttributeType attrType = mapAttributeTypeForDataField(source, ctx);
            if (attrType != null) {
                target.setAttributeType(attrType);
            }

            LOG.debug("StringTypeFormatted: {}", target.getName());
            return target;
        };
    }

    // ==================== Enumeration Type Toggle Buttonbar ====================

    @TransformRule(
        name = ENUMERATION_TYPE_TOGGLE_BUTTONBAR,
        description = "Transform ESM DataField with EnumerationType and TOGGLE_BUTTONBAR widget to UI EnumerationToggleButtonbar"
    )
    @Greedy
    @Extends(ABSTRACT_DATA_FIELD_VISUAL_ELEMENT)
    @Guard(method = "isEnumerationTypeToggleButtonbar")
    public TransformFunction<DataField, EnumerationToggleButtonbar> enumerationTypeToggleButtonbar() {
        return (source, ctx) -> {
            ActorType actorType = ctx.getAttribute("actorType");

            EnumerationToggleButtonbar target = ctx.createTarget(EnumerationToggleButtonbar.class, source, ENUMERATION_TYPE_TOGGLE_BUTTONBAR);

            setVisualPropertiesWithIcon(target, source, ctx);
            addToContainer(source, target, ctx);
            String id = actorType.getName() + "/(esm/" + IdExtensions.getId(source) + ")/EnumerationTypeToggleButtonbar";

            // Set attributeType
            AttributeType attrType = mapAttributeTypeForDataField(source, ctx);
            if (attrType != null) {
                target.setAttributeType(attrType);
            }

            if (source.getTooltipText() != null) {
                target.setTooltipText(source.getTooltipText());
            }

            // Add options for enum members
            // ETL: for (m in s.dataFeature.getMember().getDataType().members) { t.options.add(m.equivalentDiscriminated("EnumerationMemberOption", id)); }
            DataFeature member = getMember(source);
            if (member != null && member.getDataType() instanceof EnumerationType) {
                EnumerationType enumType = (EnumerationType) member.getDataType();
                for (hu.blackbelt.judo.meta.esm.type.EnumerationMember m : enumType.getMembers()) {
                    hu.blackbelt.judo.meta.ui.Option option =
                        ctx.equivalentDiscriminated(m, hu.blackbelt.judo.meta.ui.Option.class,
                            ENUMERATION_MEMBER_OPTION, id);
                    if (option != null) {
                        target.getOptions().add(option);
                    }
                }
            }

            LOG.debug("EnumerationTypeToggleButtonbar: {}", target.getName());
            return target;
        };
    }

    // ==================== Guard Methods ====================

    public boolean isBinaryTypeInput(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataField)) {
            return false;
        }
        DataField source = (DataField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return isGenerated(source, actorType) && !isQuery(source) && 
            getDataType(source) instanceof BinaryType;
    }

    public boolean isBooleanTypeCombo(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataField)) {
            return false;
        }
        DataField source = (DataField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return isGenerated(source, actorType) && !isQuery(source) && 
            getDataType(source) instanceof BooleanType &&
            source.getBooleanWidget() == BooleanWidget.COMBO;
    }

    public boolean isBooleanTypeCheckbox(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataField)) {
            return false;
        }
        DataField source = (DataField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return isGenerated(source, actorType) && !isQuery(source) && 
            getDataType(source) instanceof BooleanType &&
            (source.getBooleanWidget() == null
                || (source.getBooleanWidget() != BooleanWidget.COMBO && source.getBooleanWidget() != BooleanWidget.SWITCH));
    }

    public boolean isBooleanTypeSwitch(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataField)) {
            return false;
        }
        DataField source = (DataField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return isGenerated(source, actorType) && !isQuery(source) &&
            getDataType(source) instanceof BooleanType &&
            source.getBooleanWidget() == BooleanWidget.SWITCH;
    }

    public boolean isDateTypeInput(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataField)) {
            return false;
        }
        DataField source = (DataField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return isGenerated(source, actorType) && !isQuery(source) && 
            getDataType(source) instanceof DateType;
    }

    public boolean isEnumerationTypeRadio(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataField)) {
            return false;
        }
        DataField source = (DataField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return source.getEnumWidget() == EnumWidget.RADIO &&
            isGenerated(source, actorType) && !isQuery(source) && 
            getDataType(source) instanceof EnumerationType;
    }

    public boolean isEnumerationTypeCombo(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataField)) {
            return false;
        }
        DataField source = (DataField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return (source.getEnumWidget() == null || source.getEnumWidget() == EnumWidget.COMBO) &&
            isGenerated(source, actorType) && !isQuery(source) && 
            getDataType(source) instanceof EnumerationType;
    }

    public boolean isNumericTypeInput(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataField)) {
            return false;
        }
        DataField source = (DataField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return isGenerated(source, actorType) && !isQuery(source) &&
            getDataType(source) instanceof NumericType &&
            !(getDataType(source) instanceof MeasuredType);
    }

    public boolean isMeasuredTypeInput(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataField)) {
            return false;
        }
        DataField source = (DataField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return isGenerated(source, actorType) && !isQuery(source) && 
            getDataType(source) instanceof MeasuredType;
    }

    public boolean isStringTypeTextInput(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataField)) {
            return false;
        }
        DataField source = (DataField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return isGenerated(source, actorType) && !isQuery(source) && 
            getDataType(source) instanceof StringType &&
            !source.isTextMultiLine() &&
            source.getTextWidget() != TextWidget.TEXT;
    }

    public boolean isStringTypeTextArea(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataField)) {
            return false;
        }
        DataField source = (DataField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return isGenerated(source, actorType) && !isQuery(source) && 
            getDataType(source) instanceof StringType &&
            source.isTextMultiLine() &&
            source.getTextWidget() != TextWidget.TEXT;
    }

    public boolean isTimestampTypeInput(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataField)) {
            return false;
        }
        DataField source = (DataField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return isGenerated(source, actorType) && !isQuery(source) && 
            getDataType(source) instanceof TimestampType;
    }

    public boolean isTimeTypeInput(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataField)) {
            return false;
        }
        DataField source = (DataField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return isGenerated(source, actorType) && !isQuery(source) && 
            getDataType(source) instanceof TimeType;
    }

    public boolean isPasswordTypeInput(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataField)) {
            return false;
        }
        DataField source = (DataField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return isGenerated(source, actorType) && !isQuery(source) &&
            getDataType(source) instanceof PasswordType;
    }

    public boolean isStringTypeFormatted(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataField)) {
            return false;
        }
        DataField source = (DataField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return isGenerated(source, actorType) && !isQuery(source) &&
            getDataType(source) instanceof StringType &&
            source.getTextWidget() == TextWidget.TEXT;
    }

    public boolean isEnumerationTypeToggleButtonbar(org.eclipse.emf.ecore.EObject eObject, hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (!(eObject instanceof DataField)) {
            return false;
        }
        DataField source = (DataField) eObject;
        ActorType actorType = ctx.getAttribute("actorType");
        return source.getEnumWidget() == EnumWidget.TOGGLE_BUTTONBAR &&
            isGenerated(source, actorType) && !isQuery(source) &&
            getDataType(source) instanceof EnumerationType;
    }

    // ==================== Helper Methods ====================

    private void setVisualProperties(VisualElement target, DataField source) {
        target.setName(source.getName());
        if (source.getLabel() != null) {
            target.setLabel(source.getLabel());
        }
        // Set layout properties
        target.setCol((double) source.getCol());
        target.setRow((double) source.getRow());
        // Set stretch and fit
        target.setStretch(asUiStretch(source.getStretch()));
        if (source.getFit() != null) {
            target.setFit(asUiFit(source.getFit()));
        }
        // Set customImplementation
        if (source.isCustomImplementation()) {
            target.setCustomImplementation(true);
        }
        // Set isInCard - ETL: t.isInCard = s.isInCard()
        target.setIsInCard(EsmVisualElementExtensions.isInCard(source));
        // Set onBlur - ETL: if (component.isOnBlur) { self.onBlur = true }
        if (source.isOnBlur()) {
            target.setOnBlur(true);
        }
    }

    private void setVisualPropertiesWithIcon(VisualElement target, DataField source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        setVisualProperties(target, source);
        // Set conditional visibility properties (enabledBy, hiddenBy) - ETL: setVisualProperties lines 40-46
        hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions.setConditionalProperties(
                target, source, ctx);
        // Get icon - ETL: s.equivalent("VisualElementIcon")
        Icon icon = ctx.equivalent(source, VISUAL_ELEMENT_ICON);
        target.setIcon(icon);
        target.setSourceId(IdExtensions.getId(source));

        // Copy annotations
        source.getAppliedAnnotations().forEach(annotation -> {
            hu.blackbelt.judo.meta.ui.data.Annotation uiAnnotation =
                ctx.equivalent(annotation, ANNOTATION);
            if (uiAnnotation != null) {
                target.getAnnotations().add(uiAnnotation);
            }
        });
    }

    /**
     * Add DataField to its parent UI container.
     * ETL: s.eContainer.uiContainer().children.add(t)
     */
    private void addToContainer(DataField source, VisualElement target,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        org.eclipse.emf.ecore.EObject parent = source.eContainer();
        if (parent instanceof hu.blackbelt.judo.meta.esm.ui.VisualElement) {
            hu.blackbelt.judo.meta.ui.VisualElement uiContainer =
                hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions.getUiContainer(
                    (hu.blackbelt.judo.meta.esm.ui.VisualElement) parent, ctx);
            if (uiContainer instanceof hu.blackbelt.judo.meta.ui.Container) {
                ((hu.blackbelt.judo.meta.ui.Container) uiContainer).getChildren().add(target);
            }
        }
    }

    private boolean isGenerated(DataField source, ActorType actorType) {
        // Check if the containing TransferObjectType is in actorType.getTransferObjects()
        Class transferObjectType = getTransferObjectType(source);
        if (transferObjectType == null) {
            return false;
        }
        if (transferObjectType instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
            return EsmClassExtensions.isGenerated(
                (hu.blackbelt.judo.meta.esm.structure.TransferObjectType) transferObjectType, actorType);
        }
        return false;
    }

    private boolean isQuery(DataField source) {
        DataFeature member = getMember(source);
        return member != null && member.isIsQuery();
    }

    private DataFeature getMember(DataField source) {
        hu.blackbelt.judo.meta.esm.structure.DataFeatureReference ref = source.getDataFeature();
        if (ref == null) return null;
        return ref.getMember();
    }

    private Class getTransferObjectType(DataField source) {
        // Navigate up to find the TransferObjectType
        org.eclipse.emf.ecore.EObject current = source.eContainer();
        while (current != null) {
            if (current instanceof hu.blackbelt.judo.meta.esm.structure.TransferObjectType) {
                return (Class) current;
            }
            current = current.eContainer();
        }
        return null;
    }

    private hu.blackbelt.judo.meta.esm.type.DataType getDataType(DataField source) {
        DataFeature member = getMember(source);
        return member != null ? member.getDataType() : null;
    }

    /**
     * Map the attributeType for a DataField to an AttributeType.
     * ETL equivalent: s.dataFeature.getMember().mapAttributeType(s.getTransferObjectType().equivalent("ClassType"))
     */
    private AttributeType mapAttributeTypeForDataFeature(DataFeature dataFeature, DataField source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        if (dataFeature == null) {
            return null;
        }
        // Get the ClassType for the TransferObjectType from the source DataField
        Class transferObjectType = getTransferObjectType(source);
        if (transferObjectType != null) {
            ClassType classType = ctx.equivalent(transferObjectType, CLASS_TYPE);
            if (classType != null) {
                // Look for the attribute by name in the ClassType
                String attrName = dataFeature.getName();
                for (AttributeType attr : classType.getAttributes()) {
                    if (attrName != null && attrName.equals(attr.getName())) {
                        return attr;
                    }
                }
            }
        }
        // Fallback: try direct equivalence
        try {
            return ctx.equivalent(dataFeature, ATTRIBUTE_TYPE);
        } catch (Exception e) {
            LOG.debug("Could not map attributeType for DataFeature: {}", dataFeature.getName());
            return null;
        }
    }

    private AttributeType mapAttributeTypeForDataField(DataField source,
            hu.blackbelt.judo.zeta.transformation.core.TransformationContext ctx) {
        DataFeature member = getMember(source);
        if (member == null) {
            return null;
        }

        // ETL: s.dataFeature.getMember().mapAttributeType(s.getTransferObjectType().equivalent("ClassType"))
        // Use full mapAttributeType with clone logic for cross-ClassType members
        hu.blackbelt.judo.meta.esm.structure.DataMember dataMember = member.getMember();
        Class transferObjectType = getTransferObjectType(source);
        if (dataMember != null && transferObjectType != null) {
            ClassType classType = ctx.equivalent(transferObjectType, CLASS_TYPE);
            if (classType != null) {
                return hu.blackbelt.judo.tatami.esm2ui.zeta.extensions.ui.UiVisualElementExtensions
                        .mapAttributeType(dataMember, classType, ctx);
            }
        }

        // Fallback: try direct equivalence
        try {
            return ctx.equivalent(member, ATTRIBUTE_TYPE);
        } catch (Exception e) {
            LOG.debug("Could not map attributeType for DataField: {}", source.getName());
            return null;
        }
    }

    private Placement convertPlacement(hu.blackbelt.judo.meta.esm.ui.Placement placement) {
        if (placement == null) {
            return Placement.DEFAULT;
        }
        switch (placement) {
            case DEFAULT:
                return Placement.DEFAULT;
            case START:
                return Placement.START;
            case END:
                return Placement.END;
            case TOP:
                return Placement.TOP;
            case BOTTOM:
                return Placement.BOTTOM;
            default:
                return Placement.DEFAULT;
        }
    }

    private hu.blackbelt.judo.meta.ui.Fit asUiFit(hu.blackbelt.judo.meta.esm.ui.Fit fit) {
        if (fit == null) {
            return hu.blackbelt.judo.meta.ui.Fit.LOOSE;
        }
        switch (fit) {
            case TIGHT:
                return hu.blackbelt.judo.meta.ui.Fit.TIGHT;
            case LOOSE:
                return hu.blackbelt.judo.meta.ui.Fit.LOOSE;
            default:
                return hu.blackbelt.judo.meta.ui.Fit.LOOSE;
        }
    }

    private hu.blackbelt.judo.meta.ui.Stretch asUiStretch(hu.blackbelt.judo.meta.esm.ui.Stretch stretch) {
        if (stretch == null) {
            return hu.blackbelt.judo.meta.ui.Stretch.BOTH;
        }
        switch (stretch) {
            case NONE:
                return hu.blackbelt.judo.meta.ui.Stretch.NONE;
            case HORIZONTAL:
                return hu.blackbelt.judo.meta.ui.Stretch.HORIZONTAL;
            case VERTICAL:
                return hu.blackbelt.judo.meta.ui.Stretch.VERTICAL;
            case BOTH:
                return hu.blackbelt.judo.meta.ui.Stretch.BOTH;
            default:
                return hu.blackbelt.judo.meta.ui.Stretch.BOTH;
        }
    }
}
