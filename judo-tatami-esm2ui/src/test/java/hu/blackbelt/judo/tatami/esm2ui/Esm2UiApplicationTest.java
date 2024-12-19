package hu.blackbelt.judo.tatami.esm2ui;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newActorTypeBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.ui.Application;

public class Esm2UiApplicationTest extends AbstractModelTest {
    
	@Override
	public String getModelName() {
		return "Model";
	}

    @Test
    void testActorDefaultLanguage() throws Exception {

        final String REALM_NAME = "sandbox";
        final String MODEL_NAME = "Model";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm(REALM_NAME)
                .withDefaultLanguage("en-GB")
                .build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());

        assertEquals(application.get().getDefaultLanguage(), "en-GB");
    }
    
    @Test
    void testActorApplicationExtras() throws Exception {

        final String REALM_NAME = "sandbox";
        final String MODEL_NAME = "Model";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withRealm(REALM_NAME)
                .withApplicationLogo("yolo.png")
                .withApplicationIcon("icon.png")
                .withApplicationTitle("The Title")
                .withApplicationBackgroundImage("cat.gif")
                .build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());

        assertEquals(application.get().getLogo(), "yolo.png");
        assertEquals(application.get().getIcon(), "icon.png");
        assertEquals(application.get().getTitle(), "The Title");
        assertEquals(application.get().getBackgroundImage(), "cat.gif");
    }

    @Test
    void testActorApplicationModelName() throws Exception {
        final String MODEL_NAME = "Model";
        final String ACTOR_TYPE_NAME = "Actor";

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withSupportGuestAccess(true)
                .build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withElements(actor).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());
        assertTrue(application.get().isSupportGuestAccess());
        assertEquals(application.get().getModelName(), MODEL_NAME);
    }
    
}
