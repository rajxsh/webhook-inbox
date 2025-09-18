package io.webhookinbox.server.service;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.webhookinbox.server.model.Event;
import io.webhookinbox.server.model.Inbox;
import io.webhookinbox.server.repository.EventRepository;
import io.webhookinbox.server.repository.InboxRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final InboxRepository inboxRepository;
    private final ObjectMapper objectMapper; //for converting maps to JSON Strings

    @Autowired
    public EventService(EventRepository eventRepository, InboxRepository inboxRepository){

        this.eventRepository =eventRepository;
        this.inboxRepository = inboxRepository;
        this.objectMapper = new ObjectMapper();

    }

    public List<Event> listLatest(String slug, int limit) {
        var inbox = inboxRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Inbox not found: " + slug));
        var all = eventRepository.findByInboxIdOrderByReceivedAtDesc(inbox.getId());
        return all.stream().limit(limit).toList();
    }


    public Event createEvent(String slug, HttpServletRequest request) {

        Inbox inbox = inboxRepository.findBySlug(slug).orElseThrow(() -> new RuntimeException("Inbox not found with slug:" + slug));

        Event newEvent = new Event();
        newEvent.setInboxId(inbox.getId());
        newEvent.setIpAddress(request.getRemoteAddr());
        newEvent.setHttpMethod(request.getMethod());
        newEvent.setHttpPath(request.getRequestURI());
        newEvent.setQueryParams(request.getQueryString());

        newEvent.setHeadersJson(extractHeadersAsJson(request));
        newEvent.setBody(extractBody(request));

        return eventRepository.save(newEvent);
    }

        private String extractHeadersAsJson(HttpServletRequest request){
            Map<String, String> headers = new HashMap<>();
            Collections.list(request.getHeaderNames()).forEach(headerName -> headers.put(headerName, request.getHeader(headerName)));

            try {
                return objectMapper.writeValueAsString(headers);
            } catch (JsonProcessingException e) {
                return "{\"error\":\"Could not serialize headers\"}";
            }
        }

        private String extractBody(HttpServletRequest request) {
            try{
                return request.getReader().lines().collect(Collectors.joining(System.lineSeparator()));
            }
            catch (IOException e)
            {
                return "Error reading request body: " + e.getMessage();
            }
        }
        }

