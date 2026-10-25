package org.tcgivent.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.tcgivent.model.Event;
import org.tcgivent.model.EventSignup;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class EventSignupRepository implements PanacheRepository<EventSignup> {

    public boolean existsByEventAndUser(Event event, Long userId) {
        return count("event.id = ?1 and user.id = ?2", event.id, userId) > 0;
    }

    public Map<Long, Long> countsByEventId(List<Long> eventIds) {
        Map<Long, Long> counts = new HashMap<>();
        if (eventIds.isEmpty()) {
            return counts;
        }
        List<Object[]> rows = getEntityManager().createQuery(
                "select s.event.id, count(s) from EventSignup s where s.event.id in :ids group by s.event.id",
                Object[].class)
                .setParameter("ids", eventIds)
                .getResultList();
        for (Object[] row : rows) {
            counts.put((Long) row[0], (Long) row[1]);
        }
        return counts;
    }
}
