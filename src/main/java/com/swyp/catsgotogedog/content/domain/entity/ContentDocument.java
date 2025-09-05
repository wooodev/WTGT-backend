package com.swyp.catsgotogedog.content.domain.entity;

import org.springframework.data.annotation.Id;
import lombok.*;
import org.springframework.data.elasticsearch.annotations.*;

@Getter
@Document(indexName = "content", createIndex = true)
@Setting(settingPath = "elasticsearch/search-setting.json")
@Mapping(mappingPath = "elasticsearch/search-mapping.json")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ContentDocument {

    @Id
    @Field(name = "content_id", type = FieldType.Integer)
    private int contentId;

    @Field(name = "category_id")
    private String categoryId;

    @Field(name = "sido_code")
    private int sidoCode;

    @Field(name = "sigungu_code")
    private int sigunguCode;

    private String title;

    @Field(name = "content_type_id")
    private int contentTypeId;

    public static ContentDocument from(Content content){
        return ContentDocument.builder()
                .contentId(content.getContentId())
                .categoryId(content.getCategoryId())
                .sidoCode(content.getSidoCode())
                .sigunguCode(content.getSigunguCode())
                .title(content.getTitle())
                .contentTypeId(content.getContentTypeId())
                .build();
    }

}
