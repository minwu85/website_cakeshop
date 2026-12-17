package com.cakeshop.service;

import com.cakeshop.entity.Orders;
import com.cakeshop.mapper.CustomRequestMapper;
import com.cakeshop.mapper.FavouriteMapper;
import com.cakeshop.mapper.MessageMapper;
import com.cakeshop.mapper.OrderMapper;
import com.cakeshop.mapper.PointsMapper;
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
        public final long points;
        public final List<Orders> recentOrders;

        Overview(long orders, BigDecimal spent, long openCustom, long unreadMessages, long favourites, long points, List<Orders> recent) {
            this.points = points;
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
        public long getPoints() { return points; }
        public List<Orders> getRecentOrders() { return recentOrders; }
    }

    private final OrderMapper orderMapper;
    private final CustomRequestMapper customMapper;
    private final MessageMapper messageMapper;
    private final FavouriteMapper favouriteMapper;
    private final PointsMapper pointsMapper;

    public AccountOverviewService(OrderMapper orderMapper, CustomRequestMapper customMapper,
                                  MessageMapper messageMapper, FavouriteMapper favouriteMapper, PointsMapper pointsMapper) {
        this.pointsMapper = pointsMapper;
        this.orderMapper = orderMapper;
        this.customMapper = customMapper;
        this.messageMapper = messageMapper;
        this.favouriteMapper = favouriteMapper;
    }

    public Overview overview(Integer userId) {
        BigDecimal spent = orderMapper.sumSpentByUser(userId);
        return new Overview(orderMapper.countByUser(userId), spent == null ? BigDecimal.ZERO : spent,
                customMapper.countOpenByUser(userId), messageMapper.countCustomerUnread(userId),
                favouriteMapper.count(userId), pointsMapper.balance(userId), orderMapper.selectByUser(userId, 0, 3));
    }
}
