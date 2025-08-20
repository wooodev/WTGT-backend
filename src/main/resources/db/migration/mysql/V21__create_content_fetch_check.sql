CREATE TABLE `catsgotogedog`.`content_fetch_check` (
    `content_id`    INT NOT NULL,
    `step_name`     VARCHAR(50) NOT NULL,
    `checked_at`    DATETIME NOT NULL,   -- 마지막으로 확인한 시각
    `next_check_at` DATETIME NOT NULL,   -- 이 시각 전까지는 다시 확인하지 않음
    PRIMARY KEY (`content_id`, `step_name`),
    CONSTRAINT `content_fetch_check_content_id`
        FOREIGN KEY (`content_id`) REFERENCES `catsgotogedog`.`content` (`content_id`)
        ON DELETE CASCADE
);