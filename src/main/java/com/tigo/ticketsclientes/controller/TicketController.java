package com.tigo.ticketsclientes.controller;

import com.tigo.ticketsclientes.model.Ticket;
import com.tigo.ticketsclientes.repository.TicketRepository;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    private final TicketRepository ticketRepository;

    public TicketController(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @GetMapping
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    @GetMapping("/{id}")
    public Optional<Ticket> getTicketById(@PathVariable Long id) {
        return ticketRepository.findById(id);
    }

    @PostMapping
    public Ticket createTicket(@RequestBody Ticket ticket, HttpServletRequest request) {
        String rol = (String) request.getAttribute("rol");
        if (rol == null || !(rol.equals("USER") || rol.equals("ADMIN") || rol.equals("MANTENIMIENTO"))) {
            throw new RuntimeException("No autorizado para crear tickets");
        }
        ticket.setEstado("Abierto");
        return ticketRepository.save(ticket);
    }

    @PutMapping("/{id}")
    public Ticket updateTicket(@PathVariable Long id, @RequestBody Ticket ticketDetails) {
        Ticket ticket = ticketRepository.findById(id).orElseThrow();
        ticket.setEstado(ticketDetails.getEstado());
        ticket.setDescripcion(ticketDetails.getDescripcion());
        ticket.setAsunto(ticketDetails.getAsunto());
        return ticketRepository.save(ticket);
    }

    @DeleteMapping("/{id}")
    public void deleteTicket(@PathVariable Long id) {
        ticketRepository.deleteById(id);
    }
}
