package ua.artsschool.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Сповіщення про зміну наповненості групи
 */
public class CapacityAlert {
    private String id;
    private String groupId;
    private String groupName;
    private AlertType alertType;
    private String message;
    private LocalDateTime createdAt;
    private boolean acknowledged;

    public enum AlertType {
        GROUP_FULL("🔴 Група переповнена"),
        GROUP_UNDERFILLED("🟡 Недостатньо учнів"),
        GROUP_FORMING("🔵 Набір до групи"),
        APPROACHING_FULL("🟠 Майже заповнена (>80%)"),
        STATUS_CHANGED("ℹ️ Статус змінено");

        private final String displayName;
        AlertType(String displayName) { this.displayName = displayName; }
        public String getDisplayName() { return displayName; }
    }

    public CapacityAlert() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.acknowledged = false;
    }

    public CapacityAlert(String groupId, String groupName, AlertType alertType, String message) {
        this();
        this.groupId = groupId;
        this.groupName = groupName;
        this.alertType = alertType;
        this.message = message;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getGroupId() { return groupId; }
    public void setGroupId(String groupId) { this.groupId = groupId; }
    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
    public AlertType getAlertType() { return alertType; }
    public void setAlertType(AlertType alertType) { this.alertType = alertType; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public boolean isAcknowledged() { return acknowledged; }
    public void setAcknowledged(boolean acknowledged) { this.acknowledged = acknowledged; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CapacityAlert)) return false;
        CapacityAlert that = (CapacityAlert) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return String.format("[%s] %s: %s (%s)",
                createdAt.toLocalTime(), alertType.getDisplayName(), groupName, message);
    }
}
