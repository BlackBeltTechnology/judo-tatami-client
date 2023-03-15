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
import com.github.jknack.handlebars.Template;
import java.util.Arrays;
import java.util.List;
import lombok.Data;
import org.junit.jupiter.api.Test;

@Data
class TreeNode {

    final String item;
    final List<TreeNode> nodeList;
}

public class RecursiveTemplateTest {

    @Test
    public void treeTemplateTest() throws Exception {
        Handlebars handlebars = new Handlebars();
        handlebars.setInfiniteLoops(true);
        handlebars.prettyPrint(true);

        Template template = handlebars.compile("parent");

        TreeNode tree = new TreeNode("root",
            Arrays.asList(new TreeNode("sub child",
                Arrays.asList(new TreeNode("sub sub child 1",
                    Arrays.asList(new TreeNode("sub sub sub child 1", null))),
                    new TreeNode("sub sub child 2",
                        Arrays.asList(new TreeNode("sub sub sub child 2", null)))))));

        String result = template.apply(tree);

        System.out.println(result);

    }
}
