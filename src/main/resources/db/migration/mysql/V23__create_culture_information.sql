-- 문화시설(14) 소개 정보 (detailIntro2)
-- 값이 자유 형식 문자열이라 길이를 예측하기 어려운 칸은 TEXT로 둠

CREATE TABLE IF NOT EXISTS `catsgotogedog`.`culture_information` (
    `culture_id`        INT NOT NULL AUTO_INCREMENT,
    `content_id`        INT NOT NULL,
    `content_type_id`   INT NULL,
    `scale`             TEXT NULL,
    `use_fee`           TEXT NULL,
    `discount_info`     TEXT NULL,
    `spend_time`        TEXT NULL,
    `parking_fee`       TEXT NULL,
    `info_center`       TEXT NULL,
    `accom_count`       TEXT NULL,
    `use_time`          TEXT NULL,
    `rest_date`         TEXT NULL,
    `parking`           TEXT NULL,
    `chk_baby_carriage` VARCHAR(200) NULL,
    `chk_pet`           VARCHAR(200) NULL,
    `chk_creditcard`    VARCHAR(200) NULL,
    PRIMARY KEY (`culture_id`),
    INDEX `culture_information_content_id_idx` (`content_id` ASC),
    CONSTRAINT `culture_information_content_id`
        FOREIGN KEY (`content_id`) REFERENCES `catsgotogedog`.`content` (`content_id`)
        ON DELETE CASCADE
) ENGINE = InnoDB;
