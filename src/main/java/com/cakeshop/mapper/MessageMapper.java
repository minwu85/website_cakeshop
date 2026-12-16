package com.cakeshop.mapper;

import com.cakeshop.entity.Message;
import com.cakeshop.entity.MessageThread;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

public interface MessageMapper {

    int insertThread(MessageThread t);

    int insertMessage(Message m);

    MessageThread selectThreadById(@Param("threadId") Integer threadId);

    List<Message> selectMessages(@Param("threadId") Integer threadId);

    List<MessageThread> selectByUser(@Param("userId") Integer userId);

    long countOpenByUser(@Param("userId") Integer userId);

    /** Threads with something the customer has not read yet. */
    long countCustomerUnread(@Param("userId") Integer userId);

    /** Threads with something the shop has not read yet. */
    long countShopUnread();

    /** filter: ALL | UNREAD | OPEN | CLOSED */
    List<MessageThread> selectAdminPage(@Param("filter") String filter, @Param("offset") int offset, @Param("limit") int limit);

    long countAdmin(@Param("filter") String filter);

    Map<String, Object> adminCounts();

    /** A customer message arrived: shop must read it, the thread moves to the top. */
    int touchByCustomer(@Param("threadId") Integer threadId);

    /** A shop reply arrived: the customer must read it. */
    int touchByShop(@Param("threadId") Integer threadId);

    int markCustomerRead(@Param("threadId") Integer threadId);

    int markShopRead(@Param("threadId") Integer threadId);

    /** Changes the status only if it is still "from" (returns 0 if someone else was faster). */
    int moveStatus(@Param("threadId") Integer threadId, @Param("from") String from, @Param("to") String to);
}
