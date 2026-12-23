package com.swyp.catsgotogedog.content.repository;

import java.util.List;

import com.swyp.catsgotogedog.content.domain.entity.Content;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.swyp.catsgotogedog.content.domain.entity.Content;

public interface ContentRepository extends JpaRepository<Content, Integer> {
    Content findByContentId(int contentId);

    @Query(value =
            "SELECT c.* FROM content c "
                    + "LEFT JOIN hashtag h ON c.content_id = h.content_id "
                    + "WHERE h.content_id IS NULL", nativeQuery = true)
    List<Content> findContentsWithoutHashtags();

    List<Content> findAllByContentIdIn(List<Integer> contentIds);

    /**
     * 이미지가 있는 컨텐츠만 랜덤으로 5개 조회 (AI 추천용)
     */
    @Query(value = """
    SELECT DISTINCT c.* FROM content c 
    WHERE c.image != ""
    AND c.overview != ""
    ORDER BY RAND() LIMIT 5
    """, nativeQuery = true)
    List<Content> findRandomContentsWithImages();

    /**
     * 특정 해시태그를 가진 장소들 중 이미지가 있는 장소만 랜덤으로 5개 조회 (찜한 장소 제외)
     */
    @Query(value = """
    SELECT DISTINCT c.* FROM content c 
    INNER JOIN hashtag h ON c.content_id = h.content_id 
    WHERE h.content IN :hashtags 
    AND c.content_id NOT IN :excludeContentIds
    AND c.image != ""
    AND c.overview != ""
    ORDER BY RAND() LIMIT 5
    """, nativeQuery = true)
    List<Content> findRandomContentsByHashtagsExcluding(
            @Param("hashtags") List<String> hashtags,
            @Param("excludeContentIds") List<Integer> excludeContentIds
    );

    /**
     * 새 지역 코드(시도)에 속한 장소 ID
     */
    @Query("SELECT c.contentId FROM Content c WHERE c.ldongRegnCd = :regnCd")
    List<Integer> findIdsByLdongRegnCd(@Param("regnCd") String regnCd);

    /**
     * 새 지역 코드(시도 + 시군구 여러 개)에 속한 장소 ID
     */
    @Query("SELECT c.contentId FROM Content c WHERE c.ldongRegnCd = :regnCd AND c.ldongSignguCd IN :signguCds")
    List<Integer> findIdsByLdongSignguCds(@Param("regnCd") String regnCd, @Param("signguCds") List<String> signguCds);

    /**
     * 새 지역 코드(시도)에 속한 특정 타입의 장소 ID (AI 플래너용)
     */
    @Query("SELECT c.contentId FROM Content c WHERE c.ldongRegnCd = :regnCd AND c.contentTypeId IN :contentTypeIds")
    List<Integer> findIdsByLdongRegnCdAndContentTypeIds(
            @Param("regnCd") String regnCd, @Param("contentTypeIds") List<Integer> contentTypeIds);

    /**
     * 배치(개요 단계): 개요만 갱신. 다른 칸은 건드리지 않음
     */
    @Modifying
    @Query("UPDATE Content c SET c.overview = :overview WHERE c.contentId = :contentId")
    int updateOverview(@Param("contentId") int contentId, @Param("overview") String overview);
}
