package hu.blackbelt.judo.tatami.esm2ui;

/*-
 * #%L
 * Judo :: Tatami :: Esm2Ui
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

import hu.blackbelt.judo.meta.esm.accesspoint.*;
import hu.blackbelt.judo.meta.esm.namespace.Annotation;
import hu.blackbelt.judo.meta.esm.namespace.MimeType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.BinaryType;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.Authentication;
import hu.blackbelt.judo.meta.ui.data.AttributeType;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.tatami.client.utils.TransformationMode;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.*;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newActorTypeBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newClaimBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.*;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newBinaryTypeBuilder;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static org.junit.jupiter.api.Assertions.*;

public class Esm2UiAuthenticationTest extends AbstractModelTest {
	@Override
	public String getModelName() {
		return "Model";
	}

    @ParameterizedTest(name = "{0}")
    @MethodSource("etlOnly")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testActorWithoutPrincipal(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

        final String REALM_NAME = "sandbox";
        final String MODEL_NAME = "Model";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm(REALM_NAME)
                .build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());

        assertNull(application.get().getAuthentication());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("etlOnly")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testActorWithPrincipal(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

        final String REALM_NAME = "sandbox";
        final String MODEL_NAME = "Model";
        final String ACTOR_TO_NAME = "Actor";
        final String PRINCIPAL_TO_NAME = "ActorTO";

        final MimeType imagePng = newMimeTypeBuilder().withType("image").withSubType("png").build();
        final Annotation profilePicture = newAnnotationBuilder().withName("profilePicture").build();
        final StringType stringType = newStringTypeBuilder()
                .withName("String")
                .withMaxLength(256)
                .build();
        final BinaryType binaryType = newBinaryTypeBuilder()
                .withName("Binary")
                .withMimeTypes(imagePng)
                .build();
        final DataMember emailAttribute = newDataMemberBuilder()
                .withName("myEmail")
                .withDataType(stringType)
                .withMemberType(MemberType.TRANSIENT)
                .build();
        final DataMember profilePictureDataMember = newDataMemberBuilder()
                .withName("myPicture")
                .withDataType(binaryType)
                .withAppliedAnnotations(profilePicture)
                .withMemberType(MemberType.TRANSIENT)
                .build();
        final TransferObjectType principalTransferObject = newTransferObjectTypeBuilder()
                .withAttributes(emailAttribute, profilePictureDataMember)
                .withName(PRINCIPAL_TO_NAME)
                .build();
        final Claim claimEmail = newClaimBuilder()
                .withClaimType(ClaimType.EMAIL)
                .withAttribute(emailAttribute)
                .build();
        final ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TO_NAME)
                .withPrincipal(principalTransferObject)
                .withClaims(List.of(claimEmail))
                .withRealm(REALM_NAME)
                .build();

        useTransferObjectType(principalTransferObject).withActorType(actor).build();

        final Model model = newModelBuilder()
                .withName(MODEL_NAME)
                .withElements(Arrays.asList(principalTransferObject, actor, stringType, binaryType))
                .withAnnotations(profilePicture)
                .withMimeTypes(imagePng)
                .build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class)
        		.filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();

        assertTrue(application.isPresent());

        ClassType principalClass = (ClassType) application.get().getClassTypes().stream().filter(c -> ((ClassType) c).getName().equals(principalTransferObject.getName())).findFirst().orElseThrow();

        assertNotNull(principalClass);
        AttributeType profilePictureAttribute = principalClass.getAttributes().stream().filter(a -> a.isIsProfilePicture()).findFirst().orElseThrow();
        assertEquals("myPicture", profilePictureAttribute.getName());
        assertEquals("Binary", profilePictureAttribute.getDataType().getName());

        Authentication auth = application.get().getAuthentication();

        assertNotNull(auth);
        assertEquals(REALM_NAME, auth.getRealm());
        assertEquals(1, auth.getClaims().size());

        hu.blackbelt.judo.meta.ui.Claim emailClaim = auth.getClaims().get(0);

        assertEquals(hu.blackbelt.judo.meta.ui.ClaimType.EMAIL, emailClaim.getType());
        assertEquals("myEmail", emailClaim.getAttributeType().getName());
    }
}
