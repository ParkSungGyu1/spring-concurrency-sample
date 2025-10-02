package com.example.concurrency.service;

import com.example.concurrency.domain.Coupon;
import com.example.concurrency.domain.CouponStat;
import com.example.concurrency.repository.CouponRepository;
import com.example.concurrency.repository.CouponStatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeadlockProneService {

    private final CouponRepository couponRepo;
    private final CouponStatRepository statRepo;

    // T1: 쿠폰 -> 통계 순서
    @Transactional
    public void flowA(Long couponId) {
        Coupon c = couponRepo.findByIdForUpdate(couponId).orElseThrow();
        c.issueOne();

        CouponStat s = statRepo.findByCouponIdForUpdate(couponId).orElseGet(() -> {
            CouponStat ns = new CouponStat();
            return statRepo.save(ns);
        });
        s.inc();
    }

    // T2: 통계 -> 쿠폰 순서 (역순)  ==> T1과 교착 위험
    @Transactional
    public void flowB(Long couponId) {
        CouponStat s = statRepo.findByCouponIdForUpdate(couponId).orElseThrow();
        s.inc();

        Coupon c = couponRepo.findByIdForUpdate(couponId).orElseThrow();
        c.issueOne();
    }
}