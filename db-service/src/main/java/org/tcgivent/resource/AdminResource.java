package org.tcgivent.resource;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.tcgivent.dto.AccountAdminDto;
import org.tcgivent.model.Account;
import org.tcgivent.model.HostProfile;
import org.tcgivent.model.UserProfile;
import org.tcgivent.repository.AccountRepository;
import org.tcgivent.repository.HostProfileRepository;
import org.tcgivent.repository.UserProfileRepository;
import org.tcgivent.service.CurrentUserService;

import java.util.ArrayList;
import java.util.List;

@Path("/api/admin")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("ADMIN")
public class AdminResource {

    @Inject
    AccountRepository accountRepository;

    @Inject
    UserProfileRepository userProfileRepository;

    @Inject
    HostProfileRepository hostProfileRepository;

    @Inject
    CurrentUserService currentUser;

    @GET
    @Path("/accounts")
    public List<AccountAdminDto> accounts() {
        List<Account> accounts = accountRepository.list("order by id");
        List<AccountAdminDto> dtos = new ArrayList<>();
        for (Account account : accounts) {
            dtos.add(toDto(account));
        }
        return dtos;
    }

    @POST
    @Path("/{id}/ban")
    @Transactional
    public Response ban(@PathParam("id") Long id) {
        setBanned(id, true);
        return Response.noContent().build();
    }

    @POST
    @Path("/{id}/unban")
    @Transactional
    public Response unban(@PathParam("id") Long id) {
        setBanned(id, false);
        return Response.noContent().build();
    }

    private void setBanned(Long id, boolean banned) {
        if (id.equals(currentUser.accountId())) {
            throw new BadRequestException("Non puoi bannare te stesso");
        }
        Account account = accountRepository.findById(id);
        if (account == null) {
            throw new NotFoundException();
        }
        account.banned = banned;
        accountRepository.persist(account);
    }

    private AccountAdminDto toDto(Account account) {
        String displayName = null;
        if (account.role.name().equals("USER")) {
            UserProfile profile = UserProfile.findByAccountId(account.id);
            displayName = profile != null ? profile.username : null;
        } else if (account.role.name().equals("HOST")) {
            HostProfile profile = HostProfile.findByAccountId(account.id);
            displayName = profile != null ? profile.storeName : null;
        }
        return new AccountAdminDto(account.id, account.email, account.role.name(), account.banned, displayName);
    }
}
