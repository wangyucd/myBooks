package com.mybooks.service;

import java.util.Map;

public interface StatisticsService {
    Map<String, Object> getOverview();
    Map<String, Object> getPopularBooks();
    Map<String, Object> getBorrowRanking();
    Map<String, Object> getUserActivity();
}