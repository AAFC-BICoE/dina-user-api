package ca.gc.aafc.dina.user.api.testsupport.factories;

import java.util.UUID;

import ca.gc.aafc.dina.user.api.entity.Notification;

public class NotificationFactory {

  public static Notification.NotificationBuilder newNotification() {
    return Notification.builder()
      .uuid(UUID.randomUUID())
      .userIdentifier(UUID.randomUUID())
      .type("info")
      .title("my title")
      .status(Notification.Status.NEW);
  }
}
