package org.nxckywhxte.bdo.nickname.generator.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseConnectionFactory;
import org.nxckywhxte.bdo.nickname.generator.data.DatabaseInitializer;
import org.nxckywhxte.bdo.nickname.generator.domain.model.Setting;

final class SettingsRepositoryTest {

    @Test
    void saveAndFindByKey(@TempDir Path tempDir) throws SQLException {
        DatabaseConnectionFactory connectionFactory =
            new DatabaseConnectionFactory(tempDir.resolve("test.db"));

        DatabaseInitializer initializer = new DatabaseInitializer(connectionFactory);
        initializer.initialize();

        SettingsRepository repository = new SettingsRepository(connectionFactory);

        repository.save(new Setting("ui.language", "ru"));

        Optional<Setting> setting = repository.findByKey("ui.language");

        assertThat(setting).isPresent();
        assertThat(setting.get().value()).isEqualTo("ru");
    }

    @Test
    void saveUpdatesExistingValue(@TempDir Path tempDir) throws SQLException {
        DatabaseConnectionFactory connectionFactory =
            new DatabaseConnectionFactory(tempDir.resolve("test.db"));

        DatabaseInitializer initializer = new DatabaseInitializer(connectionFactory);
        initializer.initialize();

        SettingsRepository repository = new SettingsRepository(connectionFactory);

        repository.save(new Setting("ui.theme", "dark"));
        repository.save(new Setting("ui.theme", "light"));

        Optional<Setting> setting = repository.findByKey("ui.theme");

        assertThat(setting).isPresent();
        assertThat(setting.get().value()).isEqualTo("light");
    }
}
