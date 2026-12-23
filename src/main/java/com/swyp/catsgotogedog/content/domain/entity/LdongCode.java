package com.swyp.catsgotogedog.content.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

// v2 법정동 지역 코드 (시군구 한 곳이 한 행)
@Entity
@Table(name = "ldong_code")
@IdClass(LdongCodeId.class)
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class LdongCode {

    @Id
    @Column(name = "ldong_regn_cd")
    private String ldongRegnCd;

    @Id
    @Column(name = "ldong_signgu_cd")
    private String ldongSignguCd;

    // 시도 이름
    @Column(name = "ldong_regn_nm", nullable = false)
    private String ldongRegnNm;

    // 시군구 이름. 구가 있는 시는 "수원시"와 "수원시 장안구"가 각각 한 행
    @Column(name = "ldong_signgu_nm", nullable = false)
    private String ldongSignguNm;
}
