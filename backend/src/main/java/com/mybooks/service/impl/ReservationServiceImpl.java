package com.mybooks.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mybooks.entity.Book;
import com.mybooks.entity.Reservation;
import com.mybooks.exception.BusinessException;
import com.mybooks.mapper.ReservationMapper;
import com.mybooks.service.BookService;
import com.mybooks.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ReservationServiceImpl extends ServiceImpl<ReservationMapper, Reservation> implements ReservationService {

    @Autowired
    private BookService bookService;

    @Override
    public IPage<Reservation> getMyReservations(Page<Reservation> page, Long userId) {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getUserId, userId);
        wrapper.orderByDesc(Reservation::getReserveDate);
        return this.page(page, wrapper);
    }

    @Override
    @Transactional
    public void reserveBook(Long userId, Long bookId) {
        Book book = bookService.getById(bookId);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }

        long reservationCount = this.lambdaQuery()
                .eq(Reservation::getBookId, bookId)
                .eq(Reservation::getStatus, "PENDING")
                .count();

        if (reservationCount >= 3) {
            throw new BusinessException("预约人数已满");
        }

        boolean alreadyReserved = this.lambdaQuery()
                .eq(Reservation::getUserId, userId)
                .eq(Reservation::getBookId, bookId)
                .eq(Reservation::getStatus, "PENDING")
                .exists();

        if (alreadyReserved) {
            throw new BusinessException("您已预约该图书");
        }

        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setBookId(bookId);
        reservation.setReserveDate(LocalDateTime.now());
        reservation.setStatus("PENDING");
        this.save(reservation);
    }

    @Override
    @Transactional
    public void cancelReservation(Long reservationId) {
        Reservation reservation = this.getById(reservationId);
        if (reservation == null) {
            throw new BusinessException("预约记录不存在");
        }

        if (!"PENDING".equals(reservation.getStatus())) {
            throw new BusinessException("无法取消该预约");
        }

        reservation.setStatus("CANCELLED");
        this.updateById(reservation);
    }
}