package com.avioconsulting.mule.linter.rule

import com.avioconsulting.mule.linter.TestApplication
import com.avioconsulting.mule.linter.model.MuleApplication
import com.avioconsulting.mule.linter.model.rule.Rule
import com.avioconsulting.mule.linter.model.rule.RuleViolation
import spock.lang.Specification

class FilePatternExistsRuleTest extends Specification {

    private final TestApplication testApp = new TestApplication()

    def setup() {
        testApp.initialize()
    }

    def cleanup() {
        testApp.remove()
    }

    def 'File pattern exists'() {
        given:
        Rule rule = new FilePatternExistsRule()
        rule.path = 'src/main/mule/v*/health.xml'
        new File(testApp.appDir, 'src/main/mule/v1').mkdirs()

        when:
        MuleApplication app = new MuleApplication(testApp.appDir)
        testApp.addFile('src/main/mule/v1/health.xml', '')
        List<RuleViolation> violations = rule.execute(app)

        then:
        violations.size() == 0
    }

    def 'File pattern does not exists'() {
        given:
        Rule rule = new FilePatternExistsRule()
        rule.path = 'src/main/mule/v*/health.xml'
        new File(testApp.appDir, 'src/main/mule/v2').mkdirs()

        when:
        MuleApplication app = new MuleApplication(testApp.appDir)
        testApp.addFile('src/main/mule/v2/status.xml', '')
        List<RuleViolation> violations = rule.execute(app)

        then:
        violations.size() == 1
        violations[0].lineNumber == 0
        violations[0].message == 'A src/main/mule/v*/health.xml file does not exist'
    }
}
