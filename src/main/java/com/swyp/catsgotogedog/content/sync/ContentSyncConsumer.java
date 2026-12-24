package com.swyp.catsgotogedog.content.sync;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.swyp.catsgotogedog.content.domain.entity.ContentDocument;
import com.swyp.catsgotogedog.content.repository.ContentElasticRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class ContentSyncConsumer {

    private final ContentElasticRepository contentElasticRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "cdc.catsgotogedog.content")
    public void consume(List<ConsumerRecord<String, String>> records) {
        // 같은 콘텐츠가 여러 번 바뀌었으면 마지막 상태만 남긴다
        Map<Integer, ContentCdcMessage> latest = new LinkedHashMap<>();
        for (ConsumerRecord<String, String> record : records) {
            if (record.value() == null) continue; // 삭제 뒤에 따라오는 빈 메시지
            try {
                ContentCdcMessage message = objectMapper.readValue(record.value(), ContentCdcMessage.class);
                latest.put(message.contentId(), message);
            } catch (JsonProcessingException e) {
                log.error("CDC 메시지 해석 실패, 건너뜀. offset={}, key={}", record.offset(), record.key(), e);
            }
        }

        List<ContentDocument> upserts = new ArrayList<>();
        List<Integer> deletes = new ArrayList<>();
        for (ContentCdcMessage message : latest.values()) {
            if (message.deleted()) deletes.add(message.contentId());
            else upserts.add(message.toDocument());
        }

        if (!upserts.isEmpty()) contentElasticRepository.saveAll(upserts);
        if (!deletes.isEmpty()) contentElasticRepository.deleteAllById(deletes);
        log.info("ES 동기화 완료. 저장={}, 삭제={}", upserts.size(), deletes.size());
    }
}