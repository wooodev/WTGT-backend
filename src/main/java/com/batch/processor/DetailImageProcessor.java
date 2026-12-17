package com.batch.processor;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.batch.config.FetchCheckStep;
import com.batch.dto.DetailImageResponse;
import com.batch.exception.TourApiException;
import com.swyp.catsgotogedog.content.domain.entity.Content;
import com.swyp.catsgotogedog.content.domain.entity.ContentImage;
import com.swyp.catsgotogedog.content.domain.entity.batch.check.ContentFetchCheck;
import com.swyp.catsgotogedog.content.repository.ContentFetchCheckRepository;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class DetailImageProcessor implements ItemProcessor<Content, List<ContentImage>> {

	private final RestClient restClient;
	private final String serviceKey;
	private final ContentFetchCheckRepository contentFetchCheckRepository;

	public DetailImageProcessor(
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
	public List<ContentImage> process(Content content) throws Exception {
		log.info("{} ({}), 이미지 정보 수집 중", content.getTitle(), content.getContentId());

		DetailImageResponse response = restClient.get()
				.uri(uriBuilder -> uriBuilder
						.path("/detailImage2")
						.queryParam("serviceKey", "{serviceKey}")
						.queryParam("MobileOS", "ETC")
						.queryParam("MobileApp", "Catsgotogedog")
						.queryParam("_type", "json")
						.queryParam("contentId", content.getContentId())
						.build(serviceKey)
				)
				.retrieve()
				.body(DetailImageResponse.class);

		// 응답 형태가 이상하거나 resultCode가 0000이 아니면 오류로 처리 (확인 기록을 남기지 않음)
		if (response == null || response.response() == null || response.response().header() == null
				|| !"0000".equals(response.response().header().resultCode())) {
			throw new TourApiException("detailImage2 비정상 응답 - contentId: " + content.getContentId());
		}

		DetailImageResponse.Body body = response.response().body();
		DetailImageResponse.Items items = (body != null) ? body.items() : null;

		// 정상 응답인데 이미지가 없으면 "이미지 없음"으로 기록하고 RECHECK_DAYS 동안 다시 조회하지 않음
		if (items == null || items.item() == null || items.item().isEmpty()) {
			log.info("{} ({}), 이미지 정보가 없어 {}일 뒤 다시 확인합니다.",
					content.getTitle(), content.getContentId(), FetchCheckStep.RECHECK_DAYS);
			contentFetchCheckRepository.save(
					ContentFetchCheck.noData(content.getContentId(), FetchCheckStep.IMAGE, FetchCheckStep.RECHECK_DAYS));
			return Collections.emptyList();
		}

		return response.response().body().items().item().stream()
				.map(item -> {
					return ContentImage.builder()
							.content(content)
							.imageUrl(item.originimgurl())
							.smallImageUrl(item.smallimageurl())
							.build();
				}).collect(Collectors.toList());
	}
}
