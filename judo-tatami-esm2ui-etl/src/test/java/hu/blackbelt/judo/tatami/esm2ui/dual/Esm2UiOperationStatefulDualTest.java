package hu.blackbelt.judo.tatami.esm2ui.dual;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Ui
 * %%
 * Copyright (C) 2018 - 2026 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.operation.Operation;
import hu.blackbelt.judo.meta.esm.operation.OperationType;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newInheritedOperationReferenceBuilder;
import static hu.blackbelt.judo.meta.esm.operation.util.builder.OperationBuilders.newOperationBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * JNG-6476: {@code OperationType.isStateful} decides the HTTP method in the generated REST client, so it has to be the
 * flag of the operation the backend executes: for a MAPPED operation that is the bound operation of the entity.
 */
@Tag("dual")
@Tag("etl-parity")
class Esm2UiOperationStatefulDualTest extends AbstractDualTest {

    @Test
    @DisplayName("JNG-6476: isStateful is the flag of the executed operation")
    void statefulOfExecutedOperation(TestInfo testInfo) throws Exception {
        Map<String, Boolean> expected = new TreeMap<>(Map.of(
                "boundStateless", false,
                "boundStateful", true,
                "boundAbstract", true,
                "mappedToStateless", false,
                "mappedToStateful", true,
                "mappedToAbstract", true,
                "statelessInstance", false,
                "statelessStatic", false,
                "statefulStatic", true));

        DualResult result = runDual(model(), testInfo);

        assertEquals(expected, stateful(result.etlUiModel()), "ETL");
        assertEquals(expected, stateful(result.zetaUiModel()), "Zeta");
    }

    private static Model model() {
        StringType string = OrderModelBuilders.string();
        DataMember name = OrderModelBuilders.attribute(string, "name");
        EntityType entity = OrderModelBuilders.entity("Planet", List.of(name), List.of());
        entity.setAbstract(true); // required for the abstract operation
        entity.getOperations().addAll(List.of(
                operation("boundStateless", OperationType.INSTANCE, false, ""),
                operation("boundStateful", OperationType.INSTANCE, true, ""),
                operation("boundAbstract", OperationType.ABSTRACT, false, "")));

        TransferObjectType view = newTransferObjectTypeBuilder().withName("PlanetView")
                .withMapping(newMappingBuilder().withTarget(entity).build())
                .withAttributes(newDataMemberBuilder().withName("name").withDataType(string)
                        .withMemberType(MemberType.MAPPED).withBinding(name).build())
                // flags of the mapped operations are the opposite of the bound ones
                .withOperations(
                        operation("mappedToStateless", OperationType.MAPPED, true, "boundStateless"),
                        operation("mappedToStateful", OperationType.MAPPED, false, "boundStateful"),
                        operation("mappedToAbstract", OperationType.MAPPED, false, "boundAbstract"),
                        operation("statelessInstance", OperationType.INSTANCE, false, ""),
                        operation("statelessStatic", OperationType.STATIC, false, ""),
                        operation("statefulStatic", OperationType.STATIC, true, ""))
                .build();
        OrderModelBuilders.formAndTable(view);
        OrderModelBuilders.ActorParts actor = OrderModelBuilders.actor("actor", "TestApplication", view);
        return OrderModelBuilders.model(string, entity, view, actor.application(), actor.actor());
    }

    private static Operation operation(String name, OperationType type, boolean stateful, String binding) {
        return newOperationBuilder().withName(name).withOperationType(type).withStateful(stateful).withBinding(binding)
                .withInherited(newInheritedOperationReferenceBuilder().build()).build();
    }

    private static Map<String, Boolean> stateful(UiModel ui) {
        Map<String, Boolean> stateful = new TreeMap<>();
        ui.getResource().getAllContents().forEachRemaining(o -> {
            if (o instanceof hu.blackbelt.judo.meta.ui.data.OperationType operation) {
                stateful.put(operation.getName(), operation.isIsStateful());
            }
        });
        return stateful;
    }
}
