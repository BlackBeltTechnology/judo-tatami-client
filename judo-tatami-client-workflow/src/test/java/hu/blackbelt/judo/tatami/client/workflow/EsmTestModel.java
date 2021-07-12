package hu.blackbelt.judo.tatami.client.workflow;

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccessBuilder;
import hu.blackbelt.judo.meta.esm.accesspoint.util.builder.ActorTypeBuilder;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.util.builder.ModelBuilder;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.structure.TwoWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.util.builder.EntityTypeBuilder;
import hu.blackbelt.judo.meta.esm.structure.util.builder.MappingBuilder;
import hu.blackbelt.judo.meta.esm.structure.util.builder.TransferObjectTypeBuilder;
import hu.blackbelt.judo.meta.esm.structure.util.builder.TwoWayRelationMemberBuilder;
import hu.blackbelt.judo.tatami.esm2ui.SimpleOrderModel;
import org.eclipse.emf.common.util.URI;

import java.io.IOException;

import static hu.blackbelt.judo.meta.esm.accesspoint.ActorKind.SYSTEM;
import static hu.blackbelt.judo.meta.esm.runtime.EsmModel.buildEsmModel;
import static hu.blackbelt.judo.meta.esm.structure.MemberType.STORED;
import static hu.blackbelt.judo.meta.esm.structure.RelationKind.ASSOCIATION;
import static java.util.Arrays.asList;

public class EsmTestModel {

    public static final String MODEL_NAME = "test";

    public static final String FILE_LOCATION = "target/test-classes/esm/" + MODEL_NAME + "-esm.model";


    public static void createEsmModelAndSave() throws EsmModel.EsmValidationException, IOException {
        EsmModel esmModel = buildEsmModel().uri(URI.createURI(FILE_LOCATION)).name(MODEL_NAME).build();

        esmModel.addContent(SimpleOrderModel.createSimpleOrderModel());
        esmModel.saveEsmModel();
    }

}
