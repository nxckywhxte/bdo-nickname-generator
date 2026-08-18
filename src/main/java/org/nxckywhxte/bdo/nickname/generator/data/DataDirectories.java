package org.nxckywhxte.bdo.nickname.generator.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class DataDirectories {
  private final Path baseDir;

  public DataDirectories(Path baseDir) {
    this.baseDir = baseDir;
  }

  public Path databaseFile() {
    return baseDir.resolve("bdo-nickname-generator.db");
  }

  public void ensureCreated() throws IOException {
    Files.createDirectories(baseDir);
  }
}
