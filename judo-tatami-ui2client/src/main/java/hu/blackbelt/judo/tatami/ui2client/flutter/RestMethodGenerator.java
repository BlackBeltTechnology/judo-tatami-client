package hu.blackbelt.judo.tatami.ui2client.flutter;

import com.github.jknack.handlebars.internal.lang3.StringUtils;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.meta.ui.data.OperationType;
import hu.blackbelt.judo.meta.ui.data.RelationType;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static hu.blackbelt.judo.tatami.ui2client.flutter.FlutterHelper.*;

public class RestMethodGenerator {
    public static List<RestMethod> restMethods(Application application) {
        List<RestMethod> methods = new ArrayList<>();
        ClassType principal = application.getPrincipal();

        List<ClassType> classTypesList = application.getDataElements().stream()
                .filter(f -> !((ClassType) f).isIsActor())
                .map(c -> (ClassType) c)
                .collect(Collectors.toList());

        addMetaMethod(application.getActor(), methods);

        if (principal != null) {
            addPrincipalMethod(principal, methods);
        }

        classTypesList.forEach(classType -> {
            String prefix = StringUtils.uncapitalize(fqClass(classType.getTransferObjectTypeName()));

            addMethodsForClassType(classType, prefix, methods);

            classType.getOperations().forEach(operation -> {
                addMethodForClassTypeOperation(classType, operation, methods);
            });

            classType.getRelations().forEach(relationType -> {
                String relationPrefix = StringUtils.uncapitalize(fqVariable(classType.getName()));

                addMethodsForClassTypeRelationshipType(classType, relationType, relationPrefix, methods);
            });
        });

        List<RelationType> relationTypes = application.getRelationTypes();

        relationTypes.forEach(relationType -> {
            ClassType owner = (ClassType) relationType.getOwner();
            String relationPrefix = StringUtils.uncapitalize(fqVariable(owner.getName()));

            addMethodsForRelationType(owner, relationType, relationPrefix, methods);

            relationType.getTarget().getRelations().forEach(targetRelationType -> {
                String relationTargetPrefix = StringUtils.uncapitalize(fqVariable(relationType.getTarget().getName()));

                addMethodsForRelationTypeTargetRelationType(relationType, targetRelationType, relationTargetPrefix, methods);
            });
        });

        return methods;
    }

    private static void addMetaMethod(ClassType actor, List<RestMethod> methods) {
        String prefix = StringUtils.uncapitalize(fqClass(actor.getName()));
        RestMethod restMethod = new RestMethod(
                "JudoMetaData",
                prefix + "Metadata",
                actor,
                "META",
                getRestPathForClassType(actor, "/~meta"),
                "GET",
                null
        );
        restMethod.addNamedParam("Options", "options");

        methods.add(restMethod);
    }

    private static void addPrincipalMethod(ClassType principal, List<RestMethod> methods) {
        String prefix = StringUtils.uncapitalize(fqClass(principal.getTransferObjectTypeName()));
        RestMethod restMethod = new RestMethod(
                "dynamic",
                prefix,
                principal,
                "PRINCIPAL",
                getRestPathForClassType(principal, "/~principal").replace("Principal", ""),
                "GET",
                null
        );
        restMethod.addNamedParam("Options", "options");

        methods.add(restMethod);
    }

    private static void addMethodsForClassType(ClassType classType, String prefix, List<RestMethod> methods) {
        if (classType.getIsClassBehaviourTypeTemplateable()) {
            RestMethod restMethod = new RestMethod(
                    "dynamic",
                    prefix + "GetTemplate" + className(classType.getName()),
                    classType,
                    "CLASS_TEMPLATE",
                    getRestPathForClassType(classType, "/~template"),
                    "GET",
                    null
            );
            restMethod.addNamedParam("Options", "options");

            methods.add(restMethod);
        }

        if (classType.getIsClassBehaviourTypeRefreshable()) {
            // {{ fqVariable class.transferObjectTypeName }}RefreshInstance{{ fqClass name }}
            RestMethod restMethod = new RestMethod(
                    "dynamic",
                    fqVariable(classType.getTransferObjectTypeName()) + "RefreshInstance" + fqClass(classType.getName()),
                    classType,
                    "CLASS_REFRESH",
                    getRestPathForClassType(classType, "/~get"),
                    "POST",
                    null
            );
            restMethod.addParam("String", "xJudoSignedIdentifier");
            restMethod.addNamedParam("RestSerializable", "input");
            restMethod.addNamedParam("Options", "options");

            methods.add(restMethod);
        }

        if (classType.getIsClassBehaviourTypeDeletable()) {
            RestMethod restMethod = new RestMethod(
                    "void",
                    fqVariable(classType.getTransferObjectTypeName()) + "DeleteInstance" + fqClass(classType.getName()),
                    classType,
                    "CLASS_DELETE",
                    getRestPathForClassType(classType, "/~delete"),
                    "POST",
                    null
            );
            restMethod.addParam("String", "xJudoSignedIdentifier");
            restMethod.addNamedParam("Options", "options");

            methods.add(restMethod);
        }

        if (classType.getIsClassBehaviourTypeUpdateValidatable()) {
            RestMethod restMethod = new RestMethod(
                    "dynamic",
                    fqVariable(classType.getTransferObjectTypeName()) + "ValidateUpdateInstance" + fqClass(classType.getName()),
                    classType,
                    "CLASS_VALIDATE_UPDATE",
                    getRestPathForClassType(classType, "/~validate"),
                    "POST",
                    null
            );
            restMethod.addParam("String", "xJudoSignedIdentifier");
            restMethod.addParam("RestSerializable", "input");
            restMethod.addNamedParam("Options", "options");

            methods.add(restMethod);
        }

        if (classType.getIsClassBehaviourTypeUpdatable()) {
            RestMethod restMethod = new RestMethod(
                    "dynamic",
                    fqVariable(classType.getTransferObjectTypeName()) + "UpdateInstance" + fqClass(classType.getName()),
                    classType,
                    "CLASS_UPDATE",
                    getRestPathForClassType(classType, "/~update"),
                    "POST",
                    null
            );
            restMethod.addParam("String", "xJudoSignedIdentifier");
            restMethod.addParam("RestSerializable", "input");
            restMethod.addNamedParam("Options", "options");

            methods.add(restMethod);
        }
    }

    private static void addMethodForClassTypeOperation(ClassType classType, OperationType operation, List<RestMethod> methods) {
        String operationPrefix = StringUtils.uncapitalize(fqVariable(operation.getOwner().getName()));
        RestMethod restMethod = new RestMethod(
                operation.getOutput() != null ? "dynamic" : "void",
                operationPrefix + className(operation.getName()),
                classType,
                "CLASS_OPERATION",
                getRestPathForClassType(classType, "/" + operation.getName()),
                "POST",
                null
        );
        restMethod.addParam("String",  "xJudoSignedIdentifier");
        restMethod.addParam("RestSerializable",  "input");
        restMethod.addNamedParam("Options", "options");

        methods.add(restMethod);
    }

    private static void addMethodsForClassTypeRelationshipType(ClassType classType, RelationType relationType, String relationPrefix, List<RestMethod> methods) {
        if (relationType.getIsRelationBehaviourTypeRangeable()) {
            RestMethod restMethod = new RestMethod(
                    "List<dynamic>",
                    relationPrefix + "GetRangeReference" + fqClass(relationType.getName()),
                    classType,
                    "RELATION_RANGE",
                    getRestPathForClassType(classType, "/" + relationType.getName() + "/~range"),
                    "POST",
                    null
            );
            restMethod.addNamedParam("Options", "options");
            restMethod.addNamedParam("RestSerializable", "input");

            // prevent insertion of duplicates
            if (methods.stream().noneMatch(restMethodStored -> restMethodStored.getPath().equals(restMethod.getPath()))) {
                methods.add(restMethod);
            }
        }

        if (relationType.getIsRelationBehaviourTypeSetable()) {
            RestMethod restMethod = new RestMethod(
                    "void",
                    relationPrefix + "SetReference" + fqClass(relationType.getName()),
                    classType,
                    "RELATION_SET",
                    getRestPathForClassType(classType, "/~update/" + relationType.getName() + "/~set"),
                    "POST",
                    null
            );
            restMethod.addParam("String",  "xJudoSignedIdentifier");
            restMethod.addParam(relationType.isIsCollection() ? "SingleReferenceList" : "RestSerializable",  "input");
            restMethod.addNamedParam("Options", "options");

            // prevent insertion of duplicates
            if (methods.stream().noneMatch(restMethodStored -> restMethodStored.getPath().equals(restMethod.getPath()))) {
                methods.add(restMethod);
            }
        }

        if (relationType.getIsRelationBehaviourTypeUnsetable()) {
            RestMethod restMethod = new RestMethod(
                    "void",
                    relationPrefix + "UnsetReference" + fqClass(relationType.getName()),
                    classType,
                    "RELATION_UNSET",
                    getRestPathForClassType(classType, "/~update/" + relationType.getName() + "/~unset"),
                    "POST",
                    null
            );
            restMethod.addParam("String",  "xJudoSignedIdentifier");
            restMethod.addNamedParam("Options", "options");

            // prevent insertion of duplicates
            if (methods.stream().noneMatch(restMethodStored -> restMethodStored.getPath().equals(restMethod.getPath()))) {
                methods.add(restMethod);
            }
        }

        if (relationType.getIsRelationBehaviourTypeAddable()) {
            RestMethod restMethod = new RestMethod(
                    "void",
                    relationPrefix + "AddReference" + fqClass(relationType.getName()),
                    classType,
                    "RELATION_ADD",
                    getRestPathForClassType(classType, "/~update/" + relationType.getName() + "/~add"),
                    "POST",
                    null
            );
            restMethod.addParam("String",  "xJudoSignedIdentifier");
            restMethod.addParam("SingleReferenceList",  "input");
            restMethod.addNamedParam("Options", "options");

            // prevent insertion of duplicates
            if (methods.stream().noneMatch(restMethodStored -> restMethodStored.getPath().equals(restMethod.getPath()))) {
                methods.add(restMethod);
            }
        }

        if (relationType.getIsRelationBehaviourTypeRemovable()) {
            RestMethod restMethod = new RestMethod(
                    "void",
                    relationPrefix + "RemoveReference" + fqClass(relationType.getName()),
                    classType,
                    "RELATION_REMOVE",
                    getRestPathForClassType(classType, "/~update/" + relationType.getName() + "/~remove"),
                    "POST",
                    null
            );
            restMethod.addParam("String",  "xJudoSignedIdentifier");
            restMethod.addParam("SingleReferenceList",  "input");
            restMethod.addNamedParam("Options", "options");

            // prevent insertion of duplicates
            if (methods.stream().noneMatch(restMethodStored -> restMethodStored.getPath().equals(restMethod.getPath()))) {
                methods.add(restMethod);
            }
        }
    }

    private static void addMethodsForRelationType(ClassType owner, RelationType relationType, String relationPrefix, List<RestMethod> methods) {
        if (relationType.getIsRelationBehaviourTypeListable() && !relationType.isIsCollection()) {
            RestMethod restMethod = new RestMethod(
                    "dynamic",
                    relationPrefix + "List" + fqClass(relationType.getName()),
                    relationType.getTarget(),
                    "RELATION_GET_SINGLE",
                    getRestPathForClassType(owner, "/" + relationType.getName() + "/~get"),
                    "POST",
                    null
            );
            restMethod.addParam("String",  "xJudoSignedIdentifier");
            restMethod.addNamedParam("RestSerializable",  "input");
            restMethod.addNamedParam("Options", "options");

            // prevent insertion of duplicates
            if (methods.stream().noneMatch(restMethodStored -> restMethodStored.getPath().equals(restMethod.getPath()))) {
                methods.add(restMethod);
            }
        }

        if (relationType.getIsRelationBehaviourTypeListable() && relationType.isIsCollection()) {
            RestMethod restMethod = new RestMethod(
                    "List<dynamic>",
                    relationPrefix + "List" + fqClass(relationType.getName()),
                    relationType.getTarget(),
                    "RELATION_GET_COLLECTION",
                    getRestPathForClassType(owner, "/" + relationType.getName() + "/~list"),
                    "POST",
                    null
            );
            restMethod.addParam("String",  "xJudoSignedIdentifier");
            restMethod.addNamedParam("RestSerializable",  "input");
            restMethod.addNamedParam("Options", "options");

            // prevent insertion of duplicates
            if (methods.stream().noneMatch(restMethodStored -> restMethodStored.getPath().equals(restMethod.getPath()))) {
                methods.add(restMethod);
            }
        }

        if (relationType.getIsRelationBehaviourTypeCreatable()) {
            String pathFiller = owner.isIsActor() ? "/" : "/~update/";
            RestMethod restMethod = new RestMethod(
                    "dynamic",
                    relationPrefix + "CreateInstance" + fqClass(relationType.getName()),
                    owner,
                    "RELATION_CREATE",
                    getRestPathForClassType(owner, pathFiller + relationType.getName() + "/~create"),
                    "POST",
                    null
            );
            restMethod.addParam("String",  "xJudoSignedIdentifier");
            restMethod.addParam("RestSerializable",  "input");
            restMethod.addNamedParam("Options", "options");

            // prevent insertion of duplicates
            if (methods.stream().noneMatch(restMethodStored -> restMethodStored.getPath().equals(restMethod.getPath()))) {
                methods.add(restMethod);
            }
        }

        if (relationType.getIsRelationBehaviourTypeCreateValidatable()) {
            String pathFiller = owner.isIsActor() ? "/" : "/~update/";
            RestMethod restMethod = new RestMethod(
                    "dynamic",
                    relationPrefix + "ValidateCreateInstance" + fqClass(relationType.getName()),
                    owner,
                    "RELATION_VALIDATE_CREATE",
                    getRestPathForClassType(owner, pathFiller + relationType.getName() + "/~validate"),
                    "POST",
                    null
            );
            restMethod.addParam("String",  "xJudoSignedIdentifier");
            restMethod.addParam("RestSerializable",  "input");
            restMethod.addNamedParam("Options", "options");

            // prevent insertion of duplicates
            if (methods.stream().noneMatch(restMethodStored -> restMethodStored.getPath().equals(restMethod.getPath()))) {
                methods.add(restMethod);
            }
        }
    }

    private static void addMethodsForRelationTypeTargetRelationType(RelationType relationType, RelationType targetRelationType, String relationTargetPrefix, List<RestMethod> methods) {
        if (targetRelationType.getIsRelationBehaviourTypeRangeable()) {
            RestMethod restMethod = new RestMethod(
                    "List<dynamic>",
                    relationTargetPrefix + "GetRangeReference" + fqClass(targetRelationType.getName()),
                    relationType.getTarget(),
                    "RELATION_RANGE",
                    getRestPathForClassType(relationType.getTarget(), "/" + targetRelationType.getName() + "/~range"),
                    "POST",
                    null
            );
            restMethod.addNamedParam("Options", "options");
            restMethod.addNamedParam("RestSerializable", "input");

            // prevent insertion of duplicates
            if (methods.stream().noneMatch(restMethodStored -> restMethodStored.getPath().equals(restMethod.getPath()))) {
                methods.add(restMethod);
            }
        }

        if (targetRelationType.getIsRelationBehaviourTypeSetable()) {
            RestMethod restMethod = new RestMethod(
                    "void",
                    relationTargetPrefix + "SetReference" + fqClass(targetRelationType.getName()),
                    relationType.getTarget(),
                    "RELATION_SET",
                    getRestPathForClassType(relationType.getTarget(), "/~update/" + targetRelationType.getName() + "/~set"),
                    "POST",
                    null
            );
            restMethod.addParam("String",  "xJudoSignedIdentifier");
            restMethod.addParam(targetRelationType.isIsCollection() ? "SingleReferenceList" : "RestSerializable",  "input");
            restMethod.addNamedParam("Options", "options");

            // prevent insertion of duplicates
            if (methods.stream().noneMatch(restMethodStored -> restMethodStored.getPath().equals(restMethod.getPath()))) {
                methods.add(restMethod);
            }
        }

        if (targetRelationType.getIsRelationBehaviourTypeUnsetable()) {
            RestMethod restMethod = new RestMethod(
                    "void",
                    relationTargetPrefix + "UnsetReference" + fqClass(targetRelationType.getName()),
                    relationType.getTarget(),
                    "RELATION_UNSET",
                    getRestPathForClassType(relationType.getTarget(), "/~update/" + targetRelationType.getName() + "/~unset"),
                    "POST",
                    null
            );
            restMethod.addParam("String",  "xJudoSignedIdentifier");
            restMethod.addNamedParam("Options", "options");

            // prevent insertion of duplicates
            if (methods.stream().noneMatch(restMethodStored -> restMethodStored.getPath().equals(restMethod.getPath()))) {
                methods.add(restMethod);
            }
        }

        if (targetRelationType.getIsRelationBehaviourTypeAddable()) {
            RestMethod restMethod = new RestMethod(
                    "void",
                    relationTargetPrefix + "AddReference" + fqClass(targetRelationType.getName()),
                    relationType.getTarget(),
                    "RELATION_ADD",
                    getRestPathForClassType(relationType.getTarget(), "/~update/" + targetRelationType.getName() + "/~add"),
                    "POST",
                    null
            );
            restMethod.addParam("String",  "xJudoSignedIdentifier");
            restMethod.addParam("SingleReferenceList",  "input");
            restMethod.addNamedParam("Options", "options");

            // prevent insertion of duplicates
            if (methods.stream().noneMatch(restMethodStored -> restMethodStored.getPath().equals(restMethod.getPath()))) {
                methods.add(restMethod);
            }
        }

        if (targetRelationType.getIsRelationBehaviourTypeRemovable()) {
            RestMethod restMethod = new RestMethod(
                    "void",
                    relationTargetPrefix + "RemoveReference" + fqClass(targetRelationType.getName()),
                    relationType.getTarget(),
                    "RELATION_REMOVE",
                    getRestPathForClassType(relationType.getTarget(), "/~update/" + targetRelationType.getName() + "/~remove"),
                    "POST",
                    null
            );
            restMethod.addParam("String",  "xJudoSignedIdentifier");
            restMethod.addParam("SingleReferenceList",  "input");
            restMethod.addNamedParam("Options", "options");

            // prevent insertion of duplicates
            if (methods.stream().noneMatch(restMethodStored -> restMethodStored.getPath().equals(restMethod.getPath()))) {
                methods.add(restMethod);
            }
        }
    }
}
