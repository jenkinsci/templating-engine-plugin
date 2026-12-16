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

import com.gargoylesoftware.htmlunit.MockWebConnection
import com.gargoylesoftware.htmlunit.WebClient
import com.gargoylesoftware.htmlunit.html.DomElement
import com.gargoylesoftware.htmlunit.html.HtmlElement
import com.gargoylesoftware.htmlunit.html.HtmlPage
import hudson.MarkupText
import spock.lang.Specification

class TemplateLoggerSpec extends Specification {

    static final String SCRIPT = '/org/boozallen/plugins/jte/util/TemplateLogger/Annotator/script.js'

    WebClient webClient

    def setup(){
        webClient = new WebClient()
        webClient.getOptions().setThrowExceptionOnScriptError(true)
    }

    def cleanup(){
        webClient?.close()
    }

    /**
     * renders a multi-line JTE block the way the console page does:
     * each line is wrapped by Annotator.annotate() and script.js
     * is loaded from the Annotator's resources
     */
    HtmlPage renderConsole(){
        String messageId = 'abcdefghij'
        List<String> lines = ['[JTE] first line', '[JTE] second line', '[JTE] third line']
        String console = lines.withIndex().collect{ line, i ->
            TemplateLogger.Annotator note = new TemplateLogger.Annotator(
                messageId: messageId,
                logType: LogLevel.INFO,
                firstLine: !i,
                multiLine: true
            )
            MarkupText text = new MarkupText("${line}\n")
            note.annotate(null, text, 0)
            return text.toString(true)
        }.join()
        String script = TemplateLogger.Annotator.getResource(SCRIPT).text
        String html = """<html><head>
<script>var Behaviour = { addLoadEvent: function(f){ window.addEventListener('load', f) } };</script>
<script>${script}</script>
</head><body><pre class='console-output'>Started\n${console}Finished: SUCCESS\n</pre></body></html>"""
        MockWebConnection connection = new MockWebConnection()
        connection.setDefaultResponse(html)
        webClient.setWebConnection(connection)
        HtmlPage page = webClient.getPage('http://localhost/job/test/1/console')
        webClient.waitForBackgroundJavaScript(1000)
        return page
    }

    def "console toggle is not bound with an inline event handler"(){
        when:
        HtmlPage page = renderConsole()
        List<DomElement> toggles = page.getByXPath("//span[contains(@class, 'jte-collapsible')]")

        then:
        toggles.size() == 1
        page.getByXPath('//*[@*[starts-with(name(), "on")]]').isEmpty()
    }

    def "initially hidden block starts collapsed and the toggle shows and hides it"(){
        given:
        HtmlPage page = renderConsole()
        HtmlElement toggle = page.getFirstByXPath("//span[contains(@class, 'jte-collapsible')]")
        List<HtmlElement> hiddenLines = page.getByXPath("//span[@jte-id='abcdefghij' and @first-line='false']")

        expect: 'the block starts collapsed'
        hiddenLines.size() == 2
        toggle.getTextContent() == '(show)'
        hiddenLines.every{ line -> !line.isDisplayed() }

        when: 'the toggle is clicked'
        toggle.click()

        then: 'the block expands'
        toggle.getTextContent() == '(hide)'
        hiddenLines.every{ line -> line.isDisplayed() }

        when: 'the toggle is clicked again'
        toggle.click()

        then: 'the block collapses'
        toggle.getTextContent() == '(show)'
        hiddenLines.every{ line -> !line.isDisplayed() }
    }

}
