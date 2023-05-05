package hu.blackbelt.judo.tatami.client.workflow;

/*-
 * #%L
 * Judo :: Tatami :: Client :: Workflow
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

import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

import java.io.File;
import java.io.InputStream;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Builder(builderMethodName = "defaultClientWorkflowSetupParameters")
@Getter
@Setter
public class DefaultClientWorkflowSetupParameters {

    /**
     * When esmModel is defined esmModelSourceURI is ignored.
     */
    private EsmModel esmModel;

    private URI esmModelSourceURI;

    @NonNull
    private String modelName;

    @Builder.Default
    private Boolean runInParallel = true;

    @Builder.Default
    private Boolean useCache = false;

    @Builder.Default
    private Boolean enableMetrics = true;

    @Builder.Default
    private Boolean ignoreEsm2Ui = false;

    @Builder.Default
    private Boolean ignoreUi2FlutterClient = false;

    @Builder.Default
    private Boolean validateModels = false;

}
