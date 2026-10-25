package org.tcgivent.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.tcgivent.model.Account;

@ApplicationScoped
public class AccountRepository implements PanacheRepository<Account> {
}
