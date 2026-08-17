package org.nxckywhxte.bdo.nickname.generator.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseConnectionFactory;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseInitializer;
import org.nxckywhxte.bdo.nickname.generator.domain.model.BlacklistCategory;
import org.nxckywhxte.bdo.nickname.generator.domain.model.BlacklistedWord;

final class BlacklistRepositoryTest {

  @Test
  void saveAndFindAllActive(@TempDir Path tempDir) throws SQLException {
    DatabaseConnectionFactory connectionFactory =
        new DatabaseConnectionFactory(tempDir.resolve("test.db"));

    DatabaseInitializer initializer = new DatabaseInitializer(connectionFactory);
    initializer.initialize();

    BlacklistRepository repository = new BlacklistRepository(connectionFactory);

    repository.save(new BlacklistedWord(0, "badword", BlacklistCategory.PROFANITY, null, true));

    List<BlacklistedWord> words = repository.findAllActive();

    assertThat(words).hasSize(1);
    assertThat(words.getFirst().word()).isEqualTo("badword");
    assertThat(words.getFirst().category()).isEqualTo(BlacklistCategory.PROFANITY);
  }
}
