package com.mybooks.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mybooks.entity.Book;
import com.mybooks.entity.Borrow;
import com.mybooks.entity.Comment;
import com.mybooks.entity.User;
import com.mybooks.service.BookService;
import com.mybooks.service.BorrowService;
import com.mybooks.service.CommentService;
import com.mybooks.service.StatisticsService;
import com.mybooks.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private BookService bookService;

    @Autowired
    private UserService userService;

    @Autowired
    private BorrowService borrowService;

    @Autowired
    private CommentService commentService;

    @Override
    public Map<String, Object> getOverview() {
        Map<String, Object> result = new HashMap<>();

        long totalBooks = bookService.count();
        long totalUsers = userService.count();
        long borrowedBooks = borrowService.lambdaQuery()
                .eq(Borrow::getStatus, "BORROWED")
                .count();
        long overdueBooks = borrowService.lambdaQuery()
                .eq(Borrow::getStatus, "BORROWED")
                .lt(Borrow::getDueDate, java.time.LocalDateTime.now())
                .count();

        result.put("totalBooks", totalBooks);
        result.put("totalUsers", totalUsers);
        result.put("borrowedBooks", borrowedBooks);
        result.put("overdueBooks", overdueBooks);

        return result;
    }

    @Override
    public Map<String, Object> getPopularBooks() {
        Map<String, Object> result = new HashMap<>();

        List<Book> books = bookService.list();
        Map<Long, Long> borrowCountMap = borrowService.lambdaQuery()
                .select(Borrow::getBookId)
                .groupBy(Borrow::getBookId)
                .list()
                .stream()
                .collect(Collectors.groupingBy(Borrow::getBookId, Collectors.counting()));

        List<Map<String, Object>> popularBooks = books.stream()
                .sorted((b1, b2) -> {
                    Long count1 = borrowCountMap.getOrDefault(b1.getId(), 0L);
                    Long count2 = borrowCountMap.getOrDefault(b2.getId(), 0L);
                    return count2.compareTo(count1);
                })
                .limit(10)
                .map(book -> {
                    Map<String, Object> bookMap = new HashMap<>();
                    bookMap.put("id", book.getId());
                    bookMap.put("title", book.getTitle());
                    bookMap.put("author", book.getAuthor());
                    bookMap.put("borrowCount", borrowCountMap.getOrDefault(book.getId(), 0L));
                    return bookMap;
                })
                .collect(Collectors.toList());

        result.put("popularBooks", popularBooks);
        return result;
    }

    @Override
    public Map<String, Object> getBorrowRanking() {
        Map<String, Object> result = new HashMap<>();

        List<User> users = userService.list();
        Map<Long, Long> userBorrowCountMap = borrowService.lambdaQuery()
                .select(Borrow::getUserId)
                .groupBy(Borrow::getUserId)
                .list()
                .stream()
                .collect(Collectors.groupingBy(Borrow::getUserId, Collectors.counting()));

        List<Map<String, Object>> ranking = users.stream()
                .sorted((u1, u2) -> {
                    Long count1 = userBorrowCountMap.getOrDefault(u1.getId(), 0L);
                    Long count2 = userBorrowCountMap.getOrDefault(u2.getId(), 0L);
                    return count2.compareTo(count1);
                })
                .limit(10)
                .map(user -> {
                    Map<String, Object> userMap = new HashMap<>();
                    userMap.put("id", user.getId());
                    userMap.put("username", user.getUsername());
                    userMap.put("realName", user.getRealName());
                    userMap.put("borrowCount", userBorrowCountMap.getOrDefault(user.getId(), 0L));
                    return userMap;
                })
                .collect(Collectors.toList());

        result.put("borrowRanking", ranking);
        return result;
    }

    @Override
    public Map<String, Object> getUserActivity() {
        Map<String, Object> result = new HashMap<>();

        long activeUsers = borrowService.lambdaQuery()
                .eq(Borrow::getStatus, "BORROWED")
                .select(Borrow::getUserId)
                .list()
                .stream()
                .map(Borrow::getUserId)
                .distinct()
                .count();

        long totalComments = commentService.count();

        result.put("activeUsers", activeUsers);
        result.put("totalComments", totalComments);

        return result;
    }
}