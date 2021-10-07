package hu.blackbelt.judo.tatami.ui2client;

import static hu.blackbelt.judo.meta.ui.util.builder.UiBuilders.*;
import static hu.blackbelt.judo.tatami.esm2ui.Esm2Ui.executeEsm2UiTransformation;
import static hu.blackbelt.judo.tatami.ui2client.Ui2Client.getGeneratedFilesAsZip;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import hu.blackbelt.judo.meta.ui.*;
import hu.blackbelt.judo.tatami.esm2ui.Esm2Ui;
import org.eclipse.emf.common.util.ECollections;
import org.eclipse.emf.common.util.EList;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.google.common.io.ByteStreams;

import hu.blackbelt.epsilon.runtime.execution.api.Log;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Ui2ClientTest {

    private final String TARGET_TEST_CLASSES = "target/test-classes";
    private String testName = "test";
    UiModel uiModel;
    EsmModel esmModel;

    @BeforeEach
    public void setUp() throws Exception {
        esmModel = EsmModel.buildEsmModel().name(testName).build();
        esmModel.addContent(SimpleOrderModel.createSimpleOrderModel());
        uiModel = UiModel.buildUiModel().name(testName).build();
        executeEsm2UiTransformation(Esm2Ui.Esm2UiParameter.esm2UiParameter()
                .esmModel(esmModel)
                .uiModel(uiModel)
                .applicationType("desktop")
                .allRowActions(true)
                .applicationColumns(12)
                .build());
    }

    public void generateClient() throws Exception {
        uiModel.saveUiModel(UiModel.SaveArguments.uiSaveArgumentsBuilder().file(new File(TARGET_TEST_CLASSES, testName + "-ui.model")).build());
        Map<Application, Collection<GeneratedFile>> generatedFiles =
                Ui2Client.executeUi2ClientGenerationByApplication(Ui2Client.Ui2ClientParameter.ui2ClientParameter()
                        .clientGenerator(Ui2FlutterClient.getFlutterClientGenerator(uiModel)));
        for (Application app : generatedFiles.keySet()) {
            try (OutputStream zipOutputStream =
                         new FileOutputStream(new File(TARGET_TEST_CLASSES, testName + "-" +
                                 app.getName().replaceAll("[^\\.A-Za-z0-9_]", "_") +
                                 "-flutter.zip"))) {
                ByteStreams.copy(getGeneratedFilesAsZip(generatedFiles.get(app)), zipOutputStream);
            }
        }
    }

    @Test()
    public void testExecuteUi2FlutterGeneration() throws Exception {
        testName = "testExecuteUi2FlutterGeneration";
        generateClient();
    }

    //TODO create proper test in esm model, when esm ui has the source visual element for the pop up button
    @Test
    public void testExecuteUi2FlutterGenerationActionGroup() throws Exception {
        testName = "testExecuteUi2FlutterGenerationActionGroup";

        allUi(PageDefinition.class).filter(p -> p.getIsPageTypeView()).flatMap(p -> p.getContainers().stream()).map(c -> (PageContainer) c)
                .forEach(c -> {
                            EList<CallOperationAction> actions = ECollections.newBasicEList(c.getChildren().stream()
                                    .flatMap(ch -> StreamSupport.stream(Spliterators.spliteratorUnknownSize(ch.eAllContents(), Spliterator.ORDERED), false)
                                            .filter(o -> CallOperationAction.class.equals(o.eClass().getInstanceClass()) && o.eContainer() instanceof Button))
                                    .map(o -> (CallOperationAction) o)
                                    .collect(Collectors.toList())
                            );

                            if (!actions.isEmpty()) {
                                List<Button> buttons = actions.stream().map(a -> (Button) a.eContainer()).skip(1).collect(Collectors.toList());

                                Button button = (Button) actions.get(0).eContainer();
                                PopupAction popupAction = newPopupActionBuilder().withLabel(button.getLabel())
                                        .withIcon(button.getIcon()).build();
                                usePopupAction(popupAction).withItems(actions).build();
                                useButton(button).withAction(popupAction).build();

                                buttons.stream().forEach(b -> {
                                            Spacer spacer = newSpacerBuilder().withName(b.getName() + "Spacer").withRow(b.getRow()).withCol(b.getCol()).build();
                                            Container container = (Container) b.eContainer();
                                            useContainer(container).withChildren(spacer).build();
                                            EcoreUtil.delete(b);
                                        }
                                );
                            }
                        }
                );

        generateClient();
    }

    static <T> Stream<T> asStream(Iterator<T> sourceIterator, boolean parallel) {
        Iterable<T> iterable = () -> sourceIterator;
        return StreamSupport.stream(iterable.spliterator(), parallel);
    }

    <T> Stream<T> allUi() {
        return asStream((Iterator<T>) uiModel.getResourceSet().getAllContents(), false);
    }

    private <T> Stream<T> allUi(final Class<T> clazz) {
        return allUi().filter(e -> clazz.isAssignableFrom(e.getClass())).map(e -> (T) e);
    }
}
