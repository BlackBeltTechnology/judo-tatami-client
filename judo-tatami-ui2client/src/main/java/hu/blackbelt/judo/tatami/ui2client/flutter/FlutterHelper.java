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

import com.github.jknack.handlebars.Handlebars;
import com.github.jknack.handlebars.internal.lang3.StringUtils;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Sets;
import com.google.common.collect.Streams;
import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.meta.ui.data.*;
import lombok.SneakyThrows;
import lombok.extern.java.Log;
import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.xmi.XMIResource;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static com.twelvemonkeys.net.MIMEUtil.getExtensions;
import static hu.blackbelt.judo.tatami.ui2client.flutter.FlutterL10NHelper.*;
import static java.util.Arrays.stream;
import static java.util.Optional.ofNullable;

@Log
public class FlutterHelper {

    final static Set<String> RESERVED_WORDS =
            Sets.newHashSet(
                    "abstract",
                    "as",
                    "assert",
                    "async",
                    "await",
                    "break",
                    "case",
                    "catch",
                    "class",
                    "const",
                    "continue",
                    "covariant",
                    "default",
                    "deferred",
                    "do",
                    "dynamic",
                    "else",
                    "enum",
                    "export",
                    "extends",
                    "extension",
                    "external",
                    "factory",
                    "false",
                    "final",
                    "finally",
                    "for",
                    "Function",
                    "get",
                    "hide",
                    "if",
                    "implements",
                    "import",
                    "in",
                    "inout",
                    "interface",
                    "is",
                    "late",
                    "library",
                    "mixin",
                    "native",
                    "new",
                    "null",
                    "of",
                    "on",
                    "operator",
                    "out",
                    "part",
                    "patch",
                    "required",
                    "rethrow",
                    "return",
                    "set",
                    "show",
                    "source",
                    "static",
                    "super",
                    "switch",
                    "sync",
                    "this",
                    "throw",
                    "true",
                    "try",
                    "typedef",
                    "var",
                    "void",
                    "while",
                    "with",
                    "yield",
                    "String",
                    "bool",
                    "int",
                    "num",
                    "double",
                    "dynamic",
                    "List",
                    "Map",
                    "Object"
            );

    @SneakyThrows
    public static void registerSpEL(StandardEvaluationContext context) {
        context.registerFunction("getUniqueRangeInputs", FlutterHelper.class.getDeclaredMethod("getUniqueRangeInputs", new Class[]{List.class}));
        context.registerFunction("getUniqueEnums", FlutterHelper.class.getDeclaredMethod("getUniqueEnums", new Class[]{List.class}));
        context.registerFunction("isClassForOrderableRelation", FlutterHelper.class.getDeclaredMethod("isClassForOrderableRelation", new Class[]{ClassType.class}));
        context.registerFunction("isPageTemplatable", FlutterHelper.class.getDeclaredMethod("isPageTemplatable", new Class[]{PageDefinition.class}));
        context.registerFunction("getPageTemplatableReturnType", FlutterHelper.class.getDeclaredMethod("getPageTemplatableReturnType", new Class[]{PageDefinition.class}));
        context.registerFunction("debugger", FlutterHelper.class.getDeclaredMethod("debugger", new Class[]{Object.class, String.class}));
        context.registerFunction("uriPath", FlutterHelper.class.getDeclaredMethod("uriPath", new Class[]{String.class}));
        context.registerFunction("uriPathWithIdParam", FlutterHelper.class.getDeclaredMethod("uriPathWithIdParam", new Class[]{String.class}));
        context.registerFunction("fqPath", FlutterHelper.class.getDeclaredMethod("fqPath", new Class[]{String.class}));
        context.registerFunction("fqClass", FlutterHelper.class.getDeclaredMethod("fqClass", new Class[]{String.class}));
        context.registerFunction("fqClassForCreateAndUpdate", FlutterHelper.class.getDeclaredMethod("fqClassForCreateAndUpdate", new Class[]{String.class}));
        context.registerFunction("fqVariable", FlutterHelper.class.getDeclaredMethod("fqVariable", new Class[]{String.class}));
        context.registerFunction("fqClassWithoutModel", FlutterHelper.class.getDeclaredMethod("fqClassWithoutModel", new Class[]{String.class}));
        context.registerFunction("path", FlutterHelper.class.getDeclaredMethod("path", new Class[]{String.class}));
        context.registerFunction("openApiDataType", FlutterHelper.class.getDeclaredMethod("openApiDataType", new Class[]{String.class}));
        context.registerFunction("className", FlutterHelper.class.getDeclaredMethod("className", new Class[]{String.class}));
        context.registerFunction("baseUrl", FlutterHelper.class.getDeclaredMethod("baseUrl", new Class[]{String.class}));
        context.registerFunction("modelName", FlutterHelper.class.getDeclaredMethod("modelName", new Class[]{String.class}));
        context.registerFunction("modelNameVariable", FlutterHelper.class.getDeclaredMethod("modelNameVariable", new Class[]{String.class}));
        context.registerFunction("modelPackage", FlutterHelper.class.getDeclaredMethod("modelPackage", new Class[]{String.class}));
        context.registerFunction("packageName", FlutterHelper.class.getDeclaredMethod("packageName", new Class[]{String.class}));
        context.registerFunction("variable", FlutterHelper.class.getDeclaredMethod("variable", new Class[]{String.class}));
        context.registerFunction("cleanup", FlutterHelper.class.getDeclaredMethod("cleanup", new Class[]{String.class}));
        context.registerFunction("getType", FlutterHelper.class.getDeclaredMethod("getType", new Class[]{VisualElement.class}));
        context.registerFunction("getWidgetTemplate", FlutterHelper.class.getDeclaredMethod("getWidgetTemplate", new Class[]{VisualElement.class}));
        context.registerFunction("getXMIID", FlutterHelper.class.getDeclaredMethod("getXMIID", new Class[]{EObject.class}));
        context.registerFunction("getTabID", FlutterHelper.class.getDeclaredMethod("getTabID", new Class[]{TabController.class}));
        context.registerFunction("mainAxisAlignment", FlutterHelper.class.getDeclaredMethod("mainAxisAlignment", new Class[]{Flex.class}));
        context.registerFunction("crossAxisAlignment", FlutterHelper.class.getDeclaredMethod("crossAxisAlignment", new Class[]{Flex.class}));
        context.registerFunction("mainAxisSize", FlutterHelper.class.getDeclaredMethod("mainAxisSize", new Class[]{Flex.class}));
        context.registerFunction("dartType", FlutterHelper.class.getDeclaredMethod("dartType", new Class[]{DataType.class}));
        context.registerFunction("filterDataType", FlutterHelper.class.getDeclaredMethod("filterDataType", new Class[]{DataType.class}));
        context.registerFunction("filterDataTypeByAttribute", FlutterHelper.class.getDeclaredMethod("filterDataTypeByAttribute", new Class[]{AttributeType.class}));
        context.registerFunction("dataTypeToOperationType", FlutterHelper.class.getDeclaredMethod("dataTypeToOperationType", new Class[]{DataType.class}));
        context.registerFunction("getDistinctDataTypes", FlutterHelper.class.getDeclaredMethod("getDistinctDataTypes", new Class[]{EList.class}));
        context.registerFunction("isDataTypeFilterable", FlutterHelper.class.getDeclaredMethod("isDataTypeFilterable", new Class[]{DataType.class}));
        context.registerFunction("isHiddenByExistsInTabs", FlutterHelper.class.getDeclaredMethod("isHiddenByExistsInTabs", new Class[]{TabController.class}));
        context.registerFunction("isEnabledByExistsInTabs", FlutterHelper.class.getDeclaredMethod("isEnabledByExistsInTabs", new Class[]{TabController.class}));
        context.registerFunction("hasFilterableDataTypes", FlutterHelper.class.getDeclaredMethod("hasFilterableDataTypes", new Class[]{Application.class}));
        context.registerFunction("getFilterableDataTypes", FlutterHelper.class.getDeclaredMethod("getFilterableDataTypes", new Class[]{Application.class}));
        context.registerFunction("getTablesAndLinksAttributeTypes", FlutterHelper.class.getDeclaredMethod("getTablesAndLinksAttributeTypes", new Class[]{Application.class}));
        context.registerFunction("isTransientAttribute", FlutterHelper.class.getDeclaredMethod("isTransientAttribute", new Class[]{AttributeType.class}));
        context.registerFunction("multiplyCol", FlutterHelper.class.getDeclaredMethod("multiplyCol", new Class[]{Double.class}));
        context.registerFunction("tableNavigateToViewHasIdParam", FlutterHelper.class.getDeclaredMethod("tableNavigateToViewHasIdParam", new Class[]{PageDefinition.class}));
        context.registerFunction("isEnumType", FlutterHelper.class.getDeclaredMethod("isEnumType", new Class[]{DataType.class}));
        context.registerFunction("isTimestampType", FlutterHelper.class.getDeclaredMethod("isTimestampType", new Class[]{DataType.class}));
        context.registerFunction("isBooleanDataType", FlutterHelper.class.getDeclaredMethod("isBooleanDataType", new Class[]{DataType.class}));
        context.registerFunction("isSortableDataType", FlutterHelper.class.getDeclaredMethod("isSortableDataType", new Class[]{DataType.class}));
        context.registerFunction("isSortableAttributeType", FlutterHelper.class.getDeclaredMethod("isSortableAttributeType", new Class[]{AttributeType.class}));
        context.registerFunction("isDateType", FlutterHelper.class.getDeclaredMethod("isDateType", new Class[]{DataType.class}));
        context.registerFunction("isTimeType", FlutterHelper.class.getDeclaredMethod("isTimeType", new Class[]{DataType.class}));
        context.registerFunction("isStringType", FlutterHelper.class.getDeclaredMethod("isStringType", new Class[]{DataType.class}));
        context.registerFunction("isBooleanType", FlutterHelper.class.getDeclaredMethod("isBooleanType", new Class[]{DataType.class}));
        context.registerFunction("isNumericType", FlutterHelper.class.getDeclaredMethod("isNumericType", new Class[]{DataType.class}));
        context.registerFunction("isInputWidgetMapNeeded", FlutterHelper.class.getDeclaredMethod("isInputWidgetMapNeeded", new Class[]{PageDefinition.class}));
        context.registerFunction("isSingleRelationDashboardPage", FlutterHelper.class.getDeclaredMethod("isSingleRelationDashboardPage", new Class[]{PageDefinition.class}));
        context.registerFunction("isCollectionRelationDashboardPage", FlutterHelper.class.getDeclaredMethod("isCollectionRelationDashboardPage", new Class[]{PageDefinition.class}));
        context.registerFunction("isBookmarkablePage", FlutterHelper.class.getDeclaredMethod("isBookmarkablePage", new Class[]{PageDefinition.class, Application.class}));
        context.registerFunction("isAccessTablePage", FlutterHelper.class.getDeclaredMethod("isAccessTablePage", new Class[]{PageDefinition.class}));
        context.registerFunction("isPageWithIdParam", FlutterHelper.class.getDeclaredMethod("isPageWithIdParam", new Class[]{PageDefinition.class, Application.class}));
        context.registerFunction("isPageValidatable", FlutterHelper.class.getDeclaredMethod("isPageValidatable", new Class[]{PageDefinition.class}));
        context.registerFunction("isActionNotNavigateToPage", FlutterHelper.class.getDeclaredMethod("isActionNotNavigateToPage", new Class[]{Action.class}));
        context.registerFunction("isRefreshViewTypePage", FlutterHelper.class.getDeclaredMethod("isRefreshViewTypePage", new Class[]{PageDefinition.class}));
        context.registerFunction("isRefreshTableTypePage", FlutterHelper.class.getDeclaredMethod("isRefreshTableTypePage", new Class[]{PageDefinition.class}));
        context.registerFunction("isEditOrViewPage", FlutterHelper.class.getDeclaredMethod("isEditOrViewPage", new Class[]{PageDefinition.class}));
        context.registerFunction("isViewTypePage", FlutterHelper.class.getDeclaredMethod("isViewTypePage", new Class[]{PageDefinition.class}));
        context.registerFunction("isCreateTypePage", FlutterHelper.class.getDeclaredMethod("isCreateTypePage", new Class[]{PageDefinition.class}));
        context.registerFunction("isUpdateTypePage", FlutterHelper.class.getDeclaredMethod("isUpdateTypePage", new Class[]{PageDefinition.class}));
        context.registerFunction("isBinaryInputUploadPage", FlutterHelper.class.getDeclaredMethod("isBinaryInputUploadPage", new Class[]{PageDefinition.class}));
        context.registerFunction("isBinaryInputDownloadPage", FlutterHelper.class.getDeclaredMethod("isBinaryInputDownloadPage", new Class[]{PageDefinition.class}));
        context.registerFunction("getInputWidgets", FlutterHelper.class.getDeclaredMethod("getInputWidgets", new Class[]{Container.class}));
        context.registerFunction("getLoadingStateNames", FlutterHelper.class.getDeclaredMethod("getLoadingStateNames", new Class[]{Container.class}));
        context.registerFunction("getPagesByRelation", FlutterHelper.class.getDeclaredMethod("getPagesByRelation", new Class[]{EList.class, DataElement.class}));
        context.registerFunction("safe", FlutterHelper.class.getDeclaredMethod("safe", new Class[]{String.class, String.class}));
        context.registerFunction("dart", FlutterHelper.class.getDeclaredMethod("dart", new Class[]{String.class}));
        context.registerFunction("isObserverButton", FlutterHelper.class.getDeclaredMethod("isObserverButton", new Class[]{VisualElement.class, DataElement.class, Action.class}));
        context.registerFunction("isFilterOperationLike", FlutterHelper.class.getDeclaredMethod("isFilterOperationLike", new Class[]{EnumerationMember.class, String.class}));
        context.registerFunction("labelName", FlutterHelper.class.getDeclaredMethod("labelName", new Class[]{String.class}));
        context.registerFunction("l10nLabelName", FlutterHelper.class.getDeclaredMethod("l10nLabelName", new Class[]{String.class}));
        context.registerFunction("isEmptyList", FlutterHelper.class.getDeclaredMethod("isEmptyList", new Class[]{List.class}));
        context.registerFunction("getListLength", FlutterHelper.class.getDeclaredMethod("getListLength", new Class[]{List.class}));
        context.registerFunction("isOptionalAggregationRelation", FlutterHelper.class.getDeclaredMethod("isOptionalAggregationRelation", new Class[]{RelationType.class}));
        context.registerFunction("getViewActionFromTablePage", FlutterHelper.class.getDeclaredMethod("getViewActionFromTablePage", new Class[]{PageDefinition.class}));
        context.registerFunction("isNavigateToSingleAssociationPage", FlutterHelper.class.getDeclaredMethod("isNavigateToSingleAssociationPage", new Class[]{Action.class}));
        context.registerFunction("isRefreshablePage", FlutterHelper.class.getDeclaredMethod("isRefreshablePage", new Class[]{PageDefinition.class}));
        context.registerFunction("isOwnerRequired", FlutterHelper.class.getDeclaredMethod("isOwnerRequired", new Class[]{PageDefinition.class}));
        context.registerFunction("getPageOperations", FlutterHelper.class.getDeclaredMethod("getPageOperations", new Class[]{PageDefinition.class}));
        context.registerFunction("getPagesForRouting", FlutterHelper.class.getDeclaredMethod("getPagesForRouting", new Class[]{Application.class}));

        //menu
        context.registerFunction("isNavItemAGroup", FlutterHelper.class.getDeclaredMethod("isNavItemAGroup", new Class[]{NavigationItem.class}));

        // page title
        context.registerFunction("titleComesFromAttribute", FlutterHelper.class.getDeclaredMethod("titleComesFromAttribute", new Class[]{PageDefinition.class}));

        //page store naming
        context.registerFunction("storeFolderPath", FlutterHelper.class.getDeclaredMethod("storeFolderPath", new Class[]{ClassType.class}));
        context.registerFunction("storeClassRelativePath", FlutterHelper.class.getDeclaredMethod("storeClassRelativePath", new Class[]{ClassType.class}));
        context.registerFunction("storeClassPath", FlutterHelper.class.getDeclaredMethod("storeClassPath", new Class[]{ClassType.class, ClassType.class}));
        context.registerFunction("storeClassName", FlutterHelper.class.getDeclaredMethod("storeClassName", new Class[]{ClassType.class}));

        //config
        context.registerFunction("pageConfigClassName", FlutterHelper.class.getDeclaredMethod("pageConfigClassName", new Class[]{PageDefinition.class}));
        context.registerFunction("tablePageTableConfigVariableName", FlutterHelper.class.getDeclaredMethod("tablePageTableConfigVariableName", new Class[]{PageDefinition.class}));
        context.registerFunction("getDefaultSortColumn", FlutterHelper.class.getDeclaredMethod("getDefaultSortColumn", new Class[]{Table.class}));
        context.registerFunction("getDefaultSortColumnForLink", FlutterHelper.class.getDeclaredMethod("getDefaultSortColumnForLink", new Class[]{Link.class}));

        //rest
        // context.registerFunction("excludedRestMethods", FlutterHelper.class.getDeclaredMethod("excludedRestMethods", new Class[]{Application.class}));
        context.registerFunction("restParamName", FlutterHelper.class.getDeclaredMethod("restParamName", new Class[]{ClassType.class, String.class}));
        context.registerFunction("restFilterName", FlutterHelper.class.getDeclaredMethod("restFilterName", new Class[]{ClassType.class, DataType.class}));
        context.registerFunction("restMethods", FlutterHelper.class.getDeclaredMethod("restMethods", new Class[]{Application.class}));
        context.registerFunction("restRangeInputTypeName", FlutterHelper.class.getDeclaredMethod("restRangeInputTypeName", new Class[]{ClassType.class, ClassType.class, RelationType.class}));
        context.registerFunction("getAllClassesForRestMapping", FlutterHelper.class.getDeclaredMethod("getAllClassesForRestMapping", new Class[]{Application.class}));
        context.registerFunction("getRangeInputPrefix", FlutterHelper.class.getDeclaredMethod("getRangeInputPrefix", new Class[]{OperationType.class}));

        // store
        context.registerFunction("principalStoreClassName", FlutterHelper.class.getDeclaredMethod("principalStoreClassName", new Class[]{ClassType.class}));
        context.registerFunction("pageHasTargetStore", FlutterHelper.class.getDeclaredMethod("pageHasTargetStore", new Class[]{PageDefinition.class}));

        //repository naming
        context.registerFunction("repositoryFolderPath", FlutterHelper.class.getDeclaredMethod("repositoryFolderPath", new Class[]{ClassType.class}));
        context.registerFunction("repositoryClassPath", FlutterHelper.class.getDeclaredMethod("repositoryClassPath", new Class[]{ClassType.class, ClassType.class}));
        context.registerFunction("repositoryRelationPath", FlutterHelper.class.getDeclaredMethod("repositoryRelationPath", new Class[]{ClassType.class, RelationType.class}));
        context.registerFunction("repositoryClassRelativePath", FlutterHelper.class.getDeclaredMethod("repositoryClassRelativePath", new Class[]{ClassType.class}));
        context.registerFunction("repositoryRelationRelativePath", FlutterHelper.class.getDeclaredMethod("repositoryRelationRelativePath", new Class[]{RelationType.class}));
        context.registerFunction("repositoryClassName", FlutterHelper.class.getDeclaredMethod("repositoryClassName", new Class[]{ClassType.class}));
        context.registerFunction("repositoryStoreMapperClassName", FlutterHelper.class.getDeclaredMethod("repositoryStoreMapperClassName", new Class[]{ClassType.class}));
        context.registerFunction("repositoryRelationName", FlutterHelper.class.getDeclaredMethod("repositoryRelationName", new Class[]{RelationType.class}));
        context.registerFunction("repositoryTemplateRequestMethodName", FlutterHelper.class.getDeclaredMethod("repositoryTemplateRequestMethodName", new Class[]{ClassType.class}));

        //page config naming
        context.registerFunction("operationCallClassName", FlutterHelper.class.getDeclaredMethod("operationCallClassName", new Class[]{PageDefinition.class}));
        context.registerFunction("postInputChangeTypeName", FlutterHelper.class.getDeclaredMethod("postInputChangeTypeName", new Class[]{PageDefinition.class, Input.class}));
        context.registerFunction("operationCallSuccessClassName", FlutterHelper.class.getDeclaredMethod("operationCallSuccessClassName", new Class[]{PageDefinition.class}));
        context.registerFunction("createCallSuccessClassName", FlutterHelper.class.getDeclaredMethod("createCallSuccessClassName", new Class[]{PageDefinition.class}));
        context.registerFunction("getDataCellConfigClassName", FlutterHelper.class.getDeclaredMethod("getDataCellConfigClassName", new Class[]{PageDefinition.class, DataElement.class}));
        context.registerFunction("getDataCellConfigVariable", FlutterHelper.class.getDeclaredMethod("getDataCellConfigVariable", new Class[]{Column.class}));
        context.registerFunction("getDataCellOnTapClassName", FlutterHelper.class.getDeclaredMethod("getDataCellOnTapClassName", new Class[]{PageDefinition.class, DataElement.class}));
        context.registerFunction("getDataCellOnTapVariable", FlutterHelper.class.getDeclaredMethod("getDataCellOnTapVariable", new Class[]{Column.class}));
        context.registerFunction("getTableConfigClassName", FlutterHelper.class.getDeclaredMethod("getTableConfigClassName", new Class[]{PageDefinition.class, DataElement.class}));
        context.registerFunction("getTableConfigVariableName", FlutterHelper.class.getDeclaredMethod("getTableConfigVariableName", new Class[]{DataElement.class}));

        //page naming
        context.registerFunction("pagesFolderPath", FlutterHelper.class.getDeclaredMethod("pagesFolderPath", new Class[]{ClassType.class}));
        context.registerFunction("pageStorePath", FlutterHelper.class.getDeclaredMethod("pageStorePath", new Class[]{PageDefinition.class}));
        context.registerFunction("pageStoreConfigPath", FlutterHelper.class.getDeclaredMethod("pageStoreConfigPath", new Class[]{PageDefinition.class}));
        context.registerFunction("pageStoreTableConfigPath", FlutterHelper.class.getDeclaredMethod("pageStoreTableConfigPath", new Class[]{PageDefinition.class}));
        context.registerFunction("pageStoreConfigTypeDefPath", FlutterHelper.class.getDeclaredMethod("pageStoreConfigTypeDefPath", new Class[]{PageDefinition.class}));
        context.registerFunction("pageSortComparatorPath", FlutterHelper.class.getDeclaredMethod("pageSortComparatorPath", new Class[]{PageDefinition.class}));
        context.registerFunction("pageBodyPath", FlutterHelper.class.getDeclaredMethod("pageBodyPath", new Class[]{PageDefinition.class, String.class}));
        context.registerFunction("pageStorePackagePath", FlutterHelper.class.getDeclaredMethod("pageStorePackagePath", new Class[]{PageDefinition.class}));
        context.registerFunction("pageStorePackageRelativePath", FlutterHelper.class.getDeclaredMethod("pageStorePackageRelativePath", new Class[]{PageDefinition.class}));
        context.registerFunction("pageLibraryName", FlutterHelper.class.getDeclaredMethod("pageLibraryName", new Class[]{PageDefinition.class}));
        context.registerFunction("tablePath", FlutterHelper.class.getDeclaredMethod("tablePath", new Class[]{PageDefinition.class, String.class, String.class}));
        context.registerFunction("tableFactoryExpression", FlutterHelper.class.getDeclaredMethod("tableFactoryExpression", new Class[]{Application.class}));
        context.registerFunction("relationTypeTables", FlutterHelper.class.getDeclaredMethod("relationTypeTables", new Class[]{List.class}));
        context.registerFunction("dialogPath", FlutterHelper.class.getDeclaredMethod("dialogPath", new Class[]{PageDefinition.class, String.class}));
        context.registerFunction("dialogTablePath", FlutterHelper.class.getDeclaredMethod("dialogTablePath", new Class[]{PageDefinition.class, String.class}));
        context.registerFunction("dialogPathForOperations", FlutterHelper.class.getDeclaredMethod("dialogPathForOperations", new Class[]{PageDefinition.class, OperationType.class}));
        context.registerFunction("dialogTablePathForOperations", FlutterHelper.class.getDeclaredMethod("dialogTablePathForOperations", new Class[]{PageDefinition.class, OperationType.class}));
        context.registerFunction("dialogTableFileName", FlutterHelper.class.getDeclaredMethod("dialogTableFileName", new Class[]{String.class}));
        context.registerFunction("dialogTableFileNameForOperations", FlutterHelper.class.getDeclaredMethod("dialogTableFileNameForOperations", new Class[]{OperationType.class}));
        context.registerFunction("dialogFileName", FlutterHelper.class.getDeclaredMethod("dialogFileName", new Class[]{String.class}));
        context.registerFunction("pageBodyFileName", FlutterHelper.class.getDeclaredMethod("pageBodyFileName", new Class[]{String.class}));
        context.registerFunction("tableFileName", FlutterHelper.class.getDeclaredMethod("tableFileName", new Class[]{String.class, String.class}));
        context.registerFunction("pageStoreClassName", FlutterHelper.class.getDeclaredMethod("pageStoreClassName", new Class[]{PageDefinition.class}));
        context.registerFunction("pageBodyClassName", FlutterHelper.class.getDeclaredMethod("pageBodyClassName", new Class[]{PageDefinition.class, String.class}));
        context.registerFunction("pageClassName", FlutterHelper.class.getDeclaredMethod("pageClassName", new Class[]{PageDefinition.class}));
        context.registerFunction("pageClassVariableName", FlutterHelper.class.getDeclaredMethod("pageClassVariableName", new Class[]{PageDefinition.class}));
        context.registerFunction("pageStateClassName", FlutterHelper.class.getDeclaredMethod("pageStateClassName", new Class[]{PageDefinition.class}));
        context.registerFunction("pageArgumentsClassName", FlutterHelper.class.getDeclaredMethod("pageArgumentsClassName", new Class[]{PageDefinition.class}));
        context.registerFunction("dialogClassName", FlutterHelper.class.getDeclaredMethod("dialogClassName", new Class[]{PageDefinition.class, String.class}));
        context.registerFunction("dialogClassNameForOperations", FlutterHelper.class.getDeclaredMethod("dialogClassNameForOperations", new Class[]{PageDefinition.class, OperationType.class}));
        context.registerFunction("dialogTableClassName", FlutterHelper.class.getDeclaredMethod("dialogTableClassName", new Class[]{PageDefinition.class, String.class}));
        context.registerFunction("dialogTableClassNameForOperations", FlutterHelper.class.getDeclaredMethod("dialogTableClassNameForOperations", new Class[]{PageDefinition.class, OperationType.class}));
        context.registerFunction("dialogStoreClassName", FlutterHelper.class.getDeclaredMethod("dialogStoreClassName", new Class[]{PageDefinition.class, String.class}));
        context.registerFunction("dialogStoreClassNameForOperations", FlutterHelper.class.getDeclaredMethod("dialogStoreClassNameForOperations", new Class[]{PageDefinition.class, OperationType.class}));
        context.registerFunction("factoryExpressionForPageContainers", FlutterHelper.class.getDeclaredMethod("factoryExpressionForPageContainers", new Class[]{Application.class}));
        context.registerFunction("factoryExpressionForOriginalPageContainers", FlutterHelper.class.getDeclaredMethod("factoryExpressionForOriginalPageContainers", new Class[]{Application.class}));
        context.registerFunction("getMappedInputTable", FlutterHelper.class.getDeclaredMethod("getMappedInputTable", new Class[]{CallOperationAction.class}));

        //utilities
        context.registerFunction("dialogFactoryExpressionForTables", FlutterHelper.class.getDeclaredMethod("dialogFactoryExpressionForTables", new Class[]{List.class}));
        context.registerFunction("dialogFactoryExpressionForLinks", FlutterHelper.class.getDeclaredMethod("dialogFactoryExpressionForLinks", new Class[]{List.class}));
        context.registerFunction("dialogFactoryExpressionForOperations", FlutterHelper.class.getDeclaredMethod("dialogFactoryExpressionForOperations", new Class[]{Application.class}));
        context.registerFunction("getMappedInputActions", FlutterHelper.class.getDeclaredMethod("getMappedInputActions", new Class[]{PageDefinition.class}));
        context.registerFunction("utilitiesFolderPath", FlutterHelper.class.getDeclaredMethod("utilitiesFolderPath", new Class[]{ClassType.class}));
        context.registerFunction("pageActionsClassName", FlutterHelper.class.getDeclaredMethod("pageActionsClassName", new Class[]{PageDefinition.class}));
        context.registerFunction("pageActionsPath", FlutterHelper.class.getDeclaredMethod("pageActionsPath", new Class[]{PageDefinition.class}));
        context.registerFunction("getBackAction", FlutterHelper.class.getDeclaredMethod("getBackAction", new Class[]{PageDefinition.class}));
        context.registerFunction("getActionLoadingStateName", FlutterHelper.class.getDeclaredMethod("getActionLoadingStateName", new Class[]{Action.class}));
        context.registerFunction("getLoadingStateName", FlutterHelper.class.getDeclaredMethod("getLoadingStateName", new Class[]{VisualElement.class}));
        context.registerFunction("getItemValue", FlutterHelper.class.getDeclaredMethod("getItemValue", new Class[]{List.class, Object.class}));
        context.registerFunction("getNumberOfExtraColumns", FlutterHelper.class.getDeclaredMethod("getNumberOfExtraColumns", new Class[]{Table.class}));
        context.registerFunction("getNumberOfExtraCells", FlutterHelper.class.getDeclaredMethod("getNumberOfExtraCells", new Class[]{Table.class}));
        context.registerFunction("getViewAction", FlutterHelper.class.getDeclaredMethod("getViewAction", new Class[]{Table.class}));
        context.registerFunction("getOperationLabel", FlutterHelper.class.getDeclaredMethod("getOperationLabel", new Class[]{PageDefinition.class, OperationType.class}));

        // l10n
        context.registerFunction("getMessages", FlutterHelper.class.getDeclaredMethod("getMessages", new Class[]{Application.class}));

        //binary type input
        context.registerFunction("isCustomFileTypesAllowed", FlutterHelper.class.getDeclaredMethod("isCustomFileTypesAllowed", new Class[]{BinaryType.class}));
        context.registerFunction("getAllowedExtensions", FlutterHelper.class.getDeclaredMethod("getAllowedExtensions", new Class[]{BinaryType.class}));
        context.registerFunction("attributePath", FlutterHelper.class.getDeclaredMethod("attributePath", new Class[]{AttributeType.class}));

        //action group
        context.registerFunction("getFeaturedActionsOfActionGroup", FlutterHelper.class.getDeclaredMethod("getFeaturedActionsOfActionGroup", new Class[]{ActionGroup.class}));
        context.registerFunction("getHiddenActionsOfActionGroup", FlutterHelper.class.getDeclaredMethod("getHiddenActionsOfActionGroup", new Class[]{ActionGroup.class}));
        context.registerFunction("hasHiddenActions", FlutterHelper.class.getDeclaredMethod("hasHiddenActions", new Class[]{ActionGroup.class}));
    }

    public static boolean isPageTemplatable (PageDefinition page) {
        if (page.getIsPageTypeCreate() && page.getRelationType().getTarget().getIsTemplateable()) {
            return true;
        }
        if (page.getIsPageTypeOperationInput() && page.getOperationParameterType().getTarget().getIsTemplateable()) {
            return true;
        }
        return false;
    }

    public static String getPageTemplatableReturnType (PageDefinition page) {
        if (page.getIsPageTypeCreate()) {
            return storeClassName(page.getRelationType().getTarget());
        }
        if (page.getIsPageTypeOperationInput()) {
            return storeClassName(page.getOperationParameterType().getTarget());
        }
        return null;
    }

    public static void registerHandlebars(Handlebars handlebars) {
        handlebars.registerHelpers(FlutterHelper.class);
    }

    public static <T> Predicate<T> distinctByKey(
            Function<? super T, ?> keyExtractor) {

        Map<Object, Boolean> seen = new ConcurrentHashMap<>();
        return t -> seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
    }

    public static boolean isBooleanDataType (DataType dataType) {
        return dataType instanceof BooleanType;
    }
    public static boolean isTransientAttribute (AttributeType attributeType) {
        return MemberType.TRANSIENT == attributeType.getMemberType();
    }

    public static boolean isSortableDataType (DataType dataType) {
        return !isEnumType(dataType) && !isBinaryType(dataType);
    }

    public static boolean isSortableAttributeType (AttributeType attributeType) {
        return isSortableDataType(attributeType.getDataType()) && !attributeType.getIsMemberTypeTransient();
    }

    public static String mainAxisSize(Flex flex) {
        return flex.getMainAxisSize().getLiteral().toLowerCase();
    }

    public static boolean isDataTypeFilterable(DataType dataType) {
        String name = openApiDataType(dataType.getName());
        return !name.startsWith("_") && !name.endsWith("Operation");
    }

    public static boolean isHiddenByExistsInTabs(TabController tabController) {
        return tabController.getTabs().stream().anyMatch(tab -> tab.getElement().getHiddenBy() != null);
    }

    public static boolean isEnabledByExistsInTabs(TabController tabController) {
        return tabController.getTabs().stream().anyMatch(tab -> tab.getElement().getEnabledBy() != null);
    }

    public static List<DataType> getFilterableDataTypes(Application app) {
        EList<ClassType> classes = app.getClassTypes();
        List<AttributeType> attributeTypeList = new ArrayList<>();

        for (ClassType clazz : classes) {
            attributeTypeList.addAll(
                    clazz.getAttributes().stream()
                            .filter(attributeType -> attributeType.isIsFilterable())
                            .collect(Collectors.toList())
            );
        }

        return  attributeTypeList.stream()
                .map(attributeType -> attributeType.getDataType())
                .filter(distinctByKey(dataType -> getXMIID(dataType)))
                .collect(Collectors.toList());
    }

    public static List<AttributeType> getTablesAndLinksAttributeTypes(Application app) {
        List<AttributeType> attributeTypeList = new ArrayList<>();

        ((List<Table>) app.getTables()).forEach(
            table -> attributeTypeList.addAll(
                        table.getColumns().stream()
                            .map(Column::getAttributeType)
                            .collect(Collectors.toList())
            )
        );

        ((List<Link>) app.getLinks()).forEach(
            link -> attributeTypeList.addAll(
                        link.getParts().stream()
                            .map(Column::getAttributeType)
                            .collect(Collectors.toList())
            )
        );

        return attributeTypeList.stream().filter(distinctByKey(NamedElement::getName)).collect(Collectors.toList());
    }

    public static Boolean hasFilterableDataTypes(Application app) {
        return getFilterableDataTypes(app).size() > 0;
    }

    public static boolean isOptionalAggregationRelation(RelationType relation) {
        return !relation.getIsRelationKindComposition();
    }

    public static Action getViewActionFromTablePage(PageDefinition tablePage) {
        return  ((Table) tablePage.getContainers().get(0)
                .getTables().get(0))
                .getRowActions().stream()
                .filter(Action::getIsViewAction)
                .findAny()
                .orElse(null);
    }

    public static boolean isNavigateToSingleAssociationPage(Action action) {
        return action.getIsNavigationToPageAction() && action.getDataElement() instanceof RelationType && !((RelationType) action.getDataElement()).isIsCollection();
    }

    public static boolean isRefreshablePage(PageDefinition page) {
        if (page.getDataElement() instanceof RelationType) {
            return ((RelationType) page.getDataElement()).getIsRefreshable() &&
                ((RelationType) page.getDataElement()).getTarget().isIsMapped();
        }

        if (page.getDataElement() instanceof OperationParameterType) {
            return page.getOperationParameterType().getIsRefreshable() &&
                page.getOperationParameterType().getTarget().isIsMapped();
        }

        return false;
    }

    public static boolean isOwnerRequired(PageDefinition page) {
        if (page.getDataElement() instanceof RelationType) {
            return !((RelationType) page.getDataElement()).isIsAccess(); // TODO: static relation?
        } else {
            return false;
        }
    }

    public static List<OperationType> getPageOperations(PageDefinition page) {
        return ImmutableList.copyOf(page.getActions().stream()
                .filter(Action::getIsCallOperationAction)
                .map(action -> ((CallOperationAction) action).getOperation())
                .collect(Collectors.toMap(o -> getXMIID(o), p -> p, (p, q) -> p)).values());
    }

    public static List<PageDefinition> getPagesForRouting(Application application) {
        return application.getPages().stream()
                .filter(page -> !(page.getPageType().equals(PageType.OPERATION_INPUT) &&
                    page.getDataElement() instanceof OperationParameterType &&
                    ((OperationParameterType)page.getDataElement()).getTarget().isIsMapped()))
                .collect(Collectors.toList());
    }

    public static String crossAxisAlignment(Flex flex) {
        switch (flex.getCrossAxisAlignment()) {
            case CENTER:
                return "center";
            case END:
                return "end";
            case BASELINE:
                return "baseline";
            case STRETCH:
                return "stretch";
            case START:
                return "start";
            default:
                return null;
        }

    }

    public static String mainAxisAlignment(Flex flex) {
        switch (flex.getMainAxisAlignment()) {
            case CENTER:
                return "center";
            case END:
                return "end";
            case SPACEAROUND:
                return "spaceAround";
            case SPACEBETWEEN:
                return "spaceBetween";
            case SPACEEVENLY:
                return "spaceEvenly";
            case START:
                return "start";
            default:
                return null;
        }
    }

    public static String getType(VisualElement visualElementType) {
        return visualElementType.eClass().getInstanceClass().getSimpleName();
    }

    public static String getWidgetTemplate(VisualElement visualElementType) {
        String componentsLocation = "templates/flutter/lib/ui/pages/widgets/";
        return componentsLocation + visualElementType.eClass().getInstanceClass().getSimpleName().toLowerCase() + ".dart.hbs";
    }

    public static String getXMIID(EObject element) {
        return ((XMIResource) element.eResource()).getID(element);
    }

    public static String getTabID(TabController tabController) {
        return tabController.getPageDefinition().getDataElement().getFQName() + "_" + tabController.getName();
    }

    @Deprecated
    public static String fqPath(String fqName) {
        return fqName
                .replaceAll("\\.", "__")
                .replaceAll("::", "__")
                .replaceAll("#", "__")
                .replaceAll("/", "__")
                .replaceAll("([a-z])([A-Z]+)", "$1_$2")
                .toLowerCase();
    }

    public static String debugger(Object obj, String note) {
        // place debugger here...
        return "";
    }

    public static String uriPath(String fqName) {
        return stream(fqName.replaceAll("#", "::")
                .replaceAll("\\.", "::")
                .replaceAll("/", "::")
                .replaceAll("_", "::")
                .split("::"))
                .map(String::toLowerCase)
                .collect(Collectors.joining("-"));
    }

    public static String uriPathWithIdParam(String fqName) {
        return uriPath(fqName) + "/:id";
    }

    @Deprecated
    public static String fqClass(String fqName) {
        return stream(fqName.replaceAll("#", "::")
                .replaceAll("\\.", "::")
                .replaceAll("/", "::")
                .replaceAll("_", "::")
                .split("::"))
                .map(s -> StringUtils.capitalize(s))
                .collect(Collectors.joining());
    }

    public static String fqClassForCreateAndUpdate(String fqName) {
        return fqClass(fqName) + "ForCreateAndUpdate";
    }

    public static String fqClassWithoutModel(String fqName) {
        return stream(fqName.replaceAll("#", "::")
                .replaceAll("\\.", "::")
                .replaceAll("/", "::")
                .split("::"))
                .skip(1)
                .map(s -> StringUtils.capitalize(s))
                .collect(Collectors.joining());
    }

    /**
     * Splits a given fully qualified name at the namespace separator "::" and removes the first and last element of the list (i.e. model name and type name).
     *
     * @param name fully qualified name with "::" as namespace separators
     * @return the list of the names of the packages which contain a given type
     */
    public static List<String> getPackageNameTokens(String name) {
        List<String> nameTokens = stream(name
                .split("::"))
                .collect(Collectors.toList());
        if (nameTokens.size() >= 2) {
            nameTokens.remove(0);
            nameTokens.remove(nameTokens.size() - 1);
        }
        return nameTokens;
    }

    public static String packageName(String packageName) {
        List<String> nameTokens = stream(packageName
                .split("::"))
                .collect(Collectors.toList());
        if (nameTokens.size() > 2) {
            nameTokens.remove(0);
            nameTokens.remove(nameTokens.size() - 1);
            return nameTokens.stream()
                    .map(s -> StringUtils.capitalize(
                            stream(s.replaceAll("#", "::")
                                    .replaceAll("\\.", "::")
                                    .replaceAll("/", "::")
                                    .replaceAll("_", "::")
                                    .split("::"))
                                    .map(t -> StringUtils.capitalize(t))
                            .collect(Collectors.joining())
                    ))
                    .collect(Collectors.joining());
        }
        return null;
    }

    @Deprecated
    public static String fqVariable(String fqName) {
        return reserved(StringUtils.uncapitalize(fqClass(fqName)));
    }

    @Deprecated
    public static String path(String fqName) {
        String fq = fqPath(fqName);
        if (fq.lastIndexOf("__") > -1) {
            return fq.substring(fq.lastIndexOf("__") + 2);
        } else {
            return fq;
        }
    }

    public static String openApiDataType(String fqDataTypeName){
        if (fqDataTypeName == null) {
            return null;
        }
        String[] splitted = fqDataTypeName.split("\\.");
        return stream(splitted)
                .skip(splitted.length - 1)
                .findFirst()
                .get();
    }

    public static String restParamName(ClassType classType, String filler) {
        String safeFiller = filler == null ? "" : filler;
        String packName = ofNullable(packageName(classType.getName())).orElse("");
        return modelName(classType.getName()) + "Extension" + packName + safeFiller + className(classType.getName());
    }

    public static String className(String fqName) {
        if (fqName == null) {
            return null;
        }
        String[] splitted = fqName.split("::");
        return fqClass(stream(splitted)
                .map(s -> StringUtils.capitalize(s))
                .skip(Math.max(0, splitted.length - 1))
                .collect(Collectors.joining()));
    }

    public static String baseUrl(String fqName) {
        return fqName.replaceAll("::","/");
    }

    public static String modelName(String fqName) {
        String[] splitted = fqName.split("::");
        return fqClass(stream(splitted)
                .map(s -> StringUtils.capitalize(s))
                .findFirst().get());
    }

    public static String modelNameVariable(String fqName) {
        String[] splitted = fqName.split("::");
        return StringUtils.uncapitalize(fqClass(stream(splitted)
                .map(s -> StringUtils.capitalize(s))
                .findFirst().get()));
    }

    public static String modelPackage(String fqName) {
        String[] splitted = fqName.split("::");
        return path(stream(splitted)
                .map(s -> StringUtils.capitalize(s))
                .findFirst().get());
    }

    public static String cleanup(String string) {
        return string.replaceAll("[\\n\\t ]", "");
    }

    @Deprecated
    public static String variable(String fqName) {
        return reserved(StringUtils.uncapitalize(className(fqName)));
    }

    public static String dartType(DataType dataType) {
        if (dataType instanceof NumericType) {
            NumericType numericType = (NumericType) dataType;
            if (numericType.getScale() > 0) {
                return "double";
            } else {
                return "int";
            }
        } else if (dataType instanceof BooleanType) {
            return "bool";
        } else if (dataType instanceof TimeType) {
            return "String";
        } else if (dataType instanceof DateType) {
            return "DateTime";
        } else if (dataType instanceof TimestampType) {
            return "DateTime";
        } else if (dataType instanceof StringType) {
            return "String";
        } else if (dataType instanceof EnumerationType) {
            return className(dataType.getName());
        } else {
            return "String";
        }
    }

    public static String filterDataType(DataType dataType) {
        if (dataType instanceof NumericType) {
            return "numeric";
        } else if (dataType instanceof BooleanType) {
            return "boolean";
        } else if (dataType instanceof TimeType) {
            return "time";
        } else if (dataType instanceof DateType) {
            return "date";
        } else if (dataType instanceof TimestampType) {
            return "dateTime";
        } else if (dataType instanceof StringType) {
            return "string";
        } else if (dataType instanceof EnumerationType) {
            return "enumeration";
        } else {
            return "string";
        }
    }

    public static String filterDataTypeByAttribute(AttributeType attribute) {
        if (attribute.getDataType() instanceof NumericType) {
            return "numeric";
        } else if (attribute.getDataType() instanceof BooleanType) {
            if (attribute.isIsRequired()) {
                return "boolean";
            }
            return "trinaryLogic";
        } else if (attribute.getDataType() instanceof TimeType) {
            return "time";
        } else if (attribute.getDataType() instanceof DateType) {
            return "date";
        } else if (attribute.getDataType() instanceof TimestampType) {
            return "dateTime";
        } else if (attribute.getDataType() instanceof StringType) {
            return "string";
        } else if (attribute.getDataType() instanceof EnumerationType) {
            return "enumeration";
        } else {
            return "string";
        }
    }

    public static String dataTypeToOperationType(DataType dataType){
        if (dataType instanceof NumericType) {
            return "NumericOperation";
        } else if (dataType instanceof BooleanType) {
            return "BooleanOperation";
        } else if (dataType instanceof DateType) {
            return "NumericOperation";
        } else if (dataType instanceof TimestampType) {
            return "NumericOperation";
        } else if (dataType instanceof TimeType) {
            return "NumericOperation";
        } else if (dataType instanceof StringType) {
            return "StringOperation";
        } else if (dataType instanceof EnumerationType) {
            return "EnumerationOperation";
        } else {
            return "StringOperation";
        }
    }

    public static List<DataType> getDistinctDataTypes(EList<DataType> dataTypeList) {
        List<DataType> filteredList = dataTypeList.stream().filter(s -> !className(s.getName()).matches("^(String|Numeric|Boolean|Enumeration)(Operation)$")).collect(Collectors.toList());
        Collection<DataType> resultList = filteredList.stream().collect(Collectors.toMap(FlutterHelper::filterDataType, Function.identity(),(dataType1, dataType2) -> dataType1)).values();
        return new ArrayList<>(resultList);
    }

    public static boolean tableNavigateToViewHasIdParam(PageDefinition page) {
        return (page.getIsPageTypeTable() || page.getIsPageTypeDashboard()) && ((RelationType)page.getDataElement()).isIsAccess();
    }

    public static boolean isEnumType (DataType type) {
        return type instanceof EnumerationType;
    }

    public static boolean isTimestampType (DataType type) {
        return type instanceof TimestampType;
    }

    public static boolean isDateType (DataType type) {
        return type instanceof DateType;
    }

    public static boolean isTimeType (DataType type) {
        return type instanceof TimeType;
    }

    public static boolean isBooleanType (DataType type) {
        return type instanceof BooleanType;
    }

    public static boolean isStringType (DataType type) {
        return type instanceof StringType;
    }

    public static boolean isNumericType (DataType type)  {
        return type instanceof NumericType;
    }

    public static boolean isBinaryType (DataType type)  {
        return type instanceof BinaryType;
    }

    public static boolean isInputWidgetMapNeeded(PageDefinition page) {
        return page.getIsPageTypeUpdate() || page.getIsPageTypeCreate() || page.getIsPageTypeCustom() || page.getIsPageTypeOperationInput() || page.getIsPageTypeOperationOutputUpdate();
    }

    public static String multiplyCol(Double col) {
        return String.valueOf(Math.round(col * 100));
    }

    public static List<Input> getInputWidgets(Container container) {
        List<Input> inputList = new ArrayList<>();

        addInputWidgetsFromContainers(container, inputList);

        return inputList;
    }


    private static void addInputWidgetsFromContainers(VisualElement container, List<Input> inputList) {
        List<VisualElement> children = new ArrayList<VisualElement>();
        if (container instanceof Container) {
            children = ((Container) container).getChildren();
        } else {
            return;
        }

        for (VisualElement element : children) {
            if (element instanceof Container) {
                addInputWidgetsFromContainers(element, inputList);
            } else if (element instanceof TabController) {
                for (Tab tab : ((TabController) element).getTabs()) {
                    addInputWidgetsFromContainers(tab.getElement(), inputList);
                }
            } else if (element instanceof Input && !((Input) element).getAttributeType().isIsReadOnly()) {
                inputList.add((Input) element);
            }
        }
    }

    private static List<VisualElement> getButtonWidgets(Container container) {
        List<VisualElement> buttonList = new ArrayList<VisualElement>();
        addButtonWidgetsFromContainers(container, buttonList);
        return buttonList;
    }

    private static void addButtonWidgetsFromContainers(VisualElement container, List<VisualElement> buttonList) {
        List<VisualElement> children;
        if (container instanceof Container) {
            children = ((Container) container).getChildren();
        } else {
            return;
        }

        for (VisualElement element : children) {
            if (element instanceof Container) {
                addButtonWidgetsFromContainers(element, buttonList);
            } else if (element instanceof TabController) {
                for (Tab tab : ((TabController) element).getTabs()) {
                    addButtonWidgetsFromContainers(tab.getElement(), buttonList);
                }
            } else if (element instanceof Button) {
                Action action = ((Button) element).getAction();
                if (isActionNotNavigateToPage(action)) {
                    buttonList.add(element);
                }
                if (actionHasMappedInput(action)) {
                    Table table = getMappedInputTable((CallOperationAction) action);
                    for (Column column : table.getColumns()) {
                        if (column.getAttributeType().getDataType() instanceof BinaryType) {
                            buttonList.add(column);
                        }
                    }
                }
            } else if (element instanceof BinaryTypeInput) {
                buttonList.add(element);
            } else if (element instanceof Table) {
                for (Column column : ((Table) element).getColumns()) {
                    if (column.getAttributeType().getDataType() instanceof BinaryType) {
                        buttonList.add(column);
                    }
                }
                List<Action> actions = ((Table) element).getRowActions().stream().filter(a -> actionHasMappedInput(a)).collect(Collectors.toList());
                for (Action action : actions) {
                    Table table = getMappedInputTable((CallOperationAction) action);
                    for (Column column : table.getColumns()) {
                        if (column.getAttributeType().getDataType() instanceof BinaryType) {
                            buttonList.add(column);
                        }
                    }
                }
            } else if (element instanceof Link) {
                for (Column part : ((Link) element).getParts()) {
                    if (part.getAttributeType().getDataType() instanceof BinaryType) {
                        buttonList.add(part);
                    }
                }
            } else if (element instanceof ActionGroup) {
                for (Button button : ((ActionGroup) element).getActions()) {
                    buttonList.add(button);
                    if (actionHasMappedInput(button.getAction())) {
                        Table table = getMappedInputTable((CallOperationAction) button.getAction());
                        for (Column column : table.getColumns()) {
                            if (column.getAttributeType().getDataType() instanceof BinaryType) {
                                buttonList.add(column);
                            }
                        }
                    }
                }
                if (((ActionGroup) element).getFeaturedActions() < ((ActionGroup) element).getActions().size()) {
                    buttonList.add(element);
                }
            }
        }
    }

    public static boolean isPageValidatable(PageDefinition page){
        return page.getIsPageTypeCreate() || page.getIsPageTypeUpdate() || page.getIsPageTypeOperationInput() || page.getIsPageTypeOperationOutputUpdate();
    }

    public static boolean isActionNotNavigateToPage(Action action) {
        return action.getIsCallOperationAction()|| action.getIsSaveAction()
                || action.getIsRefreshAction() || action.getIsDeleteAction();
    }

    public static boolean isSingleRelationDashboardPage(PageDefinition page){
        if (page.getRelationType() == null) return false;
        return page.getIsPageTypeDashboard() && !page.getRelationType().isIsCollection();
    }

    public static boolean isCollectionRelationDashboardPage(PageDefinition page){
        if (page.getRelationType() == null) return false;
        return page.getIsPageTypeDashboard() && page.getRelationType().isIsCollection();
    }

    public static boolean isBookmarkablePage(PageDefinition page, Application application){
        return isAccessTablePage(page) || isPageWithIdParam(page, application);
    }

    public static boolean isAccessTablePage(PageDefinition page){
        if (page.getRelationType() == null) return false;
        return page.getIsPageTypeDashboard() || (page.getIsPageTypeTable() && page.getRelationType().isIsAccess());
    }

    private static void flattenNavigationItemsInto(List<NavigationItem> sourceListTree, List<NavigationItem> targetList) {
        sourceListTree.forEach(item -> {
            if (item.getItems().size() > 0) {
                flattenNavigationItemsInto(item.getItems(), targetList);
            } else {
                targetList.add(item);
            }
        });
    }

    public static boolean isPageWithIdParam(PageDefinition page, Application application){
        if (page.getRelationType() == null) return false;
        List<NavigationItem> navigationItems = new ArrayList<>();
        flattenNavigationItemsInto(application.getNavigationController().getItems(), navigationItems);
        return page.getIsPageTypeView() && page.getRelationType().isIsAccess() && navigationItems.stream().noneMatch( i -> i.getTarget().getFQName().equals(page.getFQName()));
    }

    public static boolean isEditOrViewPage(PageDefinition page) {
        return page.getIsPageTypeView() || page.getIsPageTypeUpdate();
    }

    public static boolean isViewTypePage(PageDefinition page) {
        return page.getIsPageTypeView() || page.getIsPageTypeOperationOutput() || isSingleRelationDashboardPage(page);
    }

    public static boolean isRefreshViewTypePage(PageDefinition page) {
        return page.getIsPageTypeView() || isSingleRelationDashboardPage(page) || (page.getIsPageTypeOperationOutput() && page.getOperationParameterType().getTarget().isIsMapped());
    }

    public static boolean isRefreshTableTypePage(PageDefinition page) {
        return page.getIsPageTypeTable() || isCollectionRelationDashboardPage(page);
    }

    public static boolean isCreateTypePage(PageDefinition page) {
        return page.getIsPageTypeCreate() || page.getIsPageTypeOperationInput();
    }

    public static boolean isUpdateTypePage(PageDefinition page) {
        return page.getIsPageTypeUpdate() || page.getIsPageTypeOperationOutputUpdate();
    }

    public static boolean isBinaryInputUploadPage(PageDefinition page) {
        return isCreateTypePage(page) || isUpdateTypePage(page);
    }

    public static boolean isBinaryInputDownloadPage(PageDefinition page) {
        return isViewTypePage(page) || isRefreshTableTypePage(page);
    }

    public static List<PageDefinition> getPagesByRelation(EList<PageDefinition> pages, DataElement relation){
        List<PageDefinition> filteredList = pages.stream().filter(e -> e.getDataElement() != null ).collect(Collectors.toList());
        return filteredList.stream()
                .filter(e -> (((XMIResource) e.getDataElement().eResource()).getID(e.getDataElement())
                        .equals(((XMIResource) relation.eResource()).getID(relation))))
                .collect(Collectors.toList());
    }

    public static String safe(String input, String defaultValue) {
        return input == null || "".equals(input.trim()) ? defaultValue : input;
    }

    public static String reserved(String input) {
        if (RESERVED_WORDS.contains(input)) {
            return input + "_";
        } else {
            return input;
        }
    }

    public static String dart(String input) {
        return input
//                .replaceAll("[^\\\\u(\\p{XDigit}{4})]", "_")
                .replaceAll("[^\\.A-Za-z0-9_]", "_").toLowerCase();
    }

    public static boolean isObserverButton(VisualElement visualElement, DataElement relationType, Action action){
        if (visualElement == null || relationType == null || action == null ) {
            return false;
        }

        if (relationType instanceof OperationParameterType){
            return (visualElement.getEnabledBy() != null) || (!((OperationParameterType) relationType).isIsCollection() && action.getIsCreateAction()) || action.getIsUnsetAction();
        } else if (relationType instanceof RelationType){
            return (visualElement.getEnabledBy() != null) || (!((RelationType) relationType).isIsCollection() && action.getIsCreateAction()) || action.getIsUnsetAction();
        } else {
            return false;
        }

    }

    public static String labelName(String fqName) {
        if (fqName == null) {
            return null;
        }
        return fqName.replace("::", " ");
    }

    public static String l10nLabelName(String label) {
        String[] array = label.split("");
        byte[] bytes = label.getBytes(StandardCharsets.UTF_8);

        for(int i = 0; i < array.length; i++) {
            if(array[i].matches("[^A-Za-z]")){
                array[i] = String.valueOf(Byte.toUnsignedInt(bytes[i]));
            }
        }
        return "_" + String.join("", array); // replace need, because minus bytes
    }

    public static boolean isFilterOperationLike(EnumerationMember operator, String enumName) {
        return variable(operator.getName()).equals("like") && className(enumName).equals("StringOperation");
    }

    public static boolean isEmptyList(List list){
        return list.isEmpty();
    }

    public static int getListLength(List list) { return list.size(); }

    private static String getCamelCaseVersion(String token) {
        return reserved(StringUtils.capitalize(stream(token.split("_")).map(t -> StringUtils.capitalize(t)).collect(Collectors.joining())));
    }

    private static String getFileNameVersion(String token) {
        String input = token.replaceAll("([a-z])([A-Z]+)", "$1_$2").toLowerCase();
        return reserved(input);
    }

    private static String getClassName(ClassType type) {
        return type.getPackageNameTokens().stream().map(t -> getCamelCaseVersion(t)).collect(Collectors.joining())
                .concat(getCamelCaseVersion(type.getSimpleName()));
    }

    private static String getClassName(RelationType relation) {
        return relation.getOwnerPackageNameTokens().stream().map(t -> getCamelCaseVersion(t)).collect(Collectors.joining())
                .concat(getCamelCaseVersion(relation.getOwnerSimpleName())).concat(getCamelCaseVersion(relation.getName()));
    }

    private static String getClassName(OperationType operation) {
        return operation.getOwnerPackageNameTokens().stream().map(t -> getCamelCaseVersion(t)).collect(Collectors.joining())
                .concat(getCamelCaseVersion(operation.getOwnerSimpleName())).concat(getCamelCaseVersion(operation.getName()));
    }

    private static String getPackagePath(ClassType type) {
        if(type.getPackageNameTokens().isEmpty()) {
            return "";
        } else {
            return type.getPackageNameTokens().stream().map(t -> getFileNameVersion(t)).collect(Collectors.joining("/"))
                    .concat("/");
        }
    }

    private static String getPackagePath(RelationType relation) {
        if(relation.getOwnerPackageNameTokens().isEmpty()) {
            return "";
        } else {
            return relation.getOwnerPackageNameTokens().stream().map(t -> getFileNameVersion(t)).collect(Collectors.joining("/"))
                    .concat("/");
        }
    }

    private static String getPackagePath(OperationType operation) {
        if(operation.getOwnerPackageNameTokens().isEmpty()) {
            return "";
        } else {
            return operation.getOwnerPackageNameTokens().stream().map(t -> getFileNameVersion(t)).collect(Collectors.joining("/"))
                    .concat("/");
        }
    }

    private static String getTypeNamePath(ClassType type) {
        return getPackagePath(type).concat(getFileNameVersion(type.getSimpleName())).concat("/");
    }

    private static String getTypeNamePath(RelationType relation) {
        return getPackagePath(relation).concat(getFileNameVersion(relation.getOwnerSimpleName())).concat("/");
    }

    private static String getTypeNamePath(OperationType operation) {
        return getPackagePath(operation).concat(getFileNameVersion(operation.getOwnerSimpleName())).concat("/");
    }

    private static String getFeaturePath(RelationType relation) {
        return getTypeNamePath(relation).concat(getFileNameVersion(relation.getName())).concat("/");
    }

    private static String getFeaturePath(OperationType operation) {
        return getTypeNamePath(operation).concat(getFileNameVersion(operation.getName())).concat("/");
    }

    private static String getPageTypePath(PageDefinition page) {
        if (page.getDataElement() != null && !(page.getPageType().equals(PageType.OPERATION_INPUT) || page.getPageType().equals(PageType.OPERATION_OUTPUT) || page.getPageType().equals(PageType.OPERATION_OUTPUT_UPDATE))) {
            RelationType dataElement = (RelationType) page.getDataElement();
            return getFeaturePath(dataElement).concat(page.getPageType().toString().toLowerCase()).concat("/");
        } else if (page.getPageType().equals(PageType.OPERATION_INPUT) || page.getPageType().equals(PageType.OPERATION_OUTPUT) || page.getPageType().equals(PageType.OPERATION_OUTPUT_UPDATE)){
            OperationType dataElement = (OperationType) (page.getDataElement().eContainer());
            return getFeaturePath(dataElement).concat(page.getPageType().toString().toLowerCase()).concat("/");
        }
        ClassType actor = ((Application)page.eContainer()).getActor();
        return getTypeNamePath(actor).concat(page.getPageType().toString().toLowerCase()).concat("/");
    }

    //menu
    public static Boolean isNavItemAGroup(NavigationItem navigationItem) {
        return navigationItem.getTarget() == null;
    }

    public static Boolean titleComesFromAttribute(PageDefinition page) {
        return page.getTitleFrom() != null && page.getTitleFrom() == TitleFrom.ATTRIBUTE;
    }

    //store naming

    public static String storeFolderPath(ClassType actor) {
        return "lib/"
            .concat(getFileNameVersion(actor.getSimpleName()))
            .concat("/store/");
    }
    
    // We are using a string return type instead of boolean because of a previous handlebars issue which might have been a misunderstanding. This could be refactored later.
    public static String isClassForOrderableRelation(ClassType classType) {
        return classType.isIsMapped() && classType
                    .getAttributes().stream()
                    .anyMatch(a -> !a.getIsMemberTypeTransient() &&
                            (a.getDataType() instanceof StringType ||
                                a.getDataType() instanceof NumericType ||
                                a.getDataType() instanceof DataType ||
                                a.getDataType() instanceof TimestampType ||
                                a.getDataType() instanceof TimeType)) ? "yes" : "no";
    }

    public static List<AttributeType> getUniqueEnums(List<RelationType> relationTypes) {
        List<String> storedFQNames = new ArrayList<>();
        List<AttributeType> enums = new ArrayList<>();
        for (RelationType relationType: relationTypes) {
            if (relationType.isIsOrderable()) {
                ClassType classType = relationType.getTarget();
                for (AttributeType attributeType: classType.getAttributes()) {
                    String fqName = attributeType.getDataType().getFQName();
                    if (isEnumType(attributeType.getDataType()) && !storedFQNames.contains(fqName)) {
                        enums.add(attributeType);
                        storedFQNames.add(fqName);
                    }
                }
            }
        }
        return enums;
    }

    public static List<ClassType> getAllClassesForRestMapping(Application application) {
        return application.getDataElements().stream()
                .filter(f -> !((ClassType) f).isIsActor())
                .map(c -> (ClassType) c)
                .collect(Collectors.toList());
    }

    public static String getRangeInputPrefix(OperationType operation) {
        ClassType owner = (ClassType) operation.getOwner();
        return StringUtils.uncapitalize(fqVariable(owner.getTransferObjectTypeName()));
    }

    public static List<OwnerAndRelationship> getUniqueRangeInputs(List<ClassType> classes) {
        List<String> storedFQNames = new ArrayList<>();
        List<OwnerAndRelationship> ownerAndRelationships = new ArrayList<>();
        for (ClassType classType: classes) {
            for (RelationType relationType: classType.getRelations()) {
                String targetFqName = relationType.getTarget().getFQName();
                if (relationType.getIsRangeable() && !storedFQNames.contains(targetFqName)) {
                    ownerAndRelationships.add(new OwnerAndRelationship(classType, relationType));
                    storedFQNames.add(targetFqName);
                }
            }
        }
        return ownerAndRelationships;
    }

    public static String storeClassRelativePath(ClassType type) {
        return getPackagePath(type).concat(getFileNameVersion(type.getSimpleName()).concat("__store.dart"));
    }

    public static String storeClassPath(ClassType actor, ClassType type) {
        return storeFolderPath(actor).concat(storeClassRelativePath(type));
    }

    public static String storeClassName(ClassType type) {
        return getClassName(type).concat("Store");
    }

    //config
    public static String pageConfigClassName(PageDefinition page) {
        return getPageClassName(page).concat("Config");
    }

    public static String tablePageTableConfigVariableName(PageDefinition page) {
        Table table = (Table) page.getContainers().get(0).getTables().get(0);
        return variable(table.getDataElement().getName()) + "TableConfig";
    }

    public static DefaultSortColumn getDefaultSortColumn(Table table) {
        Column sortColumn = table.getDefaultSortColumn();
        if (sortColumn != null) {
            return new DefaultSortColumn(
                    table.getColumns().indexOf(sortColumn),
                    variable(sortColumn.getAttributeType().getName()),
                    sortColumn.getSort() == Sort.ASC
            );
        }

        EList<Column> columns = table.getColumns();
        for (int idx = 0; idx < columns.size(); idx++) {
            AttributeType type = columns.get(idx).getAttributeType();
            if (isSortableAttributeType(type)) {
                return new DefaultSortColumn(idx, variable(type.getName()), true);
            }
        }
        // not all Tables should be sortable (e.g.: only enum fields)
        return null;
    }

    public static DefaultSortColumn getDefaultSortColumnForLink(Link link) {
        Column sortColumn = link.getDefaultSortColumn();
        if (sortColumn != null) {
            return new DefaultSortColumn(
                    link.getColumns().indexOf(sortColumn),
                    variable(sortColumn.getAttributeType().getName()),
                    sortColumn.getSort() == Sort.ASC
            );
        }

        EList<Column> parts = link.getParts();
        for (int idx = 0; idx < parts.size(); idx++) {
            AttributeType type = parts.get(idx).getAttributeType();
            if (isSortableAttributeType(type)) {
                return new DefaultSortColumn(idx, variable(type.getName()), true);
            }
        }
        // not all Tables should be sortable (e.g.: only enum fields)
        return null;
    }

    //rest
    private static String fqRestName(String fqName) {
        return stream(fqName.replaceAll("#", "::")
                .replaceAll("\\.", "::")
                .replaceAll("/", "::")
                .split("::"))
                .skip(1)
                .collect(Collectors.joining("/"));
    }

    private static List<String> getKeysForExclusion(ClassType classType) {
        return classType.getRelations().stream()
                .filter(RelationType::getIsRelationKindAssociation)
                .map(NamedElement::getName)
                .collect(Collectors.toList());
    }

    /*
    public static List<ExcludedRestMethod> excludedRestMethods(Application application) {
        List<ExcludedRestMethod> methods = new ArrayList<>();
        String baseUrl = baseUrl(application.getName());

        Map<ClassBehaviourType, String> classBehavioursToExclude = new HashMap<ClassBehaviourType, String>() {{
            put(ClassBehaviourType.UPDATE, "update");
            put(ClassBehaviourType.VALIDATE_UPDATE, "validate");
        }};

        Map<RelationBehaviourType, String> relationBehavioursToExclude = new HashMap<RelationBehaviourType, String>() {{
            put(RelationBehaviourType.CREATE, "create");
            put(RelationBehaviourType.VALIDATE_CREATE, "validate");
            put(RelationBehaviourType.UPDATE, "update");
            put(RelationBehaviourType.VALIDATE_UPDATE, "validate");
        }};

        application.getDataElements().forEach(dataElementType -> {
            ClassType classType = (ClassType) dataElementType;

            classType.getBehaviours().stream()
                .filter(classBehaviourType -> classBehavioursToExclude.keySet().stream().anyMatch(it -> classBehaviourType == it))
                .forEach(classBehaviourType -> {
                    String operation = classBehavioursToExclude.get(classBehaviourType);
                    String classUri = baseUrl + "/" + fqRestName(classType.getName()) + "/~" + operation;
                    List<String> classKeys = getKeysForExclusion(classType);

                    if (!classKeys.isEmpty() && methods.stream().noneMatch(it -> it.getUri().equals(classUri))) {
                        methods.add(new ExcludedRestMethod(classUri, classKeys));
                    }

                    // drill down only on UPDATE operations!
                    if (classBehaviourType == ClassBehaviourType.UPDATE) {
                        classType.getRelations().stream()
                            .filter(RelationType::getIsRelationKindAssociation)
                            .forEach(relation -> {

                                relation.getBehaviours()
                                    .stream()
                                    .filter(relationBehaviourType -> relationBehavioursToExclude.keySet().stream().anyMatch(it -> relationBehaviourType == it))
                                    .forEach(relationBehaviourType -> {
                                        String relationOperation = relationBehavioursToExclude.get(relationBehaviourType);
                                        String relationUri = classUri + "/" + relation.getName() + "/~" + relationOperation;
                                        List<String> relationKeys = getKeysForExclusion(relation.getTarget());

                                        if (!relationKeys.isEmpty() && methods.stream().noneMatch(it -> it.getUri().equals(relationUri))) {
                                            methods.add(new ExcludedRestMethod(relationUri, relationKeys));
                                        }
                                    });
                            });
                    }
                });
        });

        return methods;
    }*/

    //repository naming
    public static String repositoryTemplateRequestMethodName(ClassType classType) {
        String prefix = StringUtils.uncapitalize(fqClass(classType.getTransferObjectTypeName()));
        return prefix + "GetTemplate" + className(classType.getName());
    }

    public static String repositoryFolderPath(ClassType actor) {
        return "lib/"
                .concat(getFileNameVersion(actor.getSimpleName()))
                .concat("/repository/");
    }

    public static String repositoryClassRelativePath(ClassType type) {
        return getTypeNamePath(type).concat("repository.dart");
    }

    public static String repositoryClassPath(ClassType actor, ClassType type) {
        return repositoryFolderPath(actor).concat(repositoryClassRelativePath(type));
    }

    public static String repositoryRelationRelativePath(RelationType relation) {
        return getTypeNamePath(relation)
                .concat(getFileNameVersion(relation.getName()).concat("__repository.dart"));
    }

    public static String repositoryRelationPath(ClassType actor, RelationType relation) {
        return repositoryFolderPath(actor).concat(repositoryRelationRelativePath(relation));
    }

    public static String repositoryClassName(ClassType type) {
        return getClassName(type).concat("Repository");
    }

    public static String principalStoreClassName(ClassType type) {
        return getClassName(type).concat("Store");
    }

    public static Boolean pageHasTargetStore(PageDefinition page) {
        return page.getIsPageTypeView() || page.getIsPageTypeUpdate() || page.getIsPageTypeCreate() || page.getIsPageTypeOperationInput() || page.getIsPageTypeOperationOutput() || page.getIsPageTypeOperationOutputUpdate();
    }

    public static String repositoryStoreMapperClassName(ClassType type) {
        return repositoryClassName(type).concat("StoreMapper");
    }

    public static String repositoryRelationName(RelationType relation) {
        return relation.getOwnerPackageNameTokens().stream().map(t -> getCamelCaseVersion(t)).collect(Collectors.joining())
                .concat(getCamelCaseVersion(relation.getOwnerSimpleName()))
                .concat("RepositoryFor")
                .concat(getCamelCaseVersion(relation.getName()));
    }

    //rest
    public static String restReturnTypeName(NamedElement element, String filler) {
        String effectiveFiller = filler != null ? filler : "";
        return String.join(
                "",
                modelName(element.getFQName()),
                effectiveFiller,
                fqClassWithoutModel(element.getName())
        );
    }

    public static String restFilterName(ClassType actor, DataType dataType) {
        return modelName(actor.getName()) + "ExtensionFilterBy" + openApiDataType(dataType.getName());
    }

    public static String restRangeInputTypeName(ClassType actor, ClassType classType, RelationType relationType) {
        return modelName(actor.getName()) + "Extension" + packageName(classType.getName()) + "GetRangeInput" + className(classType.getName()) + className(relationType.getName());
    }

    public static String getRestPathForClassType(ClassType classType, String suffix) {
        String effectiveSuffix = suffix == null ? "" : suffix;
        return "/" + stream(classType.getName().split("::"))
                .skip(1)
                .filter(i -> !Objects.equals(i, "_default_transferobjecttypes"))
                .collect(Collectors.joining("/")) + effectiveSuffix;
    }

    public static List<RestMethod> restMethods(Application application) {
        return RestMethodGenerator.restMethods(application);
    }

    //page config naming

    public static String operationCallClassName(PageDefinition page) {
        return getPageClassName(page).concat("OperationCall");
    }

    public static String postInputChangeTypeName(PageDefinition page, Input input) {
        String suffix = "Post" + className(input.getAttributeType().getName()) + "Changed";
        return getPageClassName(page).concat(suffix);
    }

    public static String operationCallSuccessClassName(PageDefinition page) {
        return getPageClassName(page).concat("OperationCallSuccess");
    }

    public static String createCallSuccessClassName(PageDefinition page) {
        return getPageClassName(page).concat("CreateCallSuccess");
    }

    public static String getDataElementClassName(DataElement dataElement) {
        if (dataElement instanceof OperationParameterType) {
            return getClassName((OperationType) dataElement.eContainer());
        }
        if (dataElement instanceof ClassType) {
            return getClassName((ClassType) dataElement);
        }
        if (dataElement instanceof RelationType) {
            return getClassName((RelationType) dataElement);
        }

        return "";
    }

    public static String getDataCellConfigClassName(PageDefinition page, DataElement dataElement) {
        return pageClassName(page).concat(getDataElementClassName(dataElement)).concat("TableDataCell");
    }

    public static String getDataCellConfigVariable(Column column) {
        return variable(column.getAttributeType().getFQName())
                .concat("DataCell");
    }

    public static String getDataCellOnTapClassName(PageDefinition page, DataElement dataElement) {
        return pageClassName(page).concat(getDataElementClassName(dataElement)).concat("TableDataCellOnTap");
    }

    public static String getDataCellOnTapVariable(Column column) {
        return variable(column.getAttributeType().getFQName())
                .concat("DataCellOnTap");
    }

    public static String getTableConfigClassName(PageDefinition page, DataElement dataElement) {
        return getPageClassName(page).concat(getDataElementClassName(dataElement)).concat("TableConfig");
    }

    public static String getTableConfigVariableName(DataElement dataElement) {
        if (dataElement instanceof OperationParameterType) {
            return variable(((OperationType)dataElement.eContainer()).getName());
        }
        return variable(dataElement.getName());
    }

    //page store naming

    private static String getPageClassName(PageDefinition page) {
        if (page.getDataElement() != null && !(page.getPageType().equals(PageType.OPERATION_INPUT) || page.getPageType().equals(PageType.OPERATION_OUTPUT) || page.getPageType().equals(PageType.OPERATION_OUTPUT_UPDATE))) {
            RelationType dataElement = (RelationType) page.getDataElement();
            return getClassName(dataElement).concat(getCamelCaseVersion(page.getPageType().toString().toLowerCase()));
        } else if (page.getPageType().equals(PageType.OPERATION_INPUT) || page.getPageType().equals(PageType.OPERATION_OUTPUT) || page.getPageType().equals(PageType.OPERATION_OUTPUT_UPDATE)) {
            OperationType dataElement = (OperationType) (page.getDataElement().eContainer());
            return getClassName(dataElement).concat(getCamelCaseVersion(page.getPageType().toString().toLowerCase()));
        }
        ClassType actor = ((Application)page.eContainer()).getActor();
        return getClassName(actor).concat(getCamelCaseVersion(page.getPageType().toString().toLowerCase()));
    }

    public static String pagesFolderPath(ClassType actor) {
        return "lib/"
                .concat(getFileNameVersion(actor.getSimpleName()))
                .concat("/ui/pages/");
    }

    public static String pageStoreRelativePath(PageDefinition page) {
        return getPageTypePath(page).concat("page.dart");
    }

    public static String pageStorePackageRelativePath(PageDefinition page) {
        return getPageTypePath(page).concat("package.dart");
    }

    public static String pageStorePath(PageDefinition page) {
        return pagesFolderPath(((Application)page.eContainer()).getActor()).concat(pageStoreRelativePath(page));
    }

    public static String pageStorePackagePath(PageDefinition page) {
        return pagesFolderPath(((Application)page.eContainer()).getActor()).concat(pageStorePackageRelativePath(page));
    }

    public static String pageStoreClassName(PageDefinition page) {
        return getPageClassName(page).concat("PageStore");
    }

    public static String pageClassName(PageDefinition page) {
        return getPageClassName(page).concat("Page");
    }

    public static String pageClassVariableName(PageDefinition page) {
        String className = getPageClassName(page).concat("Page");
        return className.substring(0, 1).toLowerCase() + className.substring(1);
    }

    public static String pageStateClassName(PageDefinition page) {
        return getPageClassName(page).concat("PageState");
    }

    public static String pageArgumentsClassName(PageDefinition page) {
        return getPageClassName(page).concat("PageArguments");
    }

    public static String pageLibraryName(PageDefinition page) {
        String lib = getPageTypePath(page).replaceAll("/",".");
        return getFileNameVersion(((Application)page.eContainer()).getActor().getSimpleName()).concat(".ui.pages.").concat(lib.substring(0, lib.length() - 1));
    }

    public static String pageBodyRelativePath(PageDefinition page, String layoutTypeName) {
        return getPageTypePath(page).concat(pageBodyFileName(layoutTypeName));
    }

    public static String pageBodyFileName(String layoutTypeName) {
        return layoutTypeName.toLowerCase().concat("/body.dart");
    }

    public static String pageBodyPath(PageDefinition page, String layoutTypeName) {
        return pagesFolderPath(((Application)page.eContainer()).getActor()).concat(pageBodyRelativePath(page, layoutTypeName));
    }

    public static String pageBodyClassName(PageDefinition page, String layoutTypeName) {
        return getPageClassName(page).concat(StringUtils.capitalize(layoutTypeName.toLowerCase())).concat("Page");
    }

    public static String tableRelativePath(PageDefinition page, String layoutTypeName, String relationName) {
        return getPageTypePath(page).concat(tableFileName(layoutTypeName, relationName));
    }

    public static String tableFileName(String layoutTypeName, String relationName) {
        return layoutTypeName.toLowerCase().concat("/").concat(getFileNameVersion(relationName).concat("__table.dart"));
    }

    public static List<Table> tableFactoryExpression(Application application) {
        return (List<Table>) application.getPages().stream()
                .flatMap(page -> page.getGeneratedPageContainers().stream().map(container -> (PageContainer) container))
                .flatMap(container -> container.getTables().stream())
                .filter(table -> ((Table) table).getDataElement() instanceof RelationType)
                .collect(Collectors.toList());
    }

    public static List<Table> relationTypeTables(List tables) {
        if(tables != null && !tables.isEmpty()) {
            if (tables.get(0) instanceof Table) {
                return ((List<Table>) tables).stream()
                        .filter(table -> table.getDataElement() instanceof RelationType)
                        .collect(Collectors.toList());
            }
        }
        return new ArrayList<>();
    }

    public static String tablePath(PageDefinition page, String layoutTypeName, String relationName) {
        return pagesFolderPath(((Application)page.eContainer()).getActor()).concat(tableRelativePath(page, layoutTypeName, relationName));
    }

    public static String pageStoreConfigPath(PageDefinition page) {
        return pageStorePath(page).replace("page.dart", "page__config.dart");
    }

    public static String pageStoreTableConfigPath(PageDefinition page) {
        return pageStorePath(page).replace("page.dart", "table__config.dart");
    }

    public static String pageStoreConfigTypeDefPath(PageDefinition page) {
        return pageStorePath(page).replace("page.dart", "page__config__typedefs.dart");
    }

    public static String pageSortComparatorPath(PageDefinition page) {
        return pageStorePath(page).replace("page.dart", "sort_comparator.dart");
    }

    public static String dialogRelativePath(PageDefinition page, String relationName) {
        return getPageTypePath(page).concat(dialogFileName(relationName));
    }

    public static String dialogFileName(String relationName) {
        return "dialogs/".concat(getFileNameVersion(relationName)).concat(".dart");
    }

    public static String dialogFileNameForOperations(OperationType operation) {
        String className = getFileNameVersion(className(((ClassType)operation.eContainer()).getName()));
        String operationName = getFileNameVersion(operation.getName());
        return "dialogs/".concat(className).concat("_").concat(operationName).concat(".dart");
    }

    public static String dialogPath(PageDefinition page, String relationName) {
        return pagesFolderPath(((Application)page.eContainer()).getActor()).concat(dialogRelativePath(page, relationName));
    }

    public static String dialogPathForOperations(PageDefinition page, OperationType operation) {
        return pagesFolderPath(((Application)page.eContainer()).getActor()).concat(dialogRelativePathForOperations(page, operation));
    }

    public static String dialogClassName(PageDefinition page, String relationName) {
        if (page.getIsPageTypeTable()) {
            return getPageClassName(page).concat("Dialog");
        }
        return getPageClassName(page).concat(getCamelCaseVersion(relationName)).concat("Dialog");
    }

    public static String dialogClassNameForOperations(PageDefinition page, OperationType operation) {
        String className = getCamelCaseVersion(className(((ClassType)operation.eContainer()).getName()));
        String operationName = getCamelCaseVersion(operation.getName());
        return getPageClassName(page).concat(className).concat(operationName).concat("Dialog");
    }

    public static String dialogStoreClassName(PageDefinition page, String relationName) {
        if (page.getIsPageTypeTable()) {
            return getPageClassName(page).concat("DialogStore");
        }
        return getPageClassName(page).concat(getCamelCaseVersion(relationName)).concat("DialogStore");
    }

    public static String dialogStoreClassNameForOperations(PageDefinition page, OperationType operation) {
        String className = getCamelCaseVersion(className(((ClassType)operation.eContainer()).getName()));
        String operationName = getCamelCaseVersion(operation.getName());
        return getPageClassName(page).concat(className).concat(operationName).concat("DialogStore");
    }

    public static List<PageContainer> factoryExpressionForPageContainers(Application application) {
        return getPagesForRouting(application).stream()
                .flatMap(page -> page.getGeneratedPageContainers().stream())
                .map(page -> (PageContainer) page)
                .collect(Collectors.toList());
    }

    public static List<PageContainer> factoryExpressionForOriginalPageContainers(Application application) {
        return getPagesForRouting(application).stream()
                .map(page -> page.getOriginalPageContainer())
                .collect(Collectors.toList());
    }

    public static String dialogTableRelativePath(PageDefinition page, String relationName) {
        return getPageTypePath(page).concat(dialogTableFileName(relationName));
    }

    private static String dialogTableRelativePathForOperations(PageDefinition page, OperationType operation) {
        return getPageTypePath(page).concat(dialogTableFileNameForOperations(operation));
    }

    private static String dialogRelativePathForOperations(PageDefinition page, OperationType operation) {
        return getPageTypePath(page).concat(dialogFileNameForOperations(operation));
    }

    public static String dialogTableFileName(String relationName) {
        return "dialogs/".concat(getFileNameVersion(relationName)).concat("__table.dart");
    }

    public static String dialogTableFileNameForOperations(OperationType operation) {
        String className = getFileNameVersion(className(((ClassType)operation.eContainer()).getName()));
        String operationName = getFileNameVersion(operation.getName());
        return "dialogs/".concat(className).concat("_").concat(operationName).concat("__table.dart");
    }

    public static String dialogTableClassName(PageDefinition page, String relationName) {
        if (page.getIsPageTypeTable()) {
            return getPageClassName(page).concat("DialogTable");
        }
        return getPageClassName(page).concat(getCamelCaseVersion(relationName)).concat("DialogTable");
    }

    public static String dialogTableClassNameForOperations(PageDefinition page, OperationType operation) {
        String className = getCamelCaseVersion(className(((ClassType)operation.eContainer()).getName()));
        String operationName = getCamelCaseVersion(operation.getName());
        return getPageClassName(page).concat(className).concat(operationName).concat("DialogTable");
    }

    public static String dialogTablePath(PageDefinition page, String relationName) {
        return pagesFolderPath(((Application)page.eContainer()).getActor()).concat(dialogTableRelativePath(page, relationName));
    }

    public static String dialogTablePathForOperations(PageDefinition page, OperationType operation) {
        return pagesFolderPath(((Application)page.eContainer()).getActor()).concat(dialogTableRelativePathForOperations(page, operation));
    }

    public static Table getMappedInputTable(CallOperationAction action) {
        return (Table) action.getInputParameterPage().getContainers().stream()
                .filter(container -> container.getLayoutType().isOriginal())
                .flatMap(container -> container.getTables().stream())
                .filter(table -> ((Table) table).getDataElement().equals(action.getOperation().getInput()))
                .findAny().get();
    }

    // ui utilities

    public static List<Table> dialogFactoryExpressionForTables(List tables) {
        if(tables != null && !tables.isEmpty()) {
            if (tables.get(0) instanceof Table) {
                return ((List<Table>) tables).stream()
                        .filter(table -> !isViewTypePage(table.getPageDefinition()) && table.getPageContainer().getLayoutType().isDefault())
                        .filter(table -> table.getDataElement() instanceof RelationType)
                        .filter(table -> ((RelationType) table.getDataElement()).getIsRangeable())
                        .collect(Collectors.toList());
            }
        }
        return new ArrayList<>();
    }

    public static List<Link> dialogFactoryExpressionForLinks(List links) {
        if(links != null && !links.isEmpty()) {
            if (links.get(0) instanceof Link) {
                return ((List<Link>) links).stream()
                        .filter(link -> !isViewTypePage(link.getPageDefinition()) && link.getPageContainer().getLayoutType().isDefault())
                        .filter(link -> ((RelationType) link.getDataElement()).getIsRangeable())
                        .collect(Collectors.toList());
            }
        }
        return new ArrayList<>();
    }

    public static List<CallOperationAction> dialogFactoryExpressionForOperations(Application application) {
        return application.getPages().stream()
                .filter(page -> !page.getPageType().equals(PageType.CREATE) && !page.getPageType().equals(PageType.UPDATE))
                .flatMap(page -> page.getActions().stream().filter(a -> a instanceof CallOperationAction))
                .map(action -> (CallOperationAction) action)
                .filter(action -> actionHasMappedInput(action))
                .collect(Collectors.toList());
    }

    private static boolean actionHasMappedInput(Action action) {
        if (action instanceof CallOperationAction) {
            return ((CallOperationAction) action).getOperation().getInput() != null && ((CallOperationAction) action).getOperation().getInput().getTarget().isIsMapped();
        }
        return false;
    }

    public static List<CallOperationAction> getMappedInputActions(PageDefinition page) {
        if (page.getPageType().equals(PageType.CREATE) || page.getPageType().equals(PageType.UPDATE)) {
            return new ArrayList<>();
        }
        return page.getActions().stream()
                .filter(action -> actionHasMappedInput(action))
                .map(action -> (CallOperationAction) action)
                .collect(Collectors.toList());
    }

    public static String utilitiesFolderPath(ClassType actor) {
        return "lib/"
                .concat(getFileNameVersion(actor.getSimpleName()))
                .concat("/ui/utilities/");
    }

    public static String pageActionsRelativePath(PageDefinition page) {
        return getPageTypePath(page).concat("page_actions.dart");
    }

    public static String pageActionsPath(PageDefinition page) {
        return pagesFolderPath(((Application)page.eContainer()).getActor()).concat(pageActionsRelativePath(page));
    }

    public static String pageActionsClassName(PageDefinition page) {
        return getPageClassName(page).concat("PageActions");
    }

    public static BackAction getBackAction(PageDefinition page) {
        return page.getActions().stream().filter(a -> a instanceof BackAction).map(a -> (BackAction) a).findAny().orElse(null);
    }

    public static String getActionLoadingStateName(Action action) {
        String name = action.eClass().getInstanceClass().getSimpleName() + "LoadingState";
        return name.substring(0, 1).toLowerCase() + name.substring(1);
    }

    public static String getLoadingStateName(VisualElement element) {
        if (element instanceof Column) {
            return getLoadingStateName((Column) element);
        }
        String name = element.eClass().getInstanceClass().getSimpleName() + "LoadingState";
        return element.getName().substring(0, 1).toLowerCase() + element.getName().substring(1) + name;
    }

    private static String getLoadingStateName(Column column) {
        String name = column.eClass().getInstanceClass().getSimpleName() + "LoadingState";
        DataElement dataElement = column.eContainer() instanceof Table ? ((Table) column.eContainer()).getDataElement() : ((Link) column.eContainer()).getDataElement();
        String dataElementName = dataElement.getName();
        if (dataElement instanceof OperationParameterType) {
            OperationType operationType = (OperationType) dataElement.eContainer();
            dataElementName = operationType.getName();
        }
        return dataElementName.substring(0, 1).toLowerCase() + dataElementName.substring(1) + column.getName().substring(0, 1).toUpperCase() + column.getName().substring(1) + name;
    }

    public static List<String> getLoadingStateNames(Container container) {
        return getButtonWidgets(container).stream().map(widget -> getLoadingStateName(widget)).distinct().collect(Collectors.toList());
    }

    public static <T> int getItemValue(List<T> items, T item) {
        return items.indexOf(item);
    }

    public static int getNumberOfExtraColumns(Table table) {
        int numberOfRowActionColumns = getNumberOfRowActionColumns(table);
        int n = table.getActions().isEmpty() ? numberOfRowActionColumns : numberOfRowActionColumns - 1;
        return n < 1 ? 0 : n;
    }

    public static int getNumberOfExtraCells(Table table) {
        int numberOfRowActionColumns = getNumberOfRowActionColumns(table);
        int n = table.getActions().isEmpty() ? 0 : 1;
        return numberOfRowActionColumns < n ? n : 0;
    }

    private static int getNumberOfRowActionColumns(Table table) {
        return (int) (table.getRowActions().stream()
                .filter(a -> !(a instanceof ViewAction) && !(a instanceof EditAction && table.getPageDefinition().getIsPageTypeOperationInput()))
                .count());
    }

    public static Action getViewAction(Table table) {
        return table.getRowActions().stream().filter(Action::getIsViewAction).findFirst().orElseGet(() -> null);
    }

    public static String getOperationLabel(PageDefinition page, OperationType operationType) {
        var result = page.getActions().stream()
                .filter(action -> getXMIID(action.getDataElement()).equals(getXMIID(operationType)))
                .findFirst()
                .orElse(null);

        return result != null ? result.getLabel() : "";
    }

    public static List<FlutterL10NHelper.L10N> getMessages(Application application) {
        return Streams.concat(
                        reservedLabels(application).stream(),
                        l10nAllLabelElement(application).stream(),
                        l10nAllEnumValue(application).stream()
                )
                .distinct().sorted(Comparator.comparing(FlutterL10NHelper.L10N::getName))
                .collect(Collectors.toList());
    }

    public static boolean isCustomFileTypesAllowed(BinaryType binaryType) {
        return binaryType.getMimeTypes().stream().noneMatch(b -> b.getType().equals("*") && b.getSubType().equals("*"));
    }

    public static List<String> getAllowedExtensions(BinaryType binaryType) {
        List<String> extensions = new ArrayList<>();
        binaryType.getMimeTypes().stream().forEach(m -> extensions.addAll(getExtensions(m.getType() + "/" + m.getSubType())));
        return extensions;
    }

    public static String attributePath(AttributeType attributeType) {
        return "/".concat(attributeType.getOwnerPackageNameTokens().stream().collect(Collectors.joining("/"))
                .concat("/")
                .concat(attributeType.getOwnerSimpleName())
                .concat("/")).concat(attributeType.getName());
    }

    public static List<Button> getFeaturedActionsOfActionGroup(ActionGroup actionGroup) {
        return  actionGroup.getActions().subList(0, actionGroup.getFeaturedActions());
    }

    public static List<Button> getHiddenActionsOfActionGroup(ActionGroup actionGroup) {
        return  actionGroup.getActions().subList(actionGroup.getFeaturedActions(), actionGroup.getActions().size());
    }

    public static boolean hasHiddenActions(ActionGroup actionGroup) {
        return actionGroup.getActions().size() > actionGroup.getFeaturedActions();
    }
}
