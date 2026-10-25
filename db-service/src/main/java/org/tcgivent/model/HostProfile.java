package org.tcgivent.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "host_profile")
public class HostProfile extends PanacheEntity {

    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false, unique = true)
    public Account account;

    @Column(name = "first_name", nullable = false)
    public String firstName;

    @Column(name = "last_name", nullable = false)
    public String lastName;

    @Column(name = "birth_date", nullable = false)
    public LocalDate birthDate;

    @Column(name = "store_name", nullable = false)
    public String storeName;

    @Column(name = "city", nullable = false)
    public String city;

    @Column(name = "address", nullable = false)
    public String address;

    @Column(name = "tax_code", nullable = false)
    public String taxCode;

    @Column(name = "phone", nullable = false)
    public String phone;

    public static HostProfile findByAccountId(Long accountId) {
        return find("account.id", accountId).firstResult();
    }
}
