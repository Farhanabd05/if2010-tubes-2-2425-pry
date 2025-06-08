package com.labpro.Notification;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.animation.PauseTransition;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class NotificationManager {
	private static NotificationManager instance;
	private final List<CourierNotification> pendingNotifications = new ArrayList<>();
	private boolean isShowingNotification = false;
	private Stage ownerStage;
	private final Thread notificationThread;
	private boolean running = true;
	private final Object lock = new Object();
	private final Set<Integer> processedShipmentIds = new HashSet<>();


	private NotificationManager(Stage ownerStage) {
		this.ownerStage = ownerStage;

		// Create background thread for notification processing
		notificationThread = new Thread(() -> {
			while (running) {
				try {
					processNextNotificationInBackground();
					Thread.sleep(200); // Small delay to avoid excessive CPU usage
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					break;
				} catch (Exception e) {
					System.err.println("Error in notification thread: " + e.getMessage());
				}
			}
		});

		notificationThread.setDaemon(true);
		notificationThread.setName("NotificationProcessorThread");
		notificationThread.start();
	}

	public static synchronized NotificationManager getInstance(Stage ownerStage) {
		if (instance == null) {
			instance = new NotificationManager(ownerStage);
		} else if (ownerStage != null) {
			instance.ownerStage = ownerStage;
		}
		return instance;
	}

	public void addNotification(CourierNotification notification) {
		synchronized (pendingNotifications) {
			// Check for duplicates or already processed shipments
			boolean isDuplicate = pendingNotifications.stream()
					.anyMatch(n -> n.getCourierId() == notification.getCourierId()
							&& n.shipmentId() == notification.shipmentId());

			boolean alreadyProcessed = processedShipmentIds.contains(notification.shipmentId());

			if (!isDuplicate && !alreadyProcessed) {
				pendingNotifications.add(notification);
				System.out.println("Added notification: " + notification.getMessage());
				synchronized (lock) {
					lock.notify(); // Wake up the background thread if it's waiting
				}
			} else {
				System.out.println("Duplicate or already processed notification skipped: " + notification.getMessage());
			}
		}
	}

	private void processNextNotificationInBackground() {
		if (isShowingNotification) {
			try {
				synchronized (lock) {
					lock.wait(); // Wait until signaled
				}
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return;
			}
		}

		CourierNotification next = null;
		synchronized (pendingNotifications) {
			if (!pendingNotifications.isEmpty()) {
				next = pendingNotifications.remove(0);
			}
		}

		if (next != null) {
			final CourierNotification notification = next;
			isShowingNotification = true;

			Platform.runLater(() -> showNotification(notification));
		} else {
			// No notifications, wait for new ones
			try {
				synchronized (lock) {
					lock.wait(5000); // Wait up to 5 seconds for new notifications
				}
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}
	}

	private void showNotification(CourierNotification notification) {
		// Check if the stage is ready
		if (ownerStage == null || !ownerStage.isShowing()) {
			// If stage isn't ready, queue the notification for later
			synchronized (pendingNotifications) {
				pendingNotifications.add(0, notification);
				System.out.println("Stage not ready, queuing notification");
			}
			isShowingNotification = false;
			synchronized (lock) {
				lock.notify(); // Signal the background thread
			}
			return;
		}

		System.out.println("Showing notification: " + notification.getMessage());

		Popup popup = new Popup();
		popup.setAutoFix(true);
		popup.setAutoHide(true);
		popup.setHideOnEscape(true);

		// Create notification UI
		VBox container = new VBox(5);
		container.setStyle("-fx-background-color: white; " +
				"-fx-background-radius: 6; " +
				"-fx-border-color: #d1d5db; " +
				"-fx-border-width: 1; " +
				"-fx-border-radius: 6; " +
				"-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 3); " +
				"-fx-padding: 15;");
		container.setPrefWidth(300);

		HBox header = new HBox(10);
		header.setAlignment(Pos.CENTER_LEFT);

		StackPane iconContainer = new StackPane();
		Circle backgroundCircle = new Circle(12, Color.DODGERBLUE);
		Text bellIcon = new Text("!");
		bellIcon.setFill(Color.WHITE);
		bellIcon.setStyle("-fx-font-weight: bold;");
		iconContainer.getChildren().addAll(backgroundCircle, bellIcon);

		Label titleLabel = new Label("New Assignment");
		titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #1f2937;");
		header.getChildren().addAll(iconContainer, titleLabel);

		Label messageLabel = new Label(notification.getMessage());
		messageLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #4b5563; -fx-wrap-text: true;");

		Label timeLabel = new Label(notification.getFormattedTimestamp());
		timeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #9ca3af;");
		timeLabel.setAlignment(Pos.CENTER_RIGHT);

		container.getChildren().addAll(header, messageLabel, timeLabel);
		popup.getContent().add(container);

		try {
			popup.setX(ownerStage.getX() + ownerStage.getWidth() - 320);
			popup.setY(ownerStage.getY() + ownerStage.getHeight() - 150);
			popup.show(ownerStage);

			processedShipmentIds.add(notification.shipmentId());

			// Auto-close after 5 seconds
			PauseTransition delay = new PauseTransition(Duration.seconds(5));
			delay.setOnFinished(event -> {
				popup.hide();
				isShowingNotification = false;
				synchronized (lock) {
					lock.notify(); // Signal the background thread to continue
				}
			});
			delay.play();
		} catch (Exception e) {
			System.err.println("Error showing notification: " + e.getMessage());
			isShowingNotification = false;
			synchronized (lock) {
				lock.notify(); // Signal the background thread even if there's an error
			}
		}
	}

	public void clearNotificationsForCourier(int courierId) {
		synchronized (pendingNotifications) {
			List<CourierNotification> toRemove = new ArrayList<>();
			for (CourierNotification notification : pendingNotifications) {
				if (notification.getCourierId() == courierId) {
					toRemove.add(notification);
				}
			}
			pendingNotifications.removeAll(toRemove);
			System.out.println("Cleared " + toRemove.size() + " notifications for courier ID: " + courierId);
		}
	}

	public void shutdown() {
		running = false;
		notificationThread.interrupt();
		try {
			notificationThread.join(1000);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	public void resetProcessedNotifications() {
		synchronized (pendingNotifications) {
			processedShipmentIds.clear();
		}
	}
}