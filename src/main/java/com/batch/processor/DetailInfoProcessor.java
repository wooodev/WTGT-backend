package com.batch.processor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.batch.config.FetchCheckStep;
import com.batch.dto.DetailInfoApiResponse;
import com.batch.dto.DetailInfoProcessResult;
import com.batch.exception.TourApiException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.swyp.catsgotogedog.content.domain.entity.Content;
import com.swyp.catsgotogedog.content.domain.entity.batch.check.ContentFetchCheck;
import com.swyp.catsgotogedog.content.domain.entity.batch.recur.RecurInformation;
import com.swyp.catsgotogedog.content.domain.entity.batch.recur.RecurInformationRoom;
import com.swyp.catsgotogedog.content.domain.entity.batch.recur.RecurInformationRoomImage;
import com.swyp.catsgotogedog.content.repository.ContentFetchCheckRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class DetailInfoProcessor implements ItemProcessor<Content, DetailInfoProcessResult> {

	private final RestClient restClient;
	private final String serviceKey;
	// 오류 응답({"resultCode":"10", ...})처럼 형태가 다른 응답도 읽어서 아래 resultCode 확인으로 넘기기 위해 모르는 필드는 무시
	private final ObjectMapper objectMapper = new ObjectMapper()
			.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	private final ContentFetchCheckRepository contentFetchCheckRepository;

	public DetailInfoProcessor(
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
	public DetailInfoProcessResult process(Content content) throws Exception {
		log.info("{} ({}, {}), 장소 반복 정보 수집 중", content.getTitle(), content.getContentId(), content.getContentTypeId());
		// DetailInfoApiResponse response = restClient.get()
		ResponseEntity<String> responseEntity = restClient.get()
				.uri(uriBuilder -> uriBuilder
						.path("/detailInfo2")
						.queryParam("serviceKey", "{serviceKey}")
						.queryParam("MobileOS", "ETC")
						.queryParam("MobileApp", "Catsgotogedog")
						.queryParam("contentId", content.getContentId())
						.queryParam("contentTypeId", content.getContentTypeId())
						.queryParam("_type", "json")
						.build(serviceKey)
				).retrieve()
				// .body(DetailInfoApiResponse.class);
				.toEntity(String.class);

		log.debug("status :: {} ", responseEntity.getStatusCode());
		log.debug("body :: {} ", responseEntity.getBody());

		DetailInfoApiResponse response = objectMapper.readValue(responseEntity.getBody(), DetailInfoApiResponse.class);

		// 응답 형태가 이상하거나 resultCode가 0000이 아니면 오류로 처리 (확인 기록을 남기지 않음)
		if(response == null || response.response() == null || response.response().header() == null
				|| !"0000".equals(response.response().header().resultCode())) {
			throw new TourApiException("detailInfo2 비정상 응답 - contentId: " + content.getContentId());
		}

		// 정상 응답인데 반복 정보가 없으면 기록하고 RECHECK_DAYS 동안 다시 조회하지 않음
		JsonNode itemsNode = (response.response().body() != null) ? response.response().body().items() : null;
		if(itemsNode == null || itemsNode.isEmpty()) {
			return noData(content);
		}

		// 숙박
		if("32".equals(String.valueOf(content.getContentTypeId()))) {
			log.info("{} ({}), 숙소 반복 정보 데이터 삽입 준비중", content.getTitle(), content.getContentId());
			DetailInfoApiResponse.Items<DetailInfoApiResponse.RoomItem> items = objectMapper.convertValue(itemsNode, new TypeReference<>() {});

			if(items == null || items.item() == null || items.item().isEmpty()) {
				return noData(content);
			}

			List<RecurInformationRoom> rooms = items.item().stream().map(dto -> {
				RecurInformationRoom room = RecurInformationRoom.builder()
						.content(content)
						.roomTitle(dto.roomtitle())
						.roomSize1(Integer.valueOf(dto.roomsize1()))
						.roomCount(Integer.valueOf(dto.roomcount()))
						.roomBaseCount(Integer.valueOf(dto.roombasecount()))
						.roomMaxCount(Integer.valueOf(dto.roommaxcount()))
						.offSeasonWeekMinFee(Integer.valueOf(dto.roomoffseasonminfee1()))
						.offSeasonWeekendMinFee(Integer.valueOf(dto.roomoffseasonminfee2()))
						.peakSeasonWeekMinFee(Integer.valueOf(dto.roompeakseasonminfee1()))
						.peakSeasonWeekendMinFee(Integer.valueOf(dto.roompeakseasonminfee2()))
						.roomIntro(dto.roomintro())
						.roomBathFacility("Y".equals(dto.roombathfacility()))
						.roomBath("Y".equals(dto.roombath()))
						.roomHomeTheater("Y".equals(dto.roomhometheater()))
						.roomAircondition("Y".equals(dto.roomaircondition()))
						.roomTv("Y".equals(dto.roomtv()))
						.roomPc("Y".equals(dto.roompc()))
						.roomCable("Y".equals(dto.roomcable()))
						.roomInternet("Y".equals(dto.roominternet()))
						.roomRefrigerator("Y".equals(dto.roomrefrigerator()))
						.roomToiletries("Y".equals(dto.roomtoiletries()))
						.roomSofa("Y".equals(dto.roomsofa()))
						.roomCook("Y".equals(dto.roomcook()))
						.roomTable("Y".equals(dto.roomtable()))
						.roomHairdryer("Y".equals(dto.roomhairdryer()))
						.roomSize2(new BigDecimal(dto.roomsize2()))
						.images(new ArrayList<>()).build();
				addRoomImageIfPresent(room, dto.roomimg1(), dto.roomimg1alt(), dto.roomimg1cpyrhtdiv());
				addRoomImageIfPresent(room, dto.roomimg2(), dto.roomimg2alt(), dto.roomimg2cpyrhtdiv());
				addRoomImageIfPresent(room, dto.roomimg3(), dto.roomimg3alt(), dto.roomimg3cpyrhtdiv());
				addRoomImageIfPresent(room, dto.roomimg4(), dto.roomimg4alt(), dto.roomimg4cpyrhtdiv());
				addRoomImageIfPresent(room, dto.roomimg5(), dto.roomimg5alt(), dto.roomimg5cpyrhtdiv());
				return room;
			}).collect(Collectors.toList());
			return new DetailInfoProcessResult(null, rooms);
		} else {
			log.info("{} ({}), 일반 반복 정보 데이터 삽입 준비중", content.getTitle(), content.getContentId());
			DetailInfoApiResponse.Items<DetailInfoApiResponse.GeneralItem> items = objectMapper.convertValue(itemsNode, new TypeReference<>() {});
			if(items == null || items.item() == null || items.item().isEmpty()) {
				return noData(content);
			}
			List<RecurInformation> infos = items.item().stream()
					.map(dto -> RecurInformation.builder()
							.content(content)
							.infoName(dto.infoname())
							.infoText(dto.infotext())
							.build()
					).collect(Collectors.toList());
			return new DetailInfoProcessResult(infos, null);
		}
	}

	// 반복 정보가 없는 장소: 확인 기록을 남기고 null 반환 (저장할 것 없음 → 필터)
	private DetailInfoProcessResult noData(Content content) {
		log.info("{} ({}), 장소의 반복 정보가 없어 {}일 뒤 다시 확인합니다.",
				content.getTitle(), content.getContentId(), FetchCheckStep.RECHECK_DAYS);
		contentFetchCheckRepository.save(
				ContentFetchCheck.noData(content.getContentId(), FetchCheckStep.DETAIL_INFO, FetchCheckStep.RECHECK_DAYS));
		return null;
	}

	private void addRoomImageIfPresent(RecurInformationRoom room, String url, String alt, String copyright) {
		if(url != null && !url.trim().isEmpty()) {
			RecurInformationRoomImage image = RecurInformationRoomImage.builder()
					.room(room)
					.imageUrl(url)
					.imageAlt(alt)
					.imageCopyright(copyright)
					.build();
			room.getImages().add(image);
		}
	}
}
