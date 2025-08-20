package com.swyp.catsgotogedog.content.domain.entity.batch.check;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class ContentFetchCheckId implements Serializable {

    @Column(name = "content_id")
    private int contentId;

    @Column(name = "step_name", length = 50)
    private String stepName;
}