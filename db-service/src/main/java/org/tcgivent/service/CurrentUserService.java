package org.tcgivent.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;
import org.tcgivent.model.Account;
import org.tcgivent.model.HostProfile;
import org.tcgivent.model.UserProfile;
import org.tcgivent.repository.AccountRepository;
import org.tcgivent.repository.HostProfileRepository;
import org.tcgivent.repository.UserProfileRepository;
import org.eclipse.microprofile.jwt.JsonWebToken;

@ApplicationScoped
public class CurrentUserService {

    @Inject
    JsonWebToken jwt;

    @Inject
    AccountRepository accountRepository;

    @Inject
    UserProfileRepository userProfileRepository;

    @Inject
    HostProfileRepository hostProfileRepository;

    public Long accountId() {
        Object claim = jwt.getClaim("aid");
        if (claim == null) {
            throw new NotFoundException();
        }
        return Long.valueOf(claim.toString());
    }

    public boolean isAdmin() {
        return jwt.getGroups() != null && jwt.getGroups().contains("ADMIN");
    }

    public Account account() {
        Account account = accountRepository.findById(accountId());
        if (account == null) {
            throw new NotFoundException();
        }
        return account;
    }

    public UserProfile userProfile() {
        return UserProfile.findByAccountId(accountId());
    }

    public UserProfile requireUserProfile() {
        UserProfile profile = userProfile();
        if (profile == null) {
            throw new NotFoundException();
        }
        return profile;
    }

    public HostProfile hostProfile() {
        return HostProfile.findByAccountId(accountId());
    }

    public HostProfile requireHostProfile() {
        HostProfile profile = hostProfile();
        if (profile == null) {
            throw new NotFoundException();
        }
        return profile;
    }
}
