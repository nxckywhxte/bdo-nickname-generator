package org.nxckywhxte.bdo.nickname.generator.service.generation;

import java.sql.SQLException;

import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationRequest;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationResult;
import org.nxckywhxte.bdo.nickname.generator.domain.model.ValidationResult;
import org.nxckywhxte.bdo.nickname.generator.service.validation.NameValidationService;

public final class NameGenerationService {

    private static final int MAX_ATTEMPTS = 100;

    private final NicknameGenerationStrategy strategy;
    private final NameValidationService validationService;

    public NameGenerationService(
        NicknameGenerationStrategy strategy,
        NameValidationService validationService
    ) {
        this.strategy = strategy;
        this.validationService = validationService;
    }

    public GenerationResult generate(GenerationRequest request) throws SQLException {
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            String candidate = strategy.generateCandidate(request);

            if (candidate == null || candidate.isEmpty()) {
                continue;
            }

            ValidationResult validation = validationService.validate(candidate, request.language());

            if (validation.valid()) {
                return GenerationResult.success(candidate);
            }
        }

        return GenerationResult.failure(
            "Failed to generate a valid nickname after " + MAX_ATTEMPTS + " attempts"
        );
    }
}
