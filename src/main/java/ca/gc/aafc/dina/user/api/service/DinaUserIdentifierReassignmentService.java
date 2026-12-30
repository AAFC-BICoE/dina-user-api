package ca.gc.aafc.dina.user.api.service;

import java.util.List;
import java.util.UUID;
import lombok.NonNull;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ca.gc.aafc.dina.exception.ResourceNotFoundException;
import ca.gc.aafc.dina.jpa.BaseDAO;
import ca.gc.aafc.dina.user.api.dto.UserPreferenceDto;
import ca.gc.aafc.dina.user.api.entity.Notification;
import ca.gc.aafc.dina.user.api.entity.UserPreference;

/**
 * Reassigns all the records (user preference and notifications) linked to a user identifier
 * to another user identifier.
 */
@Service
@Log4j2
public class DinaUserIdentifierReassignmentService {

  private static final String USER_ID_PROPERTY = "userId";
  private static final String USER_IDENTIFIER_PROPERTY = "userIdentifier";

  private final BaseDAO baseDAO;

  public DinaUserIdentifierReassignmentService(BaseDAO baseDAO) {
    this.baseDAO = baseDAO;
  }

  /**
   * Reassign user preference and notifications from one user identifier to another.
   *
   * @param fromUuid current user identifier
   * @param toUuid   new user identifier
   * @throws IllegalArgumentException if both identifiers are the same
   * @throws ResourceNotFoundException if fromUuid has no user preference
   * @throws IllegalStateException if toUuid already has a user preference
   */
  @Transactional
  public void reassign(@NonNull UUID fromUuid, @NonNull UUID toUuid)
      throws ResourceNotFoundException {
    if (fromUuid.equals(toUuid)) {
      throw new IllegalArgumentException("Can't reassign a user identifier to itself");
    }

    UserPreference userPreference =
      baseDAO.findOneByProperty(UserPreference.class, USER_ID_PROPERTY, fromUuid);
    if (userPreference == null) {
      throw ResourceNotFoundException.create(UserPreferenceDto.TYPENAME, fromUuid);
    }

    // userId is unique on UserPreference
    if (baseDAO.existsByProperty(UserPreference.class, USER_ID_PROPERTY, toUuid)) {
      throw new IllegalStateException("A user preference already exists for " + toUuid);
    }

    userPreference.setUserId(toUuid);
    baseDAO.update(userPreference);

    List<Notification> notifications =
      baseDAO.findByProperty(Notification.class, USER_IDENTIFIER_PROPERTY, fromUuid);
    for (Notification notification : notifications) {
      notification.setUserIdentifier(toUuid);
      baseDAO.update(notification);
    }
  }
}
