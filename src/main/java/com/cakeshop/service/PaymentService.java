package com.cakeshop.service;

import com.cakeshop.entity.Orders;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.OrderMapper;
import com.cakeshop.mapper.PaymentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * DEMO payment. No card number or any payment detail is ever asked for or stored.
 * A real provider (hosted checkout) replaces MOCK_CARD later.
 */
@Service
public class PaymentService {

    public static final String MOCK_CARD = "MOCK_CARD";
    public static final String PAY_AT_PICKUP = "PAY_AT_PICKUP";

    private final OrderMapper orderMapper;
    private final PaymentMapper paymentMapper;

    public PaymentService(OrderMapper orderMapper, PaymentMapper paymentMapper) {
        this.orderMapper = orderMapper;
        this.paymentMapper = paymentMapper;
    }

    /** Customer pays (demo) or chooses to pay in store / on delivery. */
    @Transactional
    public void pay(Integer userId, Integer orderId, String method) {
        Orders o = orderId == null ? null : orderMapper.selectById(orderId);
        if (o == null || !o.getUserId().equals(userId)) {
            throw new BusinessException("Order not found.");
        }
        if (!o.isPayable()) {
            throw new BusinessException("This order can no longer be paid.");
        }
        paymentMapper.insertIfAbsent(orderId, o.getTotalPrice()); // orders from before 0.5.0 have no row
        if (MOCK_CARD.equals(method)) {
            if (paymentMapper.markPaid(orderId, MOCK_CARD) == 0) {
                throw new BusinessException("This order is already paid.");
            }
        } else if (PAY_AT_PICKUP.equals(method)) {
            if (paymentMapper.setMethod(orderId, PAY_AT_PICKUP) == 0) {
                throw new BusinessException("This order is already paid.");
            }
        } else {
            throw new BusinessException("Please choose a payment method.");
        }
    }

    /** Admin records that cash was received (for pay-in-store orders). */
    @Transactional
    public void adminMarkPaid(Integer orderId) {
        Orders o = orderId == null ? null : orderMapper.selectById(orderId);
        if (o == null) {
            throw new BusinessException("Order not found.");
        }
        if ("REJECTED".equals(o.getOrderStatus()) || "CANCELLED".equals(o.getOrderStatus())) {
            throw new BusinessException("A cancelled or rejected order cannot be paid.");
        }
        paymentMapper.insertIfAbsent(orderId, o.getTotalPrice());
        if (paymentMapper.markPaid(orderId, "CASH") == 0) {
            throw new BusinessException("This order is already paid or refunded.");
        }
    }
}
