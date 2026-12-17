package com.cakeshop.service;

import com.cakeshop.entity.Orders;
import com.cakeshop.mapper.CustomRequestMapper;
import com.cakeshop.mapper.FavouriteMapper;
import com.cakeshop.mapper.MessageMapper;
import com.cakeshop.mapper.OrderMapper;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

/** The numbers on the customer's "My account" overview. */
@Service
public class AccountOverviewService {

    public static class Overview {
        public final long orders;
        public final BigDecimal spent;
        public final long openCustom;
        public final long unreadMessages;
        public final long favourites;
        public final List<Orders> recentOrders;

        Overview(long orders, BigDecimal spent, long openCustom, long unreadMessages, long favourites, List<Orders> recent) {
            this.orders = orders;
            this.spent = spent;
            this.openCustom = openCustom;
            this.unreadMessages = unreadMessages;
            this.favourites = favourites;
            this.recentOrders = recent;
        }

        public long getOrders() { return orders; }
        public BigDecimal getSpent() { return spent; }
        public long getOpenCustom() { return openCustom; }
        public long getUnreadMessages() { return unreadMessages; }
        public long getFavourites() { return favourites; }
        public List<Orders> getRecentOrders() { return recentOrders; }
    }

    private final OrderMapper orderMapper;
    private final CustomRequestMapper customMapper;
    private final MessageMapper messageMapper;
    private final FavouriteMapper favouriteMapper;

    public AccountOverviewService(OrderMapper orderMapper, CustomRequestMapper customMapper,
                                  MessageMapper messageMapper, FavouriteMapper favouriteMapper) {
        this.orderMapper = orderMapper;
        this.customMapper = customMapper;
        this.messageMapper = messageMapper;
        this.favouriteMapper = favouriteMapper;
    }

    public Overview overview(Integer userId) {
        BigDecimal spent = orderMapper.sumSpentByUser(userId);
        return new Overview(orderMapper.countByUser(userId), spent == null ? BigDecimal.ZERO : spent,
                customMapper.countOpenByUser(userId), messageMapper.countCustomerUnread(userId),
                favouriteMapper.count(userId), orderMapper.selectByUser(userId, 0, 3));
    }
}
