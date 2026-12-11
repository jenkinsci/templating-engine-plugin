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
package org.boozallen.plugins.jte.util

import java.lang.annotation.ElementType
import java.lang.annotation.Retention
import java.lang.annotation.RetentionPolicy
import java.lang.annotation.Target

/**
 * Marks an Object-typed field as safe for Jenkins to load from XML.
 *
 * Jenkins 2.572 and newer refuse to deserialize Object-typed fields unless they carry an
 * annotation with this simple name. Jenkins matches the simple name only, so the plugin can
 * declare its own copy until the core annotation is available in its minimum Jenkins version.
 *
 * @see <a href="https://www.jenkins.io/doc/developer/persistence/xstream-object-fields/">XStream and Object-typed Fields</a>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@interface XstreamSafeObjectField {}
