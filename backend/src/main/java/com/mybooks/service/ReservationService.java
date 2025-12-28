package com.mybooks.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mybooks.entity.Reservation;

public interface ReservationService extends IService<Reservation> {
    IPage<Reservation> getMyReservations(Page<Reservation> page, Long userId);
    void reserveBook(Long userId, Long bookId);
    void cancelReservation(Long reservationId);
}