package com.swyp.catsgotogedog.content.sync;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.swyp.catsgotogedog.content.domain.entity.ContentDocument;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ContentCdcMessage(
        @JsonProperty("content_id") int contentId,
        @JsonProperty("category_id") String categoryId,
        @JsonProperty("title") String title,
        @JsonProperty("content_type_id") int contentTypeId,
        @JsonProperty("sido_code") int sidoCode,
        @JsonProperty("sigungu_code") int sigunguCode,
        @JsonProperty("__deleted") boolean deleted
) {
    public ContentDocument toDocument() {
        return ContentDocument.builder()
                .contentId(contentId)
                .categoryId(categoryId)
                .title(title)
                .contentTypeId(contentTypeId)
                .sidoCode(sidoCode)
                .sigunguCode(sigunguCode)
                .build();
    }
}