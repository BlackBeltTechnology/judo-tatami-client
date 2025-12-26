package hu.blackbelt.judo.tatami.esm2ui.zeta.extensions;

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

import hu.blackbelt.judo.meta.ui.UiFactory;
import hu.blackbelt.judo.meta.ui.data.DataFactory;
import hu.blackbelt.judo.zeta.transformation.core.TransformationContext;
import org.eclipse.emf.ecore.EObject;

/**
 * Factory utility for creating target UI elements from multiple EPackages.
 * The UI model has two packages:
 * - UiPackage: Application, Page, Button, etc.
 * - DataPackage: ClassType, AttributeType, RelationType, etc.
 *
 * This utility provides a unified way to create elements from either package.
 */
public final class TargetFactory {

    private TargetFactory() {
        // Utility class
    }

    /**
     * Create a target element from the appropriate factory.
     * Falls back to the context's createTarget for UiPackage elements.
     *
     * @param ctx  the transformation context
     * @param type the target type class
     * @param <T>  the target type
     * @return the created target instance
     */
    @SuppressWarnings("unchecked")
    public static <T extends EObject> T create(TransformationContext ctx, Class<T> type) {
        // Check if it's a DataPackage class
        String packageName = type.getPackage().getName();
        if (packageName.equals("hu.blackbelt.judo.meta.ui.data")) {
            return createDataElement(type);
        }
        // Use context's createTarget for UiPackage classes
        return ctx.createTarget(type);
    }

    /**
     * Create a DataPackage element using the DataFactory.
     */
    @SuppressWarnings("unchecked")
    private static <T extends EObject> T createDataElement(Class<T> type) {
        DataFactory factory = DataFactory.eINSTANCE;
        String typeName = type.getSimpleName();

        // Map class names to factory methods
        switch (typeName) {
            case "ClassType":
                return (T) factory.createClassType();
            case "AttributeType":
                return (T) factory.createAttributeType();
            case "RelationType":
                return (T) factory.createRelationType();
            case "OperationType":
                return (T) factory.createOperationType();
            case "EnumerationType":
                return (T) factory.createEnumerationType();
            case "EnumerationMember":
                return (T) factory.createEnumerationMember();
            case "Annotation":
                return (T) factory.createAnnotation();
            case "MimeType":
                return (T) factory.createMimeType();
            default:
                throw new IllegalArgumentException("Unknown DataPackage type: " + typeName);
        }
    }
}
