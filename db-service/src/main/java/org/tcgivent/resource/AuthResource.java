package org.tcgivent.resource;

import io.quarkus.security.Authenticated;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.tcgivent.dto.AuthResponse;
import org.tcgivent.dto.LoginRequest;
import org.tcgivent.dto.RegisterHostRequest;
import org.tcgivent.dto.RegisterUserRequest;
import org.tcgivent.service.AuthService;
import org.tcgivent.service.LoginRateLimitService;

@Path("/api/auth")
@PermitAll
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    private static final String SESSION_COOKIE = "tcgivent_session";

    @ConfigProperty(name = "app.jwt.cookie-secure", defaultValue = "false")
    boolean secureCookie;

    @Inject
    AuthService authService;

    @Inject
    JsonWebToken jwt;

    @Inject
    LoginRateLimitService loginRateLimit;

    @POST
    @Path("/register/user")
    public Response registerUser(@Valid RegisterUserRequest request) {
        return issueSession(authService.registerUser(request));
    }

    @POST
    @Path("/register/host")
    public Response registerHost(@Valid RegisterHostRequest request) {
        return issueSession(authService.registerHost(request));
    }

    @POST
    @Path("/login")
    public Response login(@Valid LoginRequest request) {
        LoginRateLimitService.Reservation reservation = loginRateLimit.reserveAttempt(request.email());
        if (reservation.limited()) {
            return Response.status(429)
                    .header("Retry-After", reservation.retryAfterSeconds())
                    .entity("Troppi tentativi di accesso. Riprova più tardi.")
                    .build();
        }
        AuthService.IssuedToken issued = authService.login(request);
        loginRateLimit.clearReservation(reservation.attemptId(), request.email());
        return issueSession(issued);
    }

    @GET
    @Path("/session")
    @Authenticated
    public AuthResponse session() {
        Object accountId = jwt.getClaim("aid");
        Object expiration = jwt.getClaim("exp");
        String role = jwt.getGroups().stream().findFirst()
                .orElseThrow(() -> new IllegalStateException("Ruolo JWT mancante"));
        return new AuthResponse(role, Long.valueOf(accountId.toString()), ((Number) expiration).longValue());
    }

    @POST
    @Path("/logout")
    public Response logout() {
        return Response.noContent().cookie(sessionCookie("", 0)).build();
    }

    private Response issueSession(AuthService.IssuedToken issued) {
        AuthResponse response = new AuthResponse(issued.role(), issued.accountId(), issued.expiresAt());
        return Response.ok(response).cookie(sessionCookie(issued.token(), 86_400)).build();
    }

    private NewCookie sessionCookie(String value, int maxAge) {
        return new NewCookie.Builder(SESSION_COOKIE)
                .value(value)
                .path("/api")
                .maxAge(maxAge)
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite(NewCookie.SameSite.STRICT)
                .build();
    }
}
