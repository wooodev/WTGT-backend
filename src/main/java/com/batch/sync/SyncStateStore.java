package com.batch.sync;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

// batch_sync_state 테이블 읽기/쓰기
@Component
@RequiredArgsConstructor
public class SyncStateStore {

    private final JdbcTemplate jdbcTemplate;

    public Optional<LocalDate> getLastSyncedDate(String syncKey) {
        List<LocalDate> dates = jdbcTemplate.queryForList(
                "SELECT last_synced_date FROM batch_sync_state WHERE sync_key = ?",
                LocalDate.class, syncKey);
        return dates.stream().findFirst();
    }

    public void saveLastSyncedDate(String syncKey, LocalDate date) {
        jdbcTemplate.update(
                "INSERT INTO batch_sync_state (sync_key, last_synced_date, updated_at) VALUES (?, ?, NOW()) "
                        + "ON DUPLICATE KEY UPDATE last_synced_date = VALUES(last_synced_date), updated_at = NOW()",
                syncKey, date);
    }
}
