package org.nxckywhxte.bdo.nickname.generator.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.sql.SQLException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseConnectionFactory;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseInitializer;
import org.nxckywhxte.bdo.nickname.generator.domain.model.EntityType;
import org.nxckywhxte.bdo.nickname.generator.domain.model.FavoriteNickname;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationLanguage;

final class FavoriteRepositoryTest {

    @Test
    void saveFindAndDelete(@TempDir Path tempDir) throws SQLException {
        DatabaseConnectionFactory connectionFactory =
            new DatabaseConnectionFactory(tempDir.resolve("test.db"));

        DatabaseInitializer initializer = new DatabaseInitializer(connectionFactory);
        initializer.initialize();

        FavoriteRepository repository = new FavoriteRepository(connectionFactory);

        FavoriteNickname favorite = new FavoriteNickname(
            0,
            "MoonWolf",
            EntityType.CHARACTER,
            GenerationLanguage.EN,
            null,
            null,
            Instant.now().truncatedTo(ChronoUnit.SECONDS),
            null
        );

        repository.save(favorite);

        List<FavoriteNickname> favorites = repository.findAll();

        assertThat(favorites).hasSize(1);

        FavoriteNickname saved = favorites.getFirst();

        assertThat(saved.id()).isGreaterThan(0);
        assertThat(saved.name()).isEqualTo("MoonWolf");

        repository.deleteById(saved.id());

        assertThat(repository.findAll()).isEmpty();
    }
}
