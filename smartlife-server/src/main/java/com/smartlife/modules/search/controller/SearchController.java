package com.smartlife.modules.search.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.modules.search.dto.SearchSuggestItemResponse;
import com.smartlife.modules.search.service.SearchService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/search")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/suggest")
    public ApiResponse<List<SearchSuggestItemResponse>> suggest(@RequestParam String keyword) {
        return ApiResponse.success(searchService.suggest(keyword));
    }
}
