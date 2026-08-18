package org.nxckywhxte.bdo.nickname.generator.service.generation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.nxckywhxte.bdo.nickname.generator.domain.model.EntityType;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationLanguage;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationRequest;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationResult;
import org.nxckywhxte.bdo.nickname.generator.service.validation.BlacklistService;
import org.nxckywhxte.bdo.nickname.generator.service.validation.NameValidationService;

final class NameGenerationServiceTest {

  private NameGenerationService service;
  private NicknameGenerationStrategy strategy;
  private NameValidationService validationService;

  @BeforeEach
  void setUp() throws SQLException {
    strategy = mock(NicknameGenerationStrategy.class);

    BlacklistService blacklistService = mock(BlacklistService.class);
    when(blacklistService.containsBlacklistedWord(
            org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.any()))
        .thenReturn(false);

    validationService = new NameValidationService(blacklistService);

    service = new NameGenerationService(strategy, validationService);
  }

  @Test
  void returnsSuccessWhenCandidateIsValid() throws SQLException {
    when(strategy.generateCandidate(org.mockito.ArgumentMatchers.any())).thenReturn("MoonWolf");

    GenerationRequest request =
        new GenerationRequest(EntityType.CHARACTER, GenerationLanguage.EN, 8, 1L, null);

    GenerationResult result = service.generate(request);

    assertThat(result.success()).isTrue();
    assertThat(result.nickname()).isPresent();
    assertThat(result.nickname().get()).isEqualTo("MoonWolf");
  }

  @Test
  void retriesWhenCandidateIsInvalid() throws SQLException {
    when(strategy.generateCandidate(org.mockito.ArgumentMatchers.any()))
        .thenReturn("bad")
        .thenReturn("MoonWolf");

    GenerationRequest request =
        new GenerationRequest(EntityType.CHARACTER, GenerationLanguage.EN, 8, 1L, null);

    GenerationResult result = service.generate(request);

    assertThat(result.success()).isTrue();
    assertThat(result.nickname().get()).isEqualTo("MoonWolf");
  }

  @Test
  void returnsFailureWhenAllAttemptsExhausted() throws SQLException {
    when(strategy.generateCandidate(org.mockito.ArgumentMatchers.any())).thenReturn("x");

    GenerationRequest request =
        new GenerationRequest(EntityType.CHARACTER, GenerationLanguage.EN, 8, 1L, null);

    GenerationResult result = service.generate(request);

    assertThat(result.success()).isFalse();
    assertThat(result.nickname()).isEmpty();
    assertThat(result.reason()).contains("Failed to generate");
  }

  @Test
  void skipsEmptyCandidates() throws SQLException {
    when(strategy.generateCandidate(org.mockito.ArgumentMatchers.any()))
        .thenReturn("")
        .thenReturn("MoonWolf");

    GenerationRequest request =
        new GenerationRequest(EntityType.CHARACTER, GenerationLanguage.EN, 8, 1L, null);

    GenerationResult result = service.generate(request);

    assertThat(result.success()).isTrue();
    assertThat(result.nickname().get()).isEqualTo("MoonWolf");
  }
}
