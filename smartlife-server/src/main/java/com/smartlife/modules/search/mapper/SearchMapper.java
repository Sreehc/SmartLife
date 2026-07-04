package com.smartlife.modules.search.mapper;

import com.smartlife.modules.search.dto.SearchSuggestItemResponse;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SearchMapper {

    List<SearchSuggestItemResponse> suggest(@Param("keyword") String keyword);
}
