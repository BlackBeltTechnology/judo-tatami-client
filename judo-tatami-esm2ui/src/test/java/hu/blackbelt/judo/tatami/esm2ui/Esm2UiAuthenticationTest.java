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
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.structure.*;
import hu.blackbelt.judo.meta.esm.type.StringType;
import hu.blackbelt.judo.meta.ui.Application;
import hu.blackbelt.judo.meta.ui.Authentication;
import org.junit.jupiter.api.*;

import java.util.*;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newActorTypeBuilder;
import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newClaimBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static hu.blackbelt.judo.meta.esm.structure.util.builder.StructureBuilders.*;
import static hu.blackbelt.judo.meta.esm.type.util.builder.TypeBuilders.newStringTypeBuilder;
import static org.junit.jupiter.api.Assertions.*;

public class Esm2UiAuthenticationTest extends AbstractModelTest {
	@Override
	public String getModelName() {
		return "Model";
	}

    @Test
    void testActorWithoutPrincipal() throws Exception {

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

        final Optional<Application> application = allUi(Application.class).filter(a -> a.getName().equals(actor.getFQName()))
                .findAny();
        assertTrue(application.isPresent());

        assertNull(application.get().getAuthentication());
    }

    @Test
    void testActorWithPrincipal() throws Exception {

        final String REALM_NAME = "sandbox";
        final String MODEL_NAME = "Model";
        final String ACTOR_TO_NAME = "Actor";
        final String PRINCIPAL_TO_NAME = "ActorTO";

        final StringType stringType = newStringTypeBuilder()
                .withName("String")
                .withMaxLength(256)
                .build();
        final DataMember emailAttribute = newDataMemberBuilder()
                .withName("myEmail")
                .withDataType(stringType)
                .withMemberType(MemberType.TRANSIENT)
                .build();
        final TransferObjectType principalTransferObject = newTransferObjectTypeBuilder()
                .withAttributes(emailAttribute)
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
                .withElements(Arrays.asList(principalTransferObject, actor, stringType))
                .build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class)
                .filter(a -> a.getName().equals(actor.getFQName()))
                .findAny();

        assertTrue(application.isPresent());

        Authentication auth = application.get().getAuthentication();

        assertNotNull(auth);
        assertEquals(REALM_NAME, auth.getRealm());
        assertEquals(1, auth.getClaims().size());

        hu.blackbelt.judo.meta.ui.Claim emailClaim = auth.getClaims().get(0);

        assertEquals(hu.blackbelt.judo.meta.ui.ClaimType.EMAIL, emailClaim.getType());
        assertEquals("myEmail", emailClaim.getAttributeType().getName());
    }
}
