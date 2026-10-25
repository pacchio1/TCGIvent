package org.tcgivent.service;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.core.Response;
import org.tcgivent.model.Account;
import org.tcgivent.repository.AccountRepository;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Provider
@Priority(Priorities.AUTHORIZATION + 1)
public class BannedAccountFilter implements ContainerRequestFilter {

    @Inject
    SecurityIdentity identity;

    @Inject
    JsonWebToken jwt;

    @Inject
    AccountRepository accountRepository;

    @Override
    public void filter(ContainerRequestContext ctx) {
        if (identity.isAnonymous()) {
            return;
        }
        Object accountIdClaim = jwt.getClaim("aid");
        if (accountIdClaim == null) {
            reject(ctx);
            return;
        }
        final Long accountId;
        try {
            accountId = Long.valueOf(accountIdClaim.toString());
        } catch (NumberFormatException e) {
            reject(ctx);
            return;
        }
        Account account = accountRepository.findById(accountId);
        if (account == null || !identity.hasRole(account.role.name())) {
            reject(ctx);
            return;
        }
        if (account.banned) {
            ctx.abortWith(Response.status(Response.Status.FORBIDDEN).entity("Il tuo account è sospeso").build());
        }
    }

    private void reject(ContainerRequestContext ctx) {
        ctx.abortWith(Response.status(Response.Status.UNAUTHORIZED).entity("Token non valido").build());
    }
}
