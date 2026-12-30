package ca.gc.aafc.dina.user.api.testsupport.factories;

import java.util.List;
import java.util.UUID;

import ca.gc.aafc.dina.user.api.entity.UserPreference;

public class UserPreferenceFactory {

  public static UserPreference.UserPreferenceBuilder newUserPreference() {
    return UserPreference.builder()
      .uuid(UUID.randomUUID())
      .userId(UUID.randomUUID())
      .savedExportColumnSelection(List.of());
  }
}
