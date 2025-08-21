package com.batch.processor;

import java.util.Collections;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.batch.config.FetchCheckStep;
import com.batch.dto.DetailPetTourResponse;
import com.batch.exception.TourApiException;
import com.swyp.catsgotogedog.content.domain.entity.Content;
import com.swyp.catsgotogedog.content.domain.entity.batch.check.ContentFetchCheck;
import com.swyp.catsgotogedog.content.repository.ContentFetchCheckRepository;
import com.swyp.catsgotogedog.pet.domain.entity.PetGuide;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class DetailPetTourProcessor implements ItemProcessor<Content, PetGuide> {

	private final RestClient restClient;
	private final String serviceKey;
	private final ContentFetchCheckRepository contentFetchCheckRepository;

	public DetailPetTourProcessor(
			RestClient.Builder restClientBuilder,
			@Value("${tour.api.base-url}") String baseUrl,
			@Value("${tour.api.service-key}") String serviceKey,
			ContentFetchCheckRepository contentFetchCheckRepository
	) {
		this.restClient = restClientBuilder
				.baseUrl(baseUrl)
				.build();
		this.serviceKey = serviceKey;
		this.contentFetchCheckRepository = contentFetchCheckRepository;
	}

	@Override
	public PetGuide process(Content content) throws Exception {
		log.info("{} ({}), 반려동물 이용 가이드 수집 중", content.getTitle(), content.getContentId());

		DetailPetTourResponse response = restClient.get()
				.uri(uriBuilder -> uriBuilder
						.path("/detailPetTour2")
						.queryParam("serviceKey", "{serviceKey}")
						.queryParam("MobileOS", "ETC")
						.queryParam("MobileApp", "Catsgotogedog")
						.queryParam("_type", "json")
						.queryParam("contentId", content.getContentId())
						.build(serviceKey)
				)
				.retrieve()
				.body(DetailPetTourResponse.class);

		// 응답 형태가 이상하거나 resultCode가 0000이 아니면 오류로 처리 (확인 기록을 남기지 않음)
		if (response == null || response.response() == null || response.response().header() == null
				|| !"0000".equals(response.response().header().resultCode())) {
			throw new TourApiException("detailPetTour2 비정상 응답 - contentId: " + content.getContentId());
		}

		DetailPetTourResponse.Body body = response.response().body();
		DetailPetTourResponse.Items items = (body != null) ? body.items() : null;

		// 정상 응답인데 반려동물 정보가 없으면 기록하고 RECHECK_DAYS 동안 다시 조회하지 않음
		if (items == null || items.item() == null || items.item().isEmpty()) {
			log.info("{} ({}), 반려동물 이용 가이드 정보가 없어 {}일 뒤 다시 확인합니다.",
					content.getTitle(), content.getContentId(), FetchCheckStep.RECHECK_DAYS);
			saveFetchCheck(content);
			return null;
		}

		DetailPetTourResponse.Item item = items.item().get(0);

		// 반려동물 동반 불가 장소도 저장하지 않으므로 기록해서 매일 다시 조회하지 않게 함
		if ("불가능".equals(item.acmpyPsblCpam())) {
			log.info("{} ({}) 반려동물 동반 불가능하여 스킵, {}일 뒤 다시 확인합니다.",
					content.getTitle(), content.getContentId(), FetchCheckStep.RECHECK_DAYS);
			saveFetchCheck(content);
			return null;
		}

		return PetGuide.builder()
				.content(content)
				.petPrep(item.acmpyNeedMtr()) //동반시 준비물
				.accidentPrep(item.relaAcdntRiskMtr()) // 사고 대비사항
				.allowedPetType(item.acmpyPsblCpam()) // 동반가능 동물
				.availableFacility(item.relaPosesFclty()) // 보유시설
				.providedItem(item.relaFrnshPrdlst()) // 비치품목
				.etcInfo(item.etcAcmpyInfo()) // 기타 동반 정보
				.purchasableItem(item.relaPurcPrdlst()) // 구매가능 품목
				.withPet(item.acmpyTypeCd()) // 동반 가능 구역
				.rentItem(item.relaRntlPrdlst()) // 대여가능 품목
				.build();
	}

	private void saveFetchCheck(Content content) {
		contentFetchCheckRepository.save(
				ContentFetchCheck.noData(content.getContentId(), FetchCheckStep.PET_GUIDE, FetchCheckStep.RECHECK_DAYS));
	}
}
