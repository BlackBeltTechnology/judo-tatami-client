package hu.blackbelt.judo.tatami.esm2ui;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Ui
 * %%
 * Copyright (C) 2018 - 2025 BlackBelt Technology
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

import hu.blackbelt.judo.meta.esm.accesspoint.Access;
import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.esm.type.NumericType;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.tatami.client.utils.TransformationMode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

import java.util.*;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.*;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.*;
import static hu.blackbelt.judo.meta.esm.ui.util.builder.UiBuilders.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Benchmark test comparing ETL and ZETA transformation performance.
 */
public class Esm2UiBenchmarkTest extends AbstractModelTest {

    private static final int NUM_ENTITIES = 20;
    private static final int NUM_ITERATIONS = 5;

    @Override
    public String getModelName() {
        return "BenchmarkModel";
    }

    @Test
    void benchmarkTransformations(TestInfo testInfo) throws Exception {
        System.out.println("\n========================================");
        System.out.println("ESM2UI Transformation Benchmark");
        System.out.println("========================================");
        System.out.println("Model size: " + NUM_ENTITIES + " entities with views, forms, and tables");
        System.out.println("Iterations: " + NUM_ITERATIONS);
        System.out.println();

        // Warmup runs
        System.out.println("Warming up...");
        runTransformation(TransformationMode.ETL, testInfo, "warmup-etl");
        runTransformation(TransformationMode.ZETA, testInfo, "warmup-zeta");

        // Benchmark ETL
        long[] etlTimes = new long[NUM_ITERATIONS];
        System.out.println("\nRunning ETL benchmark...");
        for (int i = 0; i < NUM_ITERATIONS; i++) {
            etlTimes[i] = runTransformation(TransformationMode.ETL, testInfo, "etl-" + i);
            System.out.println("  ETL iteration " + (i + 1) + ": " + etlTimes[i] + "ms");
        }

        // Benchmark ZETA
        long[] zetaTimes = new long[NUM_ITERATIONS];
        System.out.println("\nRunning ZETA benchmark...");
        for (int i = 0; i < NUM_ITERATIONS; i++) {
            zetaTimes[i] = runTransformation(TransformationMode.ZETA, testInfo, "zeta-" + i);
            System.out.println("  ZETA iteration " + (i + 1) + ": " + zetaTimes[i] + "ms");
        }

        // Calculate statistics
        long etlAvg = Arrays.stream(etlTimes).sum() / NUM_ITERATIONS;
        long etlMin = Arrays.stream(etlTimes).min().orElse(0);
        long etlMax = Arrays.stream(etlTimes).max().orElse(0);

        long zetaAvg = Arrays.stream(zetaTimes).sum() / NUM_ITERATIONS;
        long zetaMin = Arrays.stream(zetaTimes).min().orElse(0);
        long zetaMax = Arrays.stream(zetaTimes).max().orElse(0);

        // Print results
        System.out.println("\n========================================");
        System.out.println("RESULTS");
        System.out.println("========================================");
        System.out.println();
        System.out.println("ETL Transformation:");
        System.out.println("  Average: " + etlAvg + "ms");
        System.out.println("  Min:     " + etlMin + "ms");
        System.out.println("  Max:     " + etlMax + "ms");
        System.out.println();
        System.out.println("ZETA Transformation:");
        System.out.println("  Average: " + zetaAvg + "ms");
        System.out.println("  Min:     " + zetaMin + "ms");
        System.out.println("  Max:     " + zetaMax + "ms");
        System.out.println();

        double speedup = (double) etlAvg / zetaAvg;
        if (speedup > 1) {
            System.out.println("ZETA is " + String.format("%.2f", speedup) + "x FASTER than ETL");
        } else {
            System.out.println("ETL is " + String.format("%.2f", 1/speedup) + "x FASTER than ZETA");
        }
        System.out.println("========================================\n");
    }

    private long runTransformation(TransformationMode mode, TestInfo testInfo, String suffix) throws Exception {
        // Reset models
        transformationMode = mode;
        setUp(testInfo);

        // Build large model
        buildLargeModel();

        // Measure transformation time
        long startTime = System.currentTimeMillis();
        transform();
        long endTime = System.currentTimeMillis();

        // Verify result
        Optional<Application> app = allUi(Application.class).findAny();
        assertTrue(app.isPresent(), "Application should be created");

        return endTime - startTime;
    }

    private void buildLargeModel() {
        StringType stringType = newStringTypeBuilder()
                .withName("String")
                .withMaxLength(256)
                .build();

        NumericType numericType = newNumericTypeBuilder()
                .withName("Integer")
                .withPrecision(9)
                .withScale(0)
                .build();

        ActorType actor = newActorTypeBuilder()
                .withName("BenchmarkActor")
                .withRealm("benchmark")
                .build();

        List<EntityType> entities = new ArrayList<>();
        List<Access> accesses = new ArrayList<>();

        // Create entities with views, forms, and tables
        for (int i = 0; i < NUM_ENTITIES; i++) {
            String entityName = "Entity" + i;

            // Create attributes
            DataMember nameAttr = newDataMemberBuilder()
                    .withName("name")
                    .withMemberType(MemberType.STORED)
                    .withDataType(stringType)
                    .build();
            nameAttr.setBinding(nameAttr);

            DataMember codeAttr = newDataMemberBuilder()
                    .withName("code")
                    .withMemberType(MemberType.STORED)
                    .withDataType(stringType)
                    .build();
            codeAttr.setBinding(codeAttr);

            DataMember valueAttr = newDataMemberBuilder()
                    .withName("value")
                    .withMemberType(MemberType.STORED)
                    .withDataType(numericType)
                    .build();
            valueAttr.setBinding(valueAttr);

            // Create view
            var view = newTransferObjectViewBuilder()
                    .withName(entityName + "View")
                    .withComponents(
                            newGroupBuilder()
                                    .withName("main")
                                    .withComponents(
                                            newDataFieldBuilder()
                                                    .withName("name")
                                                    .withDataFeature(nameAttr)
                                                    .build(),
                                            newDataFieldBuilder()
                                                    .withName("code")
                                                    .withDataFeature(codeAttr)
                                                    .build(),
                                            newDataFieldBuilder()
                                                    .withName("value")
                                                    .withDataFeature(valueAttr)
                                                    .build()
                                    )
                                    .build()
                    )
                    .build();

            // Create form
            var form = newTransferObjectFormBuilder()
                    .withName(entityName + "Form")
                    .withComponents(
                            newGroupBuilder()
                                    .withName("main")
                                    .withComponents(
                                            newDataFieldBuilder()
                                                    .withName("name")
                                                    .withDataFeature(nameAttr)
                                                    .build(),
                                            newDataFieldBuilder()
                                                    .withName("code")
                                                    .withDataFeature(codeAttr)
                                                    .build()
                                    )
                                    .build()
                    )
                    .build();

            // Create table
            var table = newTransferObjectTableBuilder()
                    .withName(entityName + "Table")
                    .withColumns(
                            newDataColumnBuilder()
                                    .withName("name")
                                    .withDataFeature(nameAttr)
                                    .build(),
                            newDataColumnBuilder()
                                    .withName("code")
                                    .withDataFeature(codeAttr)
                                    .build(),
                            newDataColumnBuilder()
                                    .withName("value")
                                    .withDataFeature(valueAttr)
                                    .build()
                    )
                    .build();

            // Create entity
            EntityType entity = newEntityTypeBuilder()
                    .withName(entityName)
                    .withAttributes(nameAttr, codeAttr, valueAttr)
                    .withView(view)
                    .withForm(form)
                    .withTable(table)
                    .withCreateable(true)
                    .withUpdateable(true)
                    .withDeleteable(true)
                    .build();
            entity.setMappedEntity(entity);

            entities.add(entity);

            // Create access
            Access access = newAccessBuilder()
                    .withName(entityName.toLowerCase())
                    .withTarget(entity)
                    .withLower(0)
                    .withUpper(-1)
                    .withCreateable(true)
                    .build();
            accesses.add(access);
        }

        // Add relations between entities (each entity relates to next 3)
        for (int i = 0; i < NUM_ENTITIES; i++) {
            EntityType entity = entities.get(i);
            List<OneWayRelationMember> relations = new ArrayList<>();

            for (int j = 1; j <= 3; j++) {
                int targetIdx = (i + j) % NUM_ENTITIES;
                EntityType target = entities.get(targetIdx);

                OneWayRelationMember relation = newOneWayRelationMemberBuilder()
                        .withName("rel" + target.getName())
                        .withTarget(target)
                        .withLower(0)
                        .withUpper(-1)
                        .withMemberType(MemberType.STORED)
                        .withRelationKind(RelationKind.ASSOCIATION)
                        .build();
                relation.setBinding(relation);
                relations.add(relation);
            }

            useEntityType(entity).withRelations(relations.toArray(new OneWayRelationMember[0])).build();
        }

        useActorType(actor).withAccesses(accesses.toArray(new Access[0])).build();

        Model model = newModelBuilder()
                .withName("BenchmarkModel")
                .withElements(actor)
                .withElements(stringType, numericType)
                .withElements(entities.toArray(new EntityType[0]))
                .build();

        esmModel.addContent(model);
    }
}
