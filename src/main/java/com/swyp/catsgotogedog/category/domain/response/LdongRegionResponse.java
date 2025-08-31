package com.swyp.catsgotogedog.category.domain.response;

import java.util.List;

// 시도와 하위 시군구 목록 (v2 법정동 지역 코드)
public record LdongRegionResponse(
        String ldongRegnCd,
        String regionName,
        List<LdongSubRegionResponse> subRegions
) {
}
