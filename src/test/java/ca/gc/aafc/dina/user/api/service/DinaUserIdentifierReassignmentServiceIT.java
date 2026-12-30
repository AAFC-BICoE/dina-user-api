package ca.gc.aafc.dina.user.api.service;

import java.util.UUID;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;

import ca.gc.aafc.dina.exception.ResourceNotFoundException;
import ca.gc.aafc.dina.jpa.BaseDAO;
import ca.gc.aafc.dina.testsupport.PostgresTestContainerInitializer;
import ca.gc.aafc.dina.testsupport.TransactionTestingHelper;
import ca.gc.aafc.dina.user.api.DinaUserModuleApiLauncher;
import ca.gc.aafc.dina.user.api.config.UserModuleTestConfiguration;
import ca.gc.aafc.dina.user.api.entity.Notification;
import ca.gc.aafc.dina.user.api.entity.UserPreference;
import ca.gc.aafc.dina.user.api.testsupport.factories.NotificationFactory;
import ca.gc.aafc.dina.user.api.testsupport.factories.UserPreferenceFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(classes = {UserModuleTestConfiguration.class, DinaUserModuleApiLauncher.class})
@TestPropertySource(properties = "spring.config.additional-location=classpath:application-test.yml")
@ContextConfiguration(initializers = { PostgresTestContainerInitializer.class })
public class DinaUserIdentifierReassignmentServiceIT {

  @Inject
  private BaseDAO baseDAO;

  @Inject
  private DinaUserIdentifierReassignmentService reassignmentService;

  @Inject
  private TransactionTestingHelper transactionTestingHelper;

  /**
   * Not transactional so reassign commits its own transaction and the values are read back
   * from the database instead of the persistence context.
   */
  @Test
  public void reassign_onValidIdentifiers_userPreferenceAndNotificationReassigned()
      throws ResourceNotFoundException {
    UUID fromUuid = UUID.randomUUID();
    UUID toUuid = UUID.randomUUID();

    UserPreference userPreference = UserPreferenceFactory.newUserPreference()
      .userId(fromUuid).build();
    Notification notification = NotificationFactory.newNotification()
      .userIdentifier(fromUuid).build();
    transactionTestingHelper.doInTransactionWithoutResult(t -> {
      baseDAO.create(userPreference);
      baseDAO.create(notification);
    });

    try {
      reassignmentService.reassign(fromUuid, toUuid);

      transactionTestingHelper.doInTransactionWithoutResult(t -> {
        assertEquals(toUuid, baseDAO.findOneByNaturalId(userPreference.getUuid(),
          UserPreference.class).getUserId());
        assertEquals(toUuid, baseDAO.findOneByNaturalId(notification.getUuid(),
          Notification.class).getUserIdentifier());
      });
    } finally {
      transactionTestingHelper.doInTransactionWithoutResult(t -> {
        baseDAO.delete(baseDAO.findOneByNaturalId(userPreference.getUuid(), UserPreference.class));
        baseDAO.delete(baseDAO.findOneByNaturalId(notification.getUuid(), Notification.class));
      });
    }
  }

  @Test
  @Transactional
  public void reassign_onMissingFromUserPreference_throwsException() {
    assertThrows(ResourceNotFoundException.class,
      () -> reassignmentService.reassign(UUID.randomUUID(), UUID.randomUUID()));
  }

  @Test
  @Transactional
  public void reassign_onExistingToUserPreference_throwsException() {
    UUID fromUuid = UUID.randomUUID();
    UUID toUuid = UUID.randomUUID();
    baseDAO.create(UserPreferenceFactory.newUserPreference().userId(fromUuid).build());
    baseDAO.create(UserPreferenceFactory.newUserPreference().userId(toUuid).build());

    assertThrows(IllegalStateException.class, () -> reassignmentService.reassign(fromUuid, toUuid));
  }
}
