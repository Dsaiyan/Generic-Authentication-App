package org.auth.auth_backend.security;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.auth.auth_backend.repositories.UserRepository;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService ;
    private final UserRepository userRepository ;
    private final CookieService cookieService;
    private final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        logger.info("Authorization Header: {}",header);

        if( header != null && header.startsWith("Bearer ")){
            // extract the token and validate
            // then create authentication and set inside the security context
            String token = header.substring(7);

            // -----------------------------------------------------------------------------
            // OPTIONAL FEATURE: Cookie Binding (Strict Mode for Web Apps)
            // We check if the Refresh Token cookie is present.
            // If the cookie is missing (e.g. after logout), we reject the Access Token.
            // NOTE: If you ever build a Mobile App (non-browser), you must remove or branch this check.
            // -----------------------------------------------------------------------------
            if (cookieService.getRefreshTokenFromCookies() == null) {
                logger.warn("Access attempt without refresh cookie. Rejecting request.");
                filterChain.doFilter(request, response);
                return;
            }

            try {
                // Check if it is an access Token
                if( ! jwtService.isAccessToken(token)){
                    filterChain.doFilter(request,response);
                    return ;
                }
                Jws<Claims> parsedClaims = jwtService.parse(token) ;
                Claims payload = parsedClaims.getPayload() ;
                UUID userId = UUID.fromString(payload.getSubject()) ;

                // check if this current user is same as the cookie owner who actually 
                // trying to access the user details is really a owner of this current user :todo

                userRepository.findById(userId).ifPresent(
                        user -> {
                            // check if the user is active
                            if( user.isEnabled()){
                                // Configure user authorities to access different endpoints
                                List<GrantedAuthority> authorities =
                                        Optional.ofNullable(user.getRoles())
                                                .map(roles -> roles.stream()
                                                        .map(role -> new SimpleGrantedAuthority(role.getName()))
                                                        .map(GrantedAuthority.class::cast) // Explicit cast helps avoid generic errors
                                                        .toList())
                                                .orElseGet(() -> List.of(new SimpleGrantedAuthority("ROLE_USER")));

                                UsernamePasswordAuthenticationToken authenticationToken =
                                        new UsernamePasswordAuthenticationToken(
                                                user.getEmail(),
                                                null,
                                                authorities) ;
                                authenticationToken.setDetails(
                                        new WebAuthenticationDetailsSource().buildDetails(request)
                                );

                                // final Line to save authentication into Security context holder
                                if(SecurityContextHolder.getContext().getAuthentication() == null){
                                    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                                }

                            }

                        }
                );

            }catch (JwtException  e) {
                request.setAttribute("error","Invalid Token");
            }catch (Exception e){
                request.setAttribute("error", e.getMessage());
            }
        }
        // IMPORTANT: continue the filter chain after successful authentication or not
        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Do not filter authentication endpoints (login/register/refresh)
        return request.getRequestURI().startsWith("/auth/login") ||
                request.getRequestURI().startsWith("/auth/register") ||
                request.getRequestURI().startsWith("/auth/refresh");
    }
}
