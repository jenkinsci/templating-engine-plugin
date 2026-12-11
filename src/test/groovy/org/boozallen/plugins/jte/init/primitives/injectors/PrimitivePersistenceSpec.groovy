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
package org.boozallen.plugins.jte.init.primitives.injectors

import hudson.util.XStream2
import spock.lang.Issue
import spock.lang.Specification
import spock.lang.Unroll

import java.lang.reflect.Field

/**
 * Application environments and keywords are saved in each run's build.xml through the
 * TemplatePrimitiveCollector action. Since Jenkins 2.572 (and 2.580.1 LTS), XStream refuses
 * to load a value into a field typed as Object unless the field is annotated with an
 * annotation named XstreamSafeObjectField. When that happens the whole run fails to load,
 * so the job's build history disappears.
 *
 * See https://www.jenkins.io/doc/developer/persistence/xstream-object-fields/
 */
@Issue("https://github.com/jenkinsci/templating-engine-plugin/issues/350")
class PrimitivePersistenceSpec extends Specification {

    @Unroll
    def "#type.simpleName field #fieldName can be loaded by Jenkins 2.572 and newer"() {
        given:
        Field field = type.getDeclaredField(fieldName)

        expect:
        field.type != Object || field.annotations*.annotationType()*.simpleName.contains("XstreamSafeObjectField")

        where:
        type                   | fieldName
        ApplicationEnvironment | "config"
        Keyword                | "value"
    }

    def "application environment saved by JTE 2.5.5 still loads"() {
        given:
        String xml = '''\
            <org.boozallen.plugins.jte.init.primitives.injectors.ApplicationEnvironment>
              <name>dev</name>
              <short__name>dev</short__name>
              <long__name>Development</long__name>
              <config class="java.util.Collections$UnmodifiableMap">
                <m class="linked-hash-map">
                  <entry>
                    <string>ip_address</string>
                    <string>1.2.3.4</string>
                  </entry>
                </m>
              </config>
            </org.boozallen.plugins.jte.init.primitives.injectors.ApplicationEnvironment>'''.stripIndent()

        when:
        ApplicationEnvironment env = new XStream2().fromXML(xml) as ApplicationEnvironment

        then:
        env.name == "dev"
        env.long_name == "Development"
        env.ip_address == "1.2.3.4"
    }

    def "application environment survives an XStream round trip"() {
        given:
        ApplicationEnvironment env = new ApplicationEnvironment("dev", [long_name: "Development", ip_address: "1.2.3.4"])
        XStream2 xstream = new XStream2()

        when:
        ApplicationEnvironment loaded = xstream.fromXML(xstream.toXML(env)) as ApplicationEnvironment

        then:
        loaded.long_name == "Development"
        loaded.ip_address == "1.2.3.4"
    }

    def "keyword saved by JTE 2.5.5 still loads"() {
        given:
        String xml = '''\
            <org.boozallen.plugins.jte.init.primitives.injectors.Keyword>
              <name>deployBranch</name>
              <value class="string">main</value>
            </org.boozallen.plugins.jte.init.primitives.injectors.Keyword>'''.stripIndent()

        when:
        Keyword keyword = new XStream2().fromXML(xml) as Keyword

        then:
        keyword.name == "deployBranch"
        keyword.value == "main"
    }

}
