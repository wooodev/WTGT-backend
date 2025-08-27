-- 레포츠(28) 소개 정보 (detailIntro2)
-- 값이 자유 형식 문자열이라 길이를 예측하기 어려운 칸은 TEXT로 둠

CREATE TABLE IF NOT EXISTS `catsgotogedog`.`leports_information` (
    `leports_id`        INT NOT NULL AUTO_INCREMENT,
    `content_id`        INT NOT NULL,
    `content_type_id`   INT NULL,
    `open_period`       TEXT NULL,
    `reservation`       TEXT NULL,
    `info_center`       TEXT NULL,
    `scale`             TEXT NULL,
    `accom_count`       TEXT NULL,
    `rest_date`         TEXT NULL,
    `use_time`          TEXT NULL,
    `use_fee`           TEXT NULL,
    `exp_age_range`     TEXT NULL,
    `parking`           TEXT NULL,
    `parking_fee`       TEXT NULL,
    `chk_baby_carriage` VARCHAR(200) NULL,
    `chk_pet`           VARCHAR(200) NULL,
    `chk_creditcard`    VARCHAR(200) NULL,
    PRIMARY KEY (`leports_id`),
    INDEX `leports_information_content_id_idx` (`content_id` ASC),
    CONSTRAINT `leports_information_content_id`
        FOREIGN KEY (`content_id`) REFERENCES `catsgotogedog`.`content` (`content_id`)
        ON DELETE CASCADE
) ENGINE = InnoDB;
