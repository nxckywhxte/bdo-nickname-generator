package org.nxckywhxte.bdo.nickname.generator.ui;

import java.awt.*;
import java.io.Serial;
import java.util.Objects;
import javax.swing.*;
import org.nxckywhxte.bdo.nickname.generator.ui.viewmodel.GenerationViewModel;

public final class MainFrame extends JFrame {

  @Serial
  private static final long serialVersionUID = 1L;

  @SuppressWarnings("unused")
  private final transient GenerationViewModel generationViewModel;

  public MainFrame(GenerationViewModel generationViewModel) {
    this.generationViewModel = Objects.requireNonNull(generationViewModel, "generationViewModel cannot be null");

    initializeFrame();
    initializeComponents();

    generationViewModel.loadClasses();
  }

  private void initializeFrame() {
    setTitle("BDO Nickname Generator");
    setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    setMinimumSize(new Dimension(800, 600));
    setLocationRelativeTo(null);
  }

  private void initializeComponents() {
    JPanel contentPanel = new JPanel(new BorderLayout());

    JLabel placeholderLabel = new JLabel("BDO Nickname Generator", SwingConstants.CENTER);
    contentPanel.add(placeholderLabel, BorderLayout.CENTER);

    setContentPane(contentPanel);
  }
}
