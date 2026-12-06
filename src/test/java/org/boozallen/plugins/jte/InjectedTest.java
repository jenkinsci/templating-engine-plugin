/*
    Copyright 2018 Booz Allen Hamilton

    Licensed under the Apache License, Version 2.0 (the "License");
    you may not use this file except in compliance with the License.
    You may obtain a copy of the License at

        http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.
*/
package org.boozallen.plugins.jte;

import java.util.Map;
import junit.framework.Test;
import junit.framework.TestCase;
import org.jvnet.hudson.test.PluginAutomaticTestBuilder;

/** Retains the Jenkins checks previously injected by the legacy Gradle JPI plugin. */
public class InjectedTest extends TestCase {
    public static Test suite() throws Exception {
        var parameters = Map.of(
                "basedir", System.getProperty("basedir"),
                "artifactId", "templating-engine",
                "outputDirectory", System.getProperty("pluginOutputDirectory"),
                "requirePI", "true");
        return PluginAutomaticTestBuilder.build(parameters);
    }
}
