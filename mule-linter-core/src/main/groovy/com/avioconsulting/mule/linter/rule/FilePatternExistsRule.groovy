package com.avioconsulting.mule.linter.rule

import com.avioconsulting.mule.linter.model.Application
import com.avioconsulting.mule.linter.model.rule.RuleViolation

import java.nio.file.FileSystems
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.PathMatcher
import java.util.stream.Stream

class FilePatternExistsRule extends FileExistsRule {
    static final String RULE_ID = 'FILE_PATTERN_EXISTS'
    static final String RULE_NAME = 'A file matching the configured pattern exists. '

    FilePatternExistsRule() {
        super(RULE_ID, RULE_NAME, null)
    }

    @Override
    List<RuleViolation> execute(Application app) {
        List<RuleViolation> violations = []

        if (!path) {
            violations.add(new RuleViolation(this, path, 0,
                    String.format(RULE_VIOLATION_MESSAGE, path)))
            return violations
        }

        String normalizedPattern = path?.replace('\\', '/')
        PathMatcher matcher = FileSystems.default.getPathMatcher("glob:${normalizedPattern}")
        boolean exists
        Stream<Path> paths = Files.walk(app.applicationPath.toPath())
        try {
            exists = paths
                    .filter { Files.isRegularFile(it) }
                    .map { app.applicationPath.toPath().relativize(it) }
                    .anyMatch { Path candidate -> matcher.matches(candidate) }
        } finally {
            paths.close()
        }

        if (!exists) {
            violations.add(new RuleViolation(this, path, 0,
                    String.format(RULE_VIOLATION_MESSAGE, path)))
        }

        return violations
    }
}
