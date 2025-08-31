package com.swyp.catsgotogedog.category.domain.response;

import com.swyp.catsgotogedog.content.domain.entity.LdongCode;

public record LdongSubRegionResponse(
        String ldongSignguCd,
        String regionName
) {
    public LdongSubRegionResponse(LdongCode code) {
        this(code.getLdongSignguCd(), code.getLdongSignguNm());
    }
}
