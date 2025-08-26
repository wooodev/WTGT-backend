package com.swyp.catsgotogedog.content.domain.entity.batch.information;

import com.swyp.catsgotogedog.content.domain.entity.Content;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "culture_information")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CultureInformation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "culture_id")
    private Integer cultureId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "content_id")
    private Content content;

    @Column(name = "content_type_id")
    private Integer contentTypeId;

    @Column(name = "scale")
    private String scale;

    @Column(name = "use_fee")
    private String useFee;

    @Column(name = "discount_info")
    private String discountInfo;

    @Column(name = "spend_time")
    private String spendTime;

    @Column(name = "parking_fee")
    private String parkingFee;

    @Column(name = "info_center")
    private String infoCenter;

    @Column(name = "accom_count")
    private String accomCount;

    @Column(name = "use_time")
    private String useTime;

    @Column(name = "rest_date")
    private String restDate;

    @Column(name = "parking")
    private String parking;

    @Column(name = "chk_baby_carriage")
    private String chkBabyCarriage;

    @Column(name = "chk_pet")
    private String chkPet;

    @Column(name = "chk_creditcard")
    private String chkCreditcard;
}
