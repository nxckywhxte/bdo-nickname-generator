package org.nxckywhxte.bdo.nickname.generator.domain.model;

import java.util.List;

public record ValidationResult(
    boolean valid,
    List<ValidationIssue> issues
) {

    public ValidationResult {
        issues = List.copyOf(issues);
    }

    public static ValidationResult ok() {
        return new ValidationResult(true, List.of());
    }

    public static ValidationResult fail(List<ValidationIssue> issues) {
        return new ValidationResult(false, issues);
    }

    public static ValidationResult fail(ValidationIssue issue) {
        return new ValidationResult(false, List.of(issue));
    }
}
