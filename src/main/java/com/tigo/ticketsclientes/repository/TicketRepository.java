package com.tigo.ticketsclientes.repository;

import com.tigo.ticketsclientes.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
}
