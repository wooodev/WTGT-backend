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
@Table(name = "shopping_information")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShoppingInformation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "shopping_id")
    private Integer shoppingId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "content_id")
    private Content content;

    @Column(name = "content_type_id")
    private Integer contentTypeId;

    @Column(name = "sale_item")
    private String saleItem;

    @Column(name = "sale_item_cost")
    private String saleItemCost;

    @Column(name = "fair_day")
    private String fairDay;

    @Column(name = "open_date")
    private String openDate;

    @Column(name = "shop_guide")
    private String shopGuide;

    @Column(name = "culture_center")
    private String cultureCenter;

    @Column(name = "restroom")
    private String restroom;

    @Column(name = "info_center")
    private String infoCenter;

    @Column(name = "scale")
    private String scale;

    @Column(name = "rest_date")
    private String restDate;

    @Column(name = "parking")
    private String parking;

    @Column(name = "open_time")
    private String openTime;

    @Column(name = "chk_baby_carriage")
    private String chkBabyCarriage;

    @Column(name = "chk_pet")
    private String chkPet;

    @Column(name = "chk_creditcard")
    private String chkCreditcard;
}
