package hu.blackbelt.judo.tatami.esm2ui.trace;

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
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.xmi.XMLResource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Captures null returns from equivalent() / equivalentDiscriminated() calls
 * during Zeta transformation for diagnostic purposes.
 *
 * <p>Usage: Enable via system property {@code zeta.trace.nullReturns=true},
 * then analyze the trace entries after transformation completes.
 *
 * <p>Note: The current implementation provides a trace entry container.
 * Since we cannot hook into TransformationContext without framework changes,
 * null-return detection is done by comparing ETL and Zeta trace outputs
 * post-transformation using {@code DualTraceComparator}.
 */
public class NullReturnTracer {

    public static final String PROP_NULL_RETURN_TRACING = "zeta.trace.nullReturns";

    private final List<NullReturnEntry> entries = new ArrayList<>();

    /**
     * A trace entry for a null-returning equivalent() call.
     */
    public record NullReturnEntry(
            String sourceXmiId,
            String sourceType,
            String ruleName,
            String discriminator,
            String callingRule
    ) {
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("NullReturn{source=").append(sourceXmiId);
            sb.append(", type=").append(sourceType);
            sb.append(", rule=").append(ruleName);
            if (discriminator != null) {
                sb.append(", disc=").append(discriminator);
            }
            if (callingRule != null) {
                sb.append(", caller=").append(callingRule);
            }
            sb.append("}");
            return sb.toString();
        }
    }

    /**
     * Check if null-return tracing is enabled via system property.
     */
    public static boolean isEnabled() {
        return Boolean.getBoolean(PROP_NULL_RETURN_TRACING);
    }

    /**
     * Record a null return from equivalent().
     */
    public void recordNullEquivalent(EObject source, String ruleName, String callingRule) {
        entries.add(new NullReturnEntry(
                getXmiId(source),
                source.eClass().getName(),
                ruleName,
                null,
                callingRule
        ));
    }

    /**
     * Record a null return from equivalentDiscriminated().
     */
    public void recordNullEquivalentDiscriminated(EObject source, String ruleName,
                                                   String discriminator, String callingRule) {
        entries.add(new NullReturnEntry(
                getXmiId(source),
                source.eClass().getName(),
                ruleName,
                discriminator,
                callingRule
        ));
    }

    /**
     * Get all recorded null-return entries.
     */
    public List<NullReturnEntry> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    /**
     * Clear all recorded entries.
     */
    public void clear() {
        entries.clear();
    }

    /**
     * Get the number of recorded entries.
     */
    public int size() {
        return entries.size();
    }

    private static String getXmiId(EObject eObject) {
        if (eObject == null || eObject.eResource() == null) {
            return "<no-resource>";
        }
        if (eObject.eResource() instanceof XMLResource xmlResource) {
            String id = xmlResource.getID(eObject);
            if (id != null) {
                return id;
            }
        }
        return eObject.eResource().getURIFragment(eObject);
    }
}
