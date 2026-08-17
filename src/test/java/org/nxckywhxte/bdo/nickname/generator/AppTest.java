package org.nxckywhxte.bdo.nickname.generator;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

final class AppTest {

  @Test
  void applicationPackageIsExpected() {
    assertThat(App.class.getPackageName()).isEqualTo("org.nxckywhxte.bdo.nickname.generator");
  }
}
