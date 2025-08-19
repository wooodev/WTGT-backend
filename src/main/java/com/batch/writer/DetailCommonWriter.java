package com.batch.writer;

import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import com.swyp.catsgotogedog.content.domain.entity.Content;
import com.swyp.catsgotogedog.content.repository.ContentRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class DetailCommonWriter implements ItemWriter<Content> {

	private final ContentRepository contentRepository;

	// 프로세서가 채운 개요를 DB에 저장 (개요 칸만 갱신)
	@Override
	public void write(Chunk<? extends Content> chunk) throws Exception {
		int updated = 0;
		for (Content content : chunk.getItems()) {
			String overview = content.getOverview();
			if (overview == null || overview.isEmpty()) {
				log.warn("{} ({}), 저장할 개요가 없습니다.", content.getTitle(), content.getContentId());
				continue;
			}
			updated += contentRepository.updateOverview(content.getContentId(), overview);
		}
		log.info("개요 {}건 저장", updated);
	}
}
