package com.swyp.catsgotogedog.content.domain.entity.batch.check;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "content_fetch_check")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ContentFetchCheck {

    @EmbeddedId
    private ContentFetchCheckId id;

    @Column(name = "checked_at", nullable = false)
    private LocalDateTime checkedAt;

    @Column(name = "next_check_at", nullable = false)
    private LocalDateTime nextCheckAt;

    public static ContentFetchCheck noData(int contentId, String stepName, int recheckDays) {
        LocalDateTime now = LocalDateTime.now();
        return new ContentFetchCheck(new ContentFetchCheckId(contentId, stepName), now, now.plusDays(recheckDays));
    }
}