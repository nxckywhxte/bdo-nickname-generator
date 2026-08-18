package org.nxckywhxte.bdo.nickname.generator.ui.util;

import javax.swing.*;

public final class SwingUtils {
  private SwingUtils() {}

  public static void runOnEdt(Runnable task) {
    if (SwingUtilities.isEventDispatchThread()) {
      task.run();
    } else {
      SwingUtilities.invokeLater(task);
    }
  }
}
