package com.swyp.catsgotogedog.category.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.swyp.catsgotogedog.content.domain.entity.LdongCode;
import com.swyp.catsgotogedog.content.domain.response.RegionCodeResponse;
import com.swyp.catsgotogedog.content.repository.LdongCodeRepository;

import lombok.RequiredArgsConstructor;

// v2 법정동 지역 코드(ldong_code) 조회
@Service
@RequiredArgsConstructor
public class LdongCodeService {

    private final LdongCodeRepository ldongCodeRepository;

    // ldong_code는 Flyway로만 바뀌므로 처음 한 번만 읽어서 메모리에 보관
    private volatile List<LdongCode> codes;

    /**
     * 지역 이름. 시군구 코드가 없거나 모르는 코드면 시군구 이름은 빈 문자열
     * @return 시도 코드가 없거나 모르는 코드면 empty
     */
    public Optional<RegionCodeResponse> findRegionName(String ldongRegnCd, String ldongSignguCd) {
        List<LdongCode> sameRegn = findByRegnCd(ldongRegnCd);
        if (sameRegn.isEmpty()) {
            return Optional.empty();
        }

        String signguName = sameRegn.stream()
                .filter(code -> code.getLdongSignguCd().equals(ldongSignguCd))
                .map(LdongCode::getLdongSignguNm)
                .findFirst()
                .orElse("");

        return Optional.of(new RegionCodeResponse(sameRegn.get(0).getLdongRegnNm(), signguName));
    }

    private List<LdongCode> findByRegnCd(String ldongRegnCd) {
        return getCodes().stream()
                .filter(code -> code.getLdongRegnCd().equals(ldongRegnCd))
                .toList();
    }

    private List<LdongCode> getCodes() {
        List<LdongCode> loaded = codes;
        if (loaded == null) {
            loaded = ldongCodeRepository.findAllByOrderByLdongRegnCdAscLdongSignguCdAsc();
            codes = loaded;
        }
        return loaded;
    }
}
