package com.feusap.rekaku.event_service.service;

import com.feusap.rekaku.event_service.mapper.EventMapper;
import com.feusap.rekaku.event_service.repository.EventRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class EventService {
    private final EventRepository eventRepository;
    private final EventMapper eventMapper;
}
