package org.nxckywhxte.bdo.nickname.generator.domain.model;

import java.util.Optional;

public record GenerationResult(boolean success, Optional<String> nickname, String reason) {
  public static GenerationResult success(String nickname) {
    return new GenerationResult(true, Optional.of(nickname), "");
  }

  public static GenerationResult failure(String reason) {
    return new GenerationResult(false, Optional.empty(), reason);
  }
}
