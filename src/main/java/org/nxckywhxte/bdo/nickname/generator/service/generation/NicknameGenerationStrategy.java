package org.nxckywhxte.bdo.nickname.generator.service.generation;

import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationRequest;

public interface NicknameGenerationStrategy {
  String generateCandidate(GenerationRequest request);

  String getName();
}
