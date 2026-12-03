package dam.project.pss.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import dam.project.pss.data.local.entity.PendingSyncEntity;

@Dao
public interface PendingSyncDao {

    @Insert
    long insert(PendingSyncEntity pendingSync);

    @Update
    void update(PendingSyncEntity pendingSync);

    @Delete
    void delete(PendingSyncEntity pendingSync);

    @Query("DELETE FROM pending_sync WHERE id = :id")
    void deleteById(int id);

    @Query("SELECT * FROM pending_sync WHERE status = 'PENDING' ORDER BY created_at ASC")
    List<PendingSyncEntity> getAllPending();

    @Query("SELECT * FROM pending_sync WHERE entity_type = :entityType AND status = 'PENDING' ORDER BY created_at ASC")
    List<PendingSyncEntity> getPendingByEntityType(String entityType);

    @Query("SELECT * FROM pending_sync WHERE entity_type = :entityType AND local_entity_id = :localId LIMIT 1")
    PendingSyncEntity getPendingForEntity(String entityType, int localId);

    @Query("DELETE FROM pending_sync WHERE entity_type = :entityType AND local_entity_id = :localId")
    void deletePendingForEntity(String entityType, int localId);
}
