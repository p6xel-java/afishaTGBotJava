package com.example.telegramAfishaBot.service;

import com.example.telegramAfishaBot.dto.BotResponse;
import com.example.telegramAfishaBot.dto.CatalogSession;
import com.example.telegramAfishaBot.dto.EventPage;
import com.example.telegramAfishaBot.dto.EventResponseDto;
import com.example.telegramAfishaBot.formatter.EventFormatter;
import com.example.telegramAfishaBot.keyboard.KeyboardFactory;
import com.example.telegramAfishaBot.repository.CatalogSessionRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private final EventService eventService;

    private final CatalogSessionRepository sessionRepository;

    private final EventFormatter eventFormatter;

    private final KeyboardFactory keyboardFactory;

    @Value("${afisha.events.page-size}")
    private int pageSize;

    public BotResponse openCatalog(long chatId) {

        return createCatalog(chatId, "", eventService.getUpcomingEvents());
    }

    public BotResponse search(long chatId, String query) {

        return createCatalog(chatId, query, eventService.search(query));
    }

    private BotResponse createCatalog(long chatId, String query, List<EventResponseDto> events) {

        if (events.isEmpty()) {

            String text = query.isBlank() ? "Ближайших мероприятий пока нет." : "По запросу ничего не найдено.";
            return new BotResponse(text, true, false);
        }

        CatalogSession session = sessionRepository.create(chatId, query, events);
        return renderPage(session, 0);
    }

    public BotResponse showPage(long chatId, UUID sessionId, int pageNumber) {

        CatalogSession session = sessionRepository.find(sessionId, chatId).orElse(null);

        if (session == null) {
            return expiredSession();
        }

        return renderPage(session, pageNumber);
    }

    public BotResponse showEvent(long chatId, UUID sessionId, int eventIndex) {

        CatalogSession session = sessionRepository.find(sessionId, chatId).orElse(null);

        if (session == null) {
            return expiredSession();
        }

        if (eventIndex < 0 || eventIndex >= session.getEvents().size()) {

            return new BotResponse("Мероприятие не найдено. Открой /events заново.", false, false);
        }

        EventResponseDto event = session.getEvents().get(eventIndex);

        int previousPage = eventIndex / getPageSize();

        return new BotResponse(eventFormatter.formatDetails(event), keyboardFactory.createBackKeyboard(sessionId, previousPage));
    }

    public BotResponse showSearchInstructions(long chatId, UUID sessionId, int previousPage) {

        CatalogSession session = sessionRepository.find(sessionId, chatId).orElse(null);

        if (session == null) {
            return expiredSession();
        }

        EventPage page = paginate(session.getEvents(), previousPage);

        return new BotResponse(
                """
                🔍 Поиск мероприятий

                Введи команду /search и поисковый запрос.

                Например:

                /search концерт
                /search выставка
                /search Эрмитаж
                """,
                keyboardFactory.createBackKeyboard(sessionId, page.getPage()));
    }

    private BotResponse renderPage(CatalogSession session, int requestedPage) {

        EventPage page = paginate(session.getEvents(), requestedPage);
        StringBuilder message = new StringBuilder();
        if (session.getQuery().isBlank()) {
            message.append("🎭 Ближайшие мероприятия\n\n");

        } else {
            message.append("🔍 Результаты поиска: ").append(session.getQuery()).append("\n\n");
        }

        message.append("Страница %d из %d\nНайдено: %d\n\n".formatted(page.getPage() + 1, page.getTotalPages(), page.getTotalEvents()));

        int offset = page.getPage() * getPageSize();

        for (int i = 0; i < page.getEvents().size(); i++) {

            message.append(offset + i + 1).append(". ").append(eventFormatter.formatCatalogItem(page.getEvents().get(i))).append("\n");
        }

        return new BotResponse(message.toString(), keyboardFactory.createCatalogKeyboard(session, page, getPageSize()));
    }

    public EventPage paginate(List<EventResponseDto> events, int requestedPage) {

        int size = getPageSize();
        int totalEvents = events.size();
        int totalPages = totalEvents == 0 ? 1 : 1 + (totalEvents - 1) / size;

        int page = Math.max(0, Math.min(requestedPage, totalPages - 1));
        int fromIndex = page * size;
        int toIndex = fromIndex + Math.min(size, totalEvents - fromIndex);

        return new EventPage(List.copyOf(events.subList(fromIndex, toIndex)), page, totalPages, totalEvents);
    }

    private int getPageSize() {

        if (pageSize < 1 || pageSize > 5) {
            throw new IllegalStateException("Размер страницы должен быть между 1 и 5");
        }

        return pageSize;
    }

    private BotResponse expiredSession() {

        return new BotResponse(
                """
                Этот каталог больше не доступен.

                Открой актуальный список командой /events
                или выполни поиск заново.
                """, false, false);
    }
}