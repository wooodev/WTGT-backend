package com.swyp.catsgotogedog.category.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.swyp.catsgotogedog.category.domain.response.LdongRegionResponse;
import com.swyp.catsgotogedog.category.domain.response.LdongSubRegionResponse;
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

    /**
     * 전체 시도와 하위 시군구 목록. 구가 있는 시는 시만 포함 ("수원시" O, "수원시 장안구" X)
     */
    public List<LdongRegionResponse> findRegions() {
        Map<String, List<LdongCode>> codesByRegn = getCodes().stream()
                .collect(Collectors.groupingBy(LdongCode::getLdongRegnCd, LinkedHashMap::new, Collectors.toList()));

        return codesByRegn.entrySet().stream()
                .map(entry -> new LdongRegionResponse(
                        entry.getKey(),
                        entry.getValue().get(0).getLdongRegnNm(),
                        entry.getValue().stream()
                                .filter(code -> !isDistrictOfCity(code))
                                .map(LdongSubRegionResponse::new)
                                .toList()
                ))
                .toList();
    }

    /**
     * 선택한 시군구 코드에, 구가 있는 시의 구 코드를 더한 목록 ("수원시" → "수원시" + "수원시 장안구" ...)
     */
    public List<String> includeDistricts(String ldongRegnCd, List<String> ldongSignguCds) {
        List<LdongCode> sameRegn = findByRegnCd(ldongRegnCd);
        List<String> selectedNames = sameRegn.stream()
                .filter(code -> ldongSignguCds.contains(code.getLdongSignguCd()))
                .map(LdongCode::getLdongSignguNm)
                .toList();

        return sameRegn.stream()
                .filter(code -> selectedNames.stream().anyMatch(name ->
                        code.getLdongSignguNm().equals(name) || code.getLdongSignguNm().startsWith(name + " ")))
                .map(LdongCode::getLdongSignguCd)
                .toList();
    }

    // "수원시 장안구"처럼 시에 속한 구인지. 시와 구 이름은 공백으로 구분됨
    private boolean isDistrictOfCity(LdongCode code) {
        return code.getLdongSignguNm().contains(" ");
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
