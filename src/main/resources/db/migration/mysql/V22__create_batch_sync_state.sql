-- 배치가 공공데이터에서 마지막으로 받아 온 날짜 (modifiedtime 기준)
-- 다음 실행은 last_synced_date 다음 날부터 어제까지 하루씩 요청함
CREATE TABLE IF NOT EXISTS `catsgotogedog`.`batch_sync_state` (
    `sync_key`         VARCHAR(50) NOT NULL,
    `last_synced_date` DATE NOT NULL,
    `updated_at`       DATETIME NOT NULL,
    PRIMARY KEY (`sync_key`)
) ENGINE = InnoDB;
