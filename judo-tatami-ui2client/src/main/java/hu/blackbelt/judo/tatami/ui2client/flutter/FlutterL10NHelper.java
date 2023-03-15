package hu.blackbelt.judo.tatami.ui2client.flutter;

/*-
 * #%L
 * Judo :: Tatami :: Ui2Client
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

import com.google.common.collect.Streams;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.LabeledElement;
import hu.blackbelt.judo.meta.ui.data.EnumerationMember;
import hu.blackbelt.judo.meta.ui.data.EnumerationType;
import lombok.Builder;
import lombok.Getter;
import org.eclipse.emf.ecore.EObject;

import java.util.*;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.tatami.ui2client.flutter.FlutterHelper.path;
import static java.util.Spliterator.ORDERED;
import static java.util.Spliterators.spliteratorUnknownSize;
import static java.util.stream.StreamSupport.stream;

public class FlutterL10NHelper {

    public static List<L10N> reservedLabels(Application application) {

        return Arrays.asList(
                L10N.builder()
                        .name("MISSING_IDENTIFIER_OF_BOUND_OPERATION")
                        .message("Missing object ID of operation.")
                        .description("Missing signed identifier (HTTP header) of bound operation.")
                        .build(),

                L10N.builder()
                        .name("TOO_FEW_PARAMETERS")
                        .message("Too few items in parameter.")
                        .argsDefs(new String[] {"String feature", "String size"})
                        .args(new String[]{"feature", "size"})
                        .description("Parameter (name is returned in location field) needs a collection, request contains too few items.")
                        .build(),

                L10N.builder()
                        .name("TOO_MANY_PARAMETERS")
                        .message("Too many items in parameter.")
                        .argsDefs(new String[] {"String feature", "String size"})
                        .args(new String[]{"feature", "size"})
                        .description("Parameter (name is returned in location field) needs a collection, request container too many items.")
                        .build(),

                L10N.builder()
                        .name("NULL_PARAMETER_ITEM_IS_NOT_SUPPORTED")
                        .message("Null item is not supported.")
                        .argsDefs(new String[] {"String feature"})
                        .args(new String[]{"feature"})
                        .description("Null item is not accepted as collection parameter item.")
                        .build(),

                L10N.builder()
                        .name("MISSING_REQUIRED_PARAMETER")
                        .message("Missing required parameter.")
                        .argsDefs(new String[] {"String feature"})
                        .args(new String[]{"feature"})
                        .description("A required single parameter (name is returned in location field) " +
                                "is missing from request.")
                        .build(),

                L10N.builder()
                        .name("CONVERSION_FAILED")
                        .message("Conversion failed.")
                        .argsDefs(new String[] {"String feature", "String value"})
                        .args(new String[]{"feature", "value"})
                        .description("Failed to convert attribute value to the expected type. Path expression is " +
                                "returned in location field.")
                        .build(),

                L10N.builder()
                        .name("TOO_FEW_ITEMS")
                        .message("Too few items in relation.")
                        .argsDefs(new String[] {"String feature", "String size"})
                        .args(new String[]{"feature", "size"})
                        .description("Relation (path expression is returned in location field) needs a collection, " +
                                "request contains too few items.")
                        .build(),

                L10N.builder()
                        .name("TOO_MANY_ITEMS")
                        .message("Too many items in relation.")
                        .argsDefs(new String[] {"String feature", "String size"})
                        .args(new String[]{"feature", "size"})
                        .description("Relation (path expression is returned in location field) needs a collection, " +
                                "request container too many items.")
                        .build(),

                L10N.builder()
                        .name("NULL_ITEM_IS_NOT_SUPPORTED")
                        .message("Null item is not supported.")
                        .argsDefs(new String[] {"String feature"})
                        .args(new String[]{"feature"})
                        .description("Null item is not accepted as collection relation item.")
                        .build(),

                L10N.builder()
                        .name("INVALID_CONTENT")
                        .message("Invalid content.")
                        .argsDefs(new String[] {"String feature"})
                        .args(new String[]{"feature"})
                        .description("Content is invalid (collection instead of single value or unknown collection).")
                        .build(),

                L10N.builder()
                        .name("MISSING_REQUIRED_RELATION")
                        .message("Missing required relation.")
                        .argsDefs(new String[] {"String feature"})
                        .args(new String[]{"feature"})
                        .description("A required single relation (path expression is returned in location field) " +
                                "is missing from request.")
                        .build(),

                L10N.builder()
                        .name("MISSING_REQUIRED_ATTRIBUTE")
                        .message("Missing required attribute.")
                        .argsDefs(new String[] {"String feature"})
                        .args(new String[]{"feature"})
                        .description("A required attribute (path expression is returned in location field) is " +
                                "missing from request.")
                        .build(),

                L10N.builder()
                        .name("MAX_LENGTH_VALIDATION_FAILED")
                        .message("Value is too long.")
                        .argsDefs(new String[] {"String feature", "String maxLength", "String value"})
                        .args(new String[]{"feature", "maxLength", "value"})
                        .description("Length of value is greater than allowed by model.")
                        .build(),

                L10N.builder()
                        .name("PATTERN_VALIDATION_FAILED")
                        .message("Value does not match pattern.")
                        .argsDefs(new String[] {"String feature", "String pattern", "String value"})
                        .args(new String[]{"feature", "pattern", "value"})
                        .description("Value must match a regular expression defined by model.")
                        .build(),

                L10N.builder()
                        .name("PRECISION_VALIDATION_FAILED")
                        .message("Too many digits.")
                        .argsDefs(new String[] {"String feature", "String precision", "String value"})
                        .args(new String[]{"feature", "precision", "value"})
                        .description("Number of digits of value is greater than defined by model.")
                        .build(),

                L10N.builder()
                        .name("SCALE_VALIDATION_FAILED")
                        .message("Invalid scale.")
                        .argsDefs(new String[] {"String feature", "String precision", "String scale", "String value"})
                        .args(new String[]{"feature", "precision", "scale", "value"})
                        .description("Scale of decimal value is not supported.")
                        .build(),

                L10N.builder()
                        .name("INVALID_IDENTIFIER")
                        .message("Invalid identifier.")
                        .description("Signed identifier (signature) is invalid.")
                        .build(),

                L10N.builder()
                        .name("NOT_ACCEPTED_BY_RANGE")
                        .message("Invalid reference.")
                        .argsDefs(new String[] {"String identifier", "String signedIdentifier"})
                        .args(new String[]{"identifier", "signedIdentifier"})
                        .description("Reference is not accepted because of range expression defined for the given relation.")
                        .build(),

                L10N.builder()
                        .name("AUTHENTICATION_REQUIRED")
                        .message("Authentication required.")
                        .description("OAuth 2.0 access token to call an operation is not sent or incorrect. " +
                                "The same services are exposed to all actors so token data (Client ID) is used " +
                                "to detect the client application so invalid access tokens (missing \"Bearer \" prefix, " +
                                "invalid content) are ignored (causing this fault).")
                        .build(),

                L10N.builder()
                        .name("IDENTIFIER_ATTRIBUTE_UNIQUENESS_VIOLATION")
                        .message("Identifier attribute is not unique.")
                        .argsDefs(new String[] {"String feature", "String value"})
                        .args(new String[]{"feature", "value"})
                        .description("The value is not accepted, because the attribute is marked as identifier and the " +
                                "same value is already presented in other instance.")
                        .build(),

                L10N.builder()
                        .name("ACCESS_TOKEN_EXPIRED")
                        .message("Token expired.")
                        .description("OAuth 2.0 access token expired, need to refresh it.")
                        .build(),

                L10N.builder()
                        .name("ACCESS_DENIED")
                        .message("Access denied.")
                        .description("Operation is not exposed to the given actor.")
                        .build(),

                L10N.builder()
                        .name("AUTHENTICATED_ENTITY_NOT_FOUND")
                        .message("User not exists or disabled.")
                        .argsDefs(new String[] {"String actor"})
                        .args(new String[]{"actor"})
                        .description("No user found in da\tase by claims returned in access token. User may " +
                                "deleted/disabled or application has been changed.")
                        .build(),

                L10N.builder()
                        .name("ACCESS_DENIED_FOR_INSTANCE_OF_BOUND_OPERATION")
                        .message("Access denied.")
                        .description("Instance of bound operation has type that is not exposed to the given actor. " +
                                "(Actor is resolved by access token that will be changed later to be defined by base " +
                                "path of JAX-RS application.)")
                        .build(),

                L10N.builder()
                        .name("PERMISSION_DENIED")
                        .message("Permission denied.")
                        .argsDefs(new String[] {"String missingPrivileges", "String modelElement"})
                        .args(new String[]{"missingPrivileges", "modelElement"})
                        .description("Some privileges (CREATE/UPDATE/DELETE) are missing from model element related to " +
                                "the given operation.")
                        .build(),

                L10N.builder()
                        .name("ACCESS_DENIED_INVALID_TYPE")
                        .message("Access denied.")
                        .description("Mapped transfer object type of bound operation does not match type of signed " +
                                "identifier. User might call an operation by identifier of different representation " +
                                "(transfer object type) of the requested instance.")
                        .build(),

                L10N.builder()
                        .name("BOUND_OPERATION_INSTANCE_NOT_FOUND")
                        .message("Not found.")
                        .description("Instance of bound operation not found in database. It might be deleted.")
                        .build(),

                L10N.builder()
                        .name("INTERNAL_SERVER_ERROR")
                        .message("Internal server error.")
                        .argsDefs(new String[] {"String exception"})
                        .args(new String[]{"exception"})
                        .description("Internal server error that could not fix by user or client, need to analyze by JUDO developers.")
                        .build(),

                L10N.builder()
                        .name("contain")
                        .message("contain")
                        .build(),

                L10N.builder()
                        .name("beginWith")
                        .message("beginWith")
                        .build(),

                L10N.builder()
                        .name("Settings")
                        .message("Settings")
                        .build(),

                L10N.builder()
                        .name("Logout")
                        .message("Logout")
                        .build(),

                L10N.builder()
                        .name("Login")
                        .message("Login")
                        .build(),

                L10N.builder()
                        .name("Next")
                        .message("Next")
                        .build(),

                L10N.builder()
                        .name("Previous")
                        .message("Previous")
                        .build(),

                L10N.builder()
                        .name("Please make sure all fields are filled in correctly.")
                        .message("Please make sure all fields are filled in correctly.")
                        .build(),

                L10N.builder()
                        .name("Something went wrong. Please contact with the system admins.")
                        .message("Something went wrong. Please contact with the system admins.")
                        .build(),

                L10N.builder()
                        .name("API_URL")
                        .message("API URL")
                        .build(),

                L10N.builder()
                        .name("Successful operation")
                        .message("Successful operation")
                        .build(),

                L10N.builder()
                        .name("called successfully")
                        .message("called successfully")
                        .build(),

                L10N.builder()
                        .name("Search")
                        .message("Search")
                        .build(),

                L10N.builder()
                        .name("No results")
                        .message("No results")
                        .build(),

                L10N.builder()
                        .name("Clear")
                        .message("Clear")
                        .build(),

                L10N.builder()
                        .name("Are you sure you would like to clear all elements in the list?")
                        .message("Are you sure you would like to clear all elements in the list?")
                        .build(),

                L10N.builder()
                        .name("Yes")
                        .message("Yes")
                        .build(),

                L10N.builder()
                        .name("No")
                        .message("No")
                        .build(),

                L10N.builder()
                        .name("Unknown")
                        .message("Unknown")
                        .build(),

                L10N.builder()
                        .name("File uploaded")
                        .message("File uploaded")
                        .build(),

                L10N.builder()
                        .name("Page loading")
                        .message("Page loading")
                        .build(),

                L10N.builder()
                        .name("Error")
                        .message("Error")
                        .build(),

                L10N.builder()
                        .name("Sorting")
                        .message("Sorting")
                        .build(),

                L10N.builder()
                        .name(path(application.getName()))
                        .message(path(application.getName()))
                        .build()
        );
    }

    @Builder
    @Getter
    public static class L10N {
        String name;
        @Builder.Default
        String[] argsDefs = new String[]{};
        @Builder.Default
        String[] args = new String[]{};
        @Builder.Default
        String message = "";
        @Builder.Default
        String description = "";

        public String getEmptyArgCallList() {
            return Arrays.stream(args).map(e -> "''").collect(Collectors.joining(","));
        }

        public String getArgDeflList() {
            return Arrays.stream(argsDefs).collect(Collectors.joining(","));
        }

        public String getArgList() {
            return Arrays.stream(args).collect(Collectors.joining(","));
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            L10N l10N = (L10N) o;
            return name.equals(l10N.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }
    }

    private static Optional<String> getContextName(EObject input) {
        if (LabeledElement.class.isAssignableFrom(input.eClass().getInstanceClass())) {
            LabeledElement labeledElement = (LabeledElement) input;
            // When there will be context
            //if (NamedElement.class.isAssignableFrom(labeledElement.eContainer().eClass().getInstanceClass())) {
            //    NamedElement namedElement = (NamedElement) labeledElement.eContainer();
            //    return Optional.of(namedElement.getFQName());
            //} else {
                if (labeledElement.getLabel() != null && !labeledElement.getLabel().trim().isEmpty()) {
                    return Optional.of(labeledElement.getLabel());
                } else {
                    return Optional.empty();
                }
            //}
        } else if (EnumerationMember.class.isAssignableFrom(input.eClass().getInstanceClass())) {
            EnumerationMember enumerationMember = (EnumerationMember) input;
            if (enumerationMember.getName() != null && !enumerationMember.getName().trim().isEmpty()) {
                // When there will be context
                // return Optional.of(enumerationMember.getFQName());
                return Optional.of(enumerationMember.getName());
            }
        }
        return Optional.empty();
    }

    public static List<L10N> l10nAllLabelElement(Application application) {
        return Streams.concat(
                stream(spliteratorUnknownSize(application.eAllContents(), ORDERED), false)
                        .filter(o -> LabeledElement.class.isAssignableFrom(o.eClass().getInstanceClass()))
                        .map(LabeledElement.class::cast)
                        .filter(l -> getContextName(l).isPresent())
                        .map(l -> L10N.builder().name(getContextName(l).get()).message(l.getLabel()).build())
        ).distinct().sorted(Comparator.comparing(L10N::getName)).collect(Collectors.toList());
    }

    public static List<L10N> l10nAllEnumValue(Application application) {
        return Streams.concat(
                application.getDataTypes().stream()
                        .filter(EnumerationType.class::isInstance)
                        .map(EnumerationType.class::cast)
                        .flatMap(e -> e.getMembers().stream())
                        .map(e -> L10N.builder().name(getContextName(e).get()).message(e.getName()).build())
                ).distinct().sorted(Comparator.comparing(L10N::getName)).collect(Collectors.toList());
    }

}
