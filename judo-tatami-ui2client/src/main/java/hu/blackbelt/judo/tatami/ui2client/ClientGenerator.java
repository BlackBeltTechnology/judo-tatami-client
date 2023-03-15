package hu.blackbelt.judo.tatami.ui2client;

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
import com.github.jknack.handlebars.Helper;
import com.github.jknack.handlebars.Options;
import com.github.jknack.handlebars.cache.HighConcurrencyTemplateCache;
import com.github.jknack.handlebars.cache.TemplateCache;
import com.github.jknack.handlebars.helper.ConditionalHelpers;
import com.google.common.base.Charsets;
import hu.blackbelt.judo.meta.ui.runtime.UiModel;
import hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport;
import hu.blackbelt.judo.tatami.ui2client.flutter.FlutterHelper;
import lombok.Getter;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.io.IOException;
import java.net.URI;
import java.util.Collection;
import java.util.List;

import static hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport.LoadArguments.uiLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.ui.support.UiModelResourceSupport.loadUi;

public class ClientGenerator {
    @Getter
    private final ClientGeneratorTemplateLoader scriptDirectoryTemplateLoader;

    @Getter
    private final UiModelResourceSupport modelResourceSupport;

    @Getter
    private final Collection<GeneratorTemplate> generatorTemplates;

    TemplateCache templateCache = new HighConcurrencyTemplateCache();

    public ClientGenerator(UiModel uiModel, List<URI> scriptUris, Collection<GeneratorTemplate> generatorTemplates) throws IOException, UiModelResourceSupport.UiValidationException {

        // Chain template loaders
        ClientGeneratorTemplateLoader clientGeneratorTemplateLoader = null;
        for (URI uri: scriptUris) {
            clientGeneratorTemplateLoader = new ClientGeneratorTemplateLoader(clientGeneratorTemplateLoader, uri);
            clientGeneratorTemplateLoader.setSuffix("");
        }

        /*
        List<TemplateLoader> templateLoaders = scriptUris.stream().map(u -> new ClientGeneratorTemplateLoader(null, u)).collect(Collectors.toList());
        templateLoaders.forEach(t -> t.setSuffix(""));

        if (templateLoaders.size() > 1) {
            scriptDirectoryTemplateLoader = new CompositeTemplateLoader(templateLoaders
                    .toArray(new TemplateLoader[templateLoaders.size()]));
        } else {
            scriptDirectoryTemplateLoader = templateLoaders.get(0);
        }

         */

        scriptDirectoryTemplateLoader = clientGeneratorTemplateLoader;
//        scriptDirectoryTemplateLoader.setSuffix(".hbs");
//        scriptDirectoryTemplateLoader.setSuffix("");

        modelResourceSupport = loadUi(uiLoadArgumentsBuilder()
                .uri(org.eclipse.emf.common.util.URI.createURI("ui:" + uiModel.getName()))
                .resourceSet(uiModel.getResourceSet()).build());

        this.generatorTemplates = generatorTemplates;

//        spelEvaulationContext = new StandardEvaluationContext();
    }

    public Handlebars createHandlebars() {
        Handlebars handlebars = new Handlebars();
        handlebars.with(scriptDirectoryTemplateLoader).with(templateCache);
        handlebars.setStringParams(true);
        handlebars.setCharset(Charsets.UTF_8);
        handlebars.registerHelpers(ConditionalHelpers.class);
        handlebars.prettyPrint(true);
        handlebars.setInfiniteLoops(true);
        handlebars.registerHelpers(FlutterHelper.class);
        handlebars.registerHelper("times", (Helper<Integer>) (n, options) -> {
            String accum = "";
            for(Integer i = 0; i < n; ++i) {
                accum += options.fn(i);
            }
            return accum;
        });
        return handlebars;
    }

    public StandardEvaluationContext createSpringEvaulationContext() {
        StandardEvaluationContext spelContext = new StandardEvaluationContext();
        FlutterHelper.registerSpEL(spelContext);
        return spelContext;
    }
}
