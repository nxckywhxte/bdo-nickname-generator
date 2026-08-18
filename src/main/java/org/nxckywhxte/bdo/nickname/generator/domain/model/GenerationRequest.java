package org.nxckywhxte.bdo.nickname.generator.domain.model;

public record GenerationRequest(
    EntityType entityType,
    GenerationLanguage language,
    int targetLength,
    Long classId,
    Gender gender) {
    public GenerationRequest {
        if (targetLength < 2 || targetLength >  16) {
            throw new IllegalArgumentException("targetLength must be between 2 and 16");
        }
        if (entityType == EntityType.CHARACTER && classId == null) {
            throw new IllegalArgumentException("classId is required fo CHARACTER");
        }
        if (entityType != EntityType.CHARACTER && (classId != null || gender != null)) {
            throw new IllegalArgumentException("classId and gender are not applicable for HORSE and PET");
        }
    }
}
