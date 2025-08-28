-- 쇼핑(38) 소개 정보 (detailIntro2)
-- 값이 자유 형식 문자열이라 길이를 예측하기 어려운 칸은 TEXT로 둠

CREATE TABLE IF NOT EXISTS `catsgotogedog`.`shopping_information` (
    `shopping_id`       INT NOT NULL AUTO_INCREMENT,
    `content_id`        INT NOT NULL,
    `content_type_id`   INT NULL,
    `sale_item`         TEXT NULL,
    `sale_item_cost`    TEXT NULL,
    `fair_day`          TEXT NULL,
    `open_date`         TEXT NULL,
    `shop_guide`        TEXT NULL,
    `culture_center`    TEXT NULL,
    `restroom`          TEXT NULL,
    `info_center`       TEXT NULL,
    `scale`             TEXT NULL,
    `rest_date`         TEXT NULL,
    `parking`           TEXT NULL,
    `open_time`         TEXT NULL,
    `chk_baby_carriage` VARCHAR(200) NULL,
    `chk_pet`           VARCHAR(200) NULL,
    `chk_creditcard`    VARCHAR(200) NULL,
    PRIMARY KEY (`shopping_id`),
    INDEX `shopping_information_content_id_idx` (`content_id` ASC),
    CONSTRAINT `shopping_information_content_id`
        FOREIGN KEY (`content_id`) REFERENCES `catsgotogedog`.`content` (`content_id`)
        ON DELETE CASCADE
) ENGINE = InnoDB;
