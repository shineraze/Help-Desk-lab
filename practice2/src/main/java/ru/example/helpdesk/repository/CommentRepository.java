package ru.example.helpdesk.repository;

import ru.example.helpdesk.model.TicketComment;

import java.util.List;

public interface CommentRepository {

    TicketComment add(TicketComment comment);

    List<TicketComment> findByTicketId(long ticketId);

    /**
     * Комментарии заявки с фильтром по признаку internal
     * (задание 6 уровня 1: только клиентские комментарии — internal = false).
     */
    List<TicketComment> findByTicketId(long ticketId, Boolean internal);
}
