package com.example.concurrency.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "coupons")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor @Builder
public class Coupon {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int totalQuantity;

    @Column(nullable = false)
    private int issuedCount;

    @Version // <- 추가
    private Long version;

    public boolean issueOne() {
        if (issuedCount >= totalQuantity) return false;
        issuedCount += 1;
        return true;
    }
}

