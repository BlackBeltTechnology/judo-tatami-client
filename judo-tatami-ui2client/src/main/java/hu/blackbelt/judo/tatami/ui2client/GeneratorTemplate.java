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

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.github.jknack.handlebars.Context;
import com.github.jknack.handlebars.Template;
import com.github.jknack.handlebars.internal.lang3.builder.ToStringStyle;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.*;

@Slf4j
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder(builderMethodName = "generatorTemplateBuilder")
public class GeneratorTemplate {

    private String factoryExpression;
    private String pathExpression;

    private String overwriteExpression = "true";

    private String template;
    private String templateName;

    @Builder.Default
    private Collection<Expression> templateContext = new HashSet();

    @Builder.Default
    @Getter
    private ExpressionParser parser = new SpelExpressionParser();

    @Builder.Default
    private boolean copy = false;

    public Map<String, org.springframework.expression.Expression> parseExpressions() {
        Map<String, org.springframework.expression.Expression> templateExpressions = new HashMap<>();
        templateContext.stream().forEach(ctx -> {
            final org.springframework.expression.Expression contextTemplate = parser.parseExpression(ctx.getExpression());
            templateExpressions.put(ctx.getName(), contextTemplate);
        });
        return templateExpressions;
    }


    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    @Setter
    public static class Expression {
        private String name;
        private String expression;
    }

    public static Collection<GeneratorTemplate> loadJsonString(String yaml) throws IOException {
        ObjectMapper mapper = new ObjectMapper(new JsonFactory());
        List<GeneratorTemplate> templates = mapper.readValue(yaml, new TypeReference<List<GeneratorTemplate>>(){});
        // log.debug(ReflectionToStringBuilder.toString(templates, ToStringStyle.MULTI_LINE_STYLE));
        return templates;
    }

    public static Collection<GeneratorTemplate> loadJsonURL(URL yaml) throws IOException {
        ObjectMapper mapper = new ObjectMapper(new JsonFactory());
        List<GeneratorTemplate> templates = mapper.readValue(yaml, new TypeReference<List<GeneratorTemplate>>(){});
        // log.debug(ReflectionToStringBuilder.toString(templates, ToStringStyle.MULTI_LINE_STYLE));
        return templates;
    }

    public static Collection<GeneratorTemplate> loadYamlString(String yaml) throws IOException {
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        List<GeneratorTemplate> templates = mapper.readValue(yaml, new TypeReference<List<GeneratorTemplate>>(){});
        // log.debug(ReflectionToStringBuilder.toString(templates, ToStringStyle.MULTI_LINE_STYLE));
        return templates;
    }

    public static Collection<GeneratorTemplate> loadYamlURL(URL yaml) throws IOException {
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        List<GeneratorTemplate> templates = new ArrayList<>();
        try {
            InputStream is = yaml.openStream();
            templates = mapper.readValue(is, new TypeReference<List<GeneratorTemplate>>(){});
        } catch (IOException e) {
            log.warn("Yaml file not defined: " + yaml.toString());
        }

        // log.debug(ReflectionToStringBuilder.toString(templates, ToStringStyle.MULTI_LINE_STYLE));
        return templates;
    }

    public TemplateEvaulator getTemplateEvalulator(ClientGenerator clientGenerator, StandardEvaluationContext standardEvaluationContext) throws IOException {
        return new TemplateEvaulator(clientGenerator, this, standardEvaluationContext);
    }

    public void evalToContextBuilder(TemplateEvaulator templateEvaulator, Context.Builder contextBuilder, StandardEvaluationContext templateExpressionContext) {
        templateContext.stream().forEach(ctx -> {

            Class type = templateEvaulator.getTemplateExpressions().get(ctx.getName()).getValueType(templateExpressionContext);
            contextBuilder.combine(ctx.getName(),
                    templateEvaulator.getTemplateExpressions().get(ctx.getName()).getValue(templateExpressionContext,
                            templateEvaulator.getTemplateExpressions().get(ctx.getName()).getValue(templateExpressionContext, type)));
        });
    }

    @Getter
    public static class TemplateEvaulator {
        final org.springframework.expression.Expression factoryExpression;
        final org.springframework.expression.Expression pathExpression;
        final org.springframework.expression.Expression overWriteExpression;
        final Template template;
        final Map<String, org.springframework.expression.Expression> templateExpressions;
        final ClientGenerator clientGenerator;
        final StandardEvaluationContext standardEvaluationContext;

        public TemplateEvaulator(ClientGenerator clientGenerator, GeneratorTemplate generatorTemplate, StandardEvaluationContext standardEvaluationContext) throws IOException {
            this.clientGenerator = clientGenerator;
            this.standardEvaluationContext = standardEvaluationContext;
            ExpressionParser parser = generatorTemplate.getParser();
            templateExpressions = generatorTemplate.parseExpressions();
            factoryExpression = parser.parseExpression(generatorTemplate.getFactoryExpression());
            pathExpression = parser.parseExpression(generatorTemplate.getPathExpression());
            overWriteExpression = parser.parseExpression(generatorTemplate.getOverwriteExpression());

            if (generatorTemplate.isCopy()) {
                template = null;
            } else if (generatorTemplate.getTemplate() != null && !"".equals(generatorTemplate.getTemplate().trim())) {
                template = clientGenerator.createHandlebars().compileInline(generatorTemplate.getTemplate());
            } else if (generatorTemplate.getTemplateName() != null && !"".equals(generatorTemplate.getTemplateName().trim())) {
                template = clientGenerator.createHandlebars().compile(generatorTemplate.getTemplateName());
            } else {
                template = null;
            }
        }

        public <C> C getFactoryExpressionResult(Object value, Class<C> type) {
            return getFactoryExpression().getValue(standardEvaluationContext, value, type);
        }

    }
}

