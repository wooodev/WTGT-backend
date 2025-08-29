-- 장소에 v2 법정동 지역 코드 추가 (기존 sido_code, sigungu_code는 그대로 유지)
-- ldong_code에 없는 새 코드가 와도 장소 저장이 실패하지 않도록 외래키는 걸지 않음
-- 기존 장소는 NULL이며, 전체 재수집 때 채움

ALTER TABLE `catsgotogedog`.`content`
    ADD COLUMN `ldong_regn_cd` VARCHAR(10) NULL AFTER `sigungu_code`,
    ADD COLUMN `ldong_signgu_cd` VARCHAR(10) NULL AFTER `ldong_regn_cd`,
    ADD INDEX `content_ldong_code_idx` (`ldong_regn_cd` ASC, `ldong_signgu_cd` ASC);
