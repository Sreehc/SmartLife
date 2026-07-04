package com.smartlife.modules.search.service;

import com.smartlife.modules.search.dto.SearchSuggestItemResponse;
import com.smartlife.modules.search.mapper.SearchMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SearchService {

    private final SearchMapper searchMapper;

    public SearchService(SearchMapper searchMapper) {
        this.searchMapper = searchMapper;
    }

    public List<SearchSuggestItemResponse> suggest(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }
        return searchMapper.suggest(keyword.trim());
    }
}
