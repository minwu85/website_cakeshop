package com.cakeshop.mapper;

import com.cakeshop.entity.CartItem;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface CartMapper {
    /** Creates the user's cart row if it does not exist yet (safe to call repeatedly). */
    int createIfAbsent(@Param("userId") Integer userId);

    Integer selectCartId(@Param("userId") Integer userId);

    List<CartItem> selectItems(@Param("userId") Integer userId);

    /** Adds quantity to the line, capped at maxQty. */
    int addItem(@Param("cartId") Integer cartId, @Param("cakeId") Integer cakeId,
                @Param("quantity") int quantity, @Param("maxQty") int maxQty);

    int setQuantity(@Param("cartId") Integer cartId, @Param("cakeId") Integer cakeId,
                    @Param("quantity") int quantity);

    int removeItem(@Param("cartId") Integer cartId, @Param("cakeId") Integer cakeId);

    int clear(@Param("cartId") Integer cartId);

    /** Number of cakes in the cart (sum of quantities) for the menu badge. */
    long countItems(@Param("userId") Integer userId);
}
