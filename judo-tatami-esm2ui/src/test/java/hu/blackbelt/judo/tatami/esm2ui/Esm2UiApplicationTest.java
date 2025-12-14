package hu.blackbelt.judo.tatami.esm2ui;

import static hu.blackbelt.judo.meta.esm.accesspoint.util.builder.AccesspointBuilders.newActorTypeBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newAnnotationBuilder;
import static hu.blackbelt.judo.meta.esm.namespace.util.builder.NamespaceBuilders.newModelBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import hu.blackbelt.judo.meta.esm.namespace.Annotation;
import hu.blackbelt.judo.meta.esm.ui.MenuOrientation;
import hu.blackbelt.judo.meta.ui.MenuLayout;
import hu.blackbelt.judo.meta.ui.data.ClassType;
import hu.blackbelt.judo.tatami.client.utils.TransformationMode;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import hu.blackbelt.judo.meta.esm.accesspoint.ActorType;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.ui.Application;

public class Esm2UiApplicationTest extends AbstractModelTest {
    
	@Override
	public String getModelName() {
		return "Model";
	}

    @ParameterizedTest(name = "{0}")
    @MethodSource("etlOnly")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testActorDefaultLanguage(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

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
    
    @ParameterizedTest(name = "{0}")
    @MethodSource("etlOnly")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testActorApplicationExtras(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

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
                .withMenuOrientation(MenuOrientation.HORIZONTAL)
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
        assertEquals(MenuLayout.HORIZONTAL, application.get().getDefaultMenuLayout());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("etlOnly")  // TODO: Change to transformationModes when ZETA is fully implemented
    void testActorApplicationModelName(TransformationMode mode, TestInfo testInfo) throws Exception {
        setUpWithMode(mode, testInfo);

        final String MODEL_NAME = "Model";
        final String ACTOR_TYPE_NAME = "Actor";

        Annotation hello = newAnnotationBuilder().withName("hello").build();

        ActorType actor = newActorTypeBuilder()
                .withName(ACTOR_TYPE_NAME)
                .withSupportGuestAccess(true)
                .withAppliedAnnotations(hello)
                .build();

        final Model model = newModelBuilder().withName(MODEL_NAME)
                .withAnnotations(hello)
                .withElements(actor).build();

        esmModel.addContent(model);

        transform();

        final Optional<Application> application = allUi(Application.class).filter(a -> actor.getFQName().endsWith(a.getName()))
                .findAny();
        assertTrue(application.isPresent());
        assertTrue(application.get().isSupportGuestAccess());
        assertEquals(MODEL_NAME, application.get().getModelName());
        assertEquals(1, application.get().getAvailableAnnotations().size());
        assertEquals("hello", application.get().getAvailableAnnotations().get(0).getName());
        assertEquals(MenuLayout.VERTICAL, application.get().getDefaultMenuLayout());

        final ClassType uiActor = application.get().getActor();
        assertEquals(1, uiActor.getAnnotations().size());
        assertEquals("hello", uiActor.getAnnotations().get(0).getName());
    }
    
}
