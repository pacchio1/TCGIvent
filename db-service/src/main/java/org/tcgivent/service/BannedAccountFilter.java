package org.tcgivent.service;

import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.Priority;
import jakarta.annotation.security.DenyAll;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.ext.Provider;
import jakarta.ws.rs.core.Response;
import org.tcgivent.model.Account;
import org.tcgivent.repository.AccountRepository;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.lang.reflect.Method;

@Provider
@Priority(Priorities.AUTHORIZATION + 1)
public class BannedAccountFilter implements ContainerRequestFilter {

    @Inject
    SecurityIdentity identity;

    @Inject
    JsonWebToken jwt;

    @Inject
    AccountRepository accountRepository;

    @Inject
    ResourceInfo resourceInfo;

    @Override
    public void filter(ContainerRequestContext ctx) {
        if (isPublicEndpoint()) {
            return;
        }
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

    private boolean isPublicEndpoint() {
        Method method = resourceInfo.getResourceMethod();
        Class<?> resource = resourceInfo.getResourceClass();
        if (method == null || resource == null) {
            return true;
        }
        if (method.isAnnotationPresent(PermitAll.class)) {
            return true;
        }
        if (method.isAnnotationPresent(RolesAllowed.class)
                || method.isAnnotationPresent(Authenticated.class)
                || method.isAnnotationPresent(DenyAll.class)) {
            return false;
        }
        return resource.isAnnotationPresent(PermitAll.class);
    }

    private void reject(ContainerRequestContext ctx) {
        ctx.abortWith(Response.status(Response.Status.UNAUTHORIZED).entity("Token non valido").build());
    }
}
