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
@Table(name = "leports_information")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeportsInformation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "leports_id")
    private Integer leportsId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "content_id")
    private Content content;

    @Column(name = "content_type_id")
    private Integer contentTypeId;

    @Column(name = "open_period")
    private String openPeriod;

    @Column(name = "reservation")
    private String reservation;

    @Column(name = "info_center")
    private String infoCenter;

    @Column(name = "scale")
    private String scale;

    @Column(name = "accom_count")
    private String accomCount;

    @Column(name = "rest_date")
    private String restDate;

    @Column(name = "use_time")
    private String useTime;

    @Column(name = "use_fee")
    private String useFee;

    @Column(name = "exp_age_range")
    private String expAgeRange;

    @Column(name = "parking")
    private String parking;

    @Column(name = "parking_fee")
    private String parkingFee;

    @Column(name = "chk_baby_carriage")
    private String chkBabyCarriage;

    @Column(name = "chk_pet")
    private String chkPet;

    @Column(name = "chk_creditcard")
    private String chkCreditcard;
}
