package org.nxckywhxte.bdo.nickname.generator.ui.viewmodel;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import org.nxckywhxte.bdo.nickname.generator.domain.model.CharacterClass;
import org.nxckywhxte.bdo.nickname.generator.domain.model.EntityType;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationLanguage;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationRequest;
import org.nxckywhxte.bdo.nickname.generator.domain.model.GenerationResult;
import org.nxckywhxte.bdo.nickname.generator.repository.ClassRepository;
import org.nxckywhxte.bdo.nickname.generator.service.generation.NameGenerationService;

public final class GenerationViewModel {

  public static final String PROPERTY_CLASSES = "classes";
  public static final String PROPERTY_RESULTS = "results";
  public static final String PROPERTY_IS_GENERATING = "isGenerating";
  public static final String PROPERTY_ERROR = "error";
  private final ClassRepository classRepository;
  private final NameGenerationService generationService;
  private PropertyChangeSupport propertyChangeSupport;
  private List<CharacterClass> classes;
  private List<String> results;
  private boolean isGenerating;
  private String error;

  private EntityType selectedEntityType;
  private CharacterClass selectedClass;
  private GenerationLanguage selectedLanguage;
  private int selectedLength;

  public GenerationViewModel(
      ClassRepository classRepository, NameGenerationService generationService) {
    this.classRepository =
        Objects.requireNonNull(classRepository, "classRepository cannot be null");
    this.generationService =
        Objects.requireNonNull(generationService, "generationService cannot be null");

    this.classes = Collections.emptyList();
    this.results = Collections.emptyList();
    this.isGenerating = false;
    this.error = null;

    this.selectedEntityType = EntityType.CHARACTER;
    this.selectedClass = null;
    this.selectedLanguage = GenerationLanguage.RU;
    this.selectedLength = 12;
  }

  private PropertyChangeSupport getPropertyChangeSupport() {
    if (propertyChangeSupport == null) {
      propertyChangeSupport = new PropertyChangeSupport(this);
    }
    return propertyChangeSupport;
  }

  public void loadClasses() {
    try {
      List<CharacterClass> loadedClasses = classRepository.findAllActive();
      List<CharacterClass> oldValue = this.classes;
      this.classes = List.copyOf(loadedClasses);
      getPropertyChangeSupport().firePropertyChange(PROPERTY_CLASSES, oldValue, this.classes);

      if (!loadedClasses.isEmpty()) {
        this.selectedClass = loadedClasses.getFirst();
      }
    } catch (SQLException ex) {
      setError("Failed to load classes: " + ex.getMessage());
    }
  }

  public void generate(int count) {
    setGenerating(true);
    setError(null);

    try {
      List<String> generatedNames = new ArrayList<>();

      for (int i = 0; i < count; i++) {
        GenerationRequest request = buildRequest();
        GenerationResult result = generationService.generate(request);

        if (result.success()) {
          result.nickname().ifPresent(generatedNames::add);
        }
      }

      List<String> oldValue = this.results;
      this.results = Collections.unmodifiableList(generatedNames);
      getPropertyChangeSupport().firePropertyChange(PROPERTY_RESULTS, oldValue, this.results);
    } catch (SQLException ex) {
      setError("Generation failed: " + ex.getMessage());
    } finally {
      setGenerating(false);
    }
  }

  private GenerationRequest buildRequest() {
    Long classId = null;
    if (selectedEntityType == EntityType.CHARACTER && selectedClass != null) {
      classId = selectedClass.id();
    }

    return new GenerationRequest(
        selectedEntityType, selectedLanguage, selectedLength, classId, null);
  }

  // Getters

  public List<CharacterClass> getClasses() {
    return classes;
  }

  public List<String> getResults() {
    return results;
  }

  public boolean isGenerating() {
    return isGenerating;
  }

  private void setGenerating(boolean generating) {
    boolean oldValue = this.isGenerating;
    this.isGenerating = generating;
    getPropertyChangeSupport().firePropertyChange(PROPERTY_IS_GENERATING, oldValue, generating);
  }

  public String getError() {
    return error;
  }

  private void setError(String errorMessage) {
    String oldValue = this.error;
    this.error = errorMessage;
    getPropertyChangeSupport().firePropertyChange(PROPERTY_ERROR, oldValue, errorMessage);
  }

  public EntityType getSelectedEntityType() {
    return selectedEntityType;
  }

  public void setSelectedEntityType(EntityType entityType) {
    this.selectedEntityType = entityType;
  }

  // Setters

  public CharacterClass getSelectedClass() {
    return selectedClass;
  }

  public void setSelectedClass(CharacterClass characterClass) {
    this.selectedClass = characterClass;
  }

  public GenerationLanguage getSelectedLanguage() {
    return selectedLanguage;
  }

  public void setSelectedLanguage(GenerationLanguage language) {
    this.selectedLanguage = language;
  }

  // Property change support

  public int getSelectedLength() {
    return selectedLength;
  }

  public void setSelectedLength(int length) {
    this.selectedLength = length;
  }

  public void addPropertyChangeListener(PropertyChangeListener listener) {
    getPropertyChangeSupport().addPropertyChangeListener(listener);
  }

  public void removePropertyChangeListener(PropertyChangeListener listener) {
    getPropertyChangeSupport().removePropertyChangeListener(listener);
  }
}
