package kr.ac.knue.cms.catalog;

import java.util.List;
import java.util.Optional;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CatalogMapper {
    List<CatalogRecord> selectRecords(@Param("operationId") String operationId, @Param("keyword") String keyword, @Param("filter") String filter, @Param("size") int size, @Param("offset") int offset);

    Optional<CatalogRecord> selectRecordByKey(@Param("operationId") String operationId, @Param("recordKey") String recordKey);

    int updateCodeUsage(@Param("codeId") String codeId, @Param("active") boolean active, @Param("reason") String reason);

    int logicalDeleteFile(@Param("fileId") String fileId, @Param("reason") String reason);

    int insertMutationRecord(@Param("operationId") String operationId, @Param("recordKey") String recordKey, @Param("payload") String payload, @Param("searchableText") String searchableText);
}
