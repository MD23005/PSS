package dam.project.pss.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "pending_sync")
public class PendingSyncEntity {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "entity_type")
    private String entityType; // e.g., "VENDEDOR", "PRODUCTO", "SUBASTA", "OFERTA"

    @ColumnInfo(name = "local_entity_id")
    private int localEntityId;

    @ColumnInfo(name = "operation")
    private String operation; // "CREATE", "UPDATE", "DELETE"

    @ColumnInfo(name = "payload_json")
    private String payloadJson;

    @ColumnInfo(name = "status")
    private String status; // "PENDING", "SYNCING", "FAILED"

    @ColumnInfo(name = "retry_count")
    private int retryCount = 0;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    public PendingSyncEntity() {
    }

    @Ignore
    public PendingSyncEntity(String entityType, int localEntityId, String operation, String payloadJson) {
        this.entityType = entityType;
        this.localEntityId = localEntityId;
        this.operation = operation;
        this.payloadJson = payloadJson;
        this.status = "PENDING";
        this.retryCount = 0;
        this.createdAt = System.currentTimeMillis();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public int getLocalEntityId() {
        return localEntityId;
    }

    public void setLocalEntityId(int localEntityId) {
        this.localEntityId = localEntityId;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public String getPayloadJson() {
        return payloadJson;
    }

    public void setPayloadJson(String payloadJson) {
        this.payloadJson = payloadJson;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getRetryCount() {
        return retryCount;
    }

    public void setRetryCount(int retryCount) {
        this.retryCount = retryCount;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
