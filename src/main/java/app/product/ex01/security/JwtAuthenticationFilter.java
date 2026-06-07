package app.product.ex01.security;

import app.product.ex01.entity.Token;
import app.product.ex01.repository.TokenRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {


	@Autowired
	private JwtService jwtService;

	@Autowired
	private TokenRepository tokenRepository;

	@Autowired
	private UserDetailsService userDetailsService;

	@Override
	protected void doFilterInternal(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain)
			throws ServletException, IOException {
		System.out.println(
				request.getRequestURI()
		);

		String token = jwtService.extractToken(request);

		if (token != null) {
			String username = jwtService.extractUsername(token);

			Token savedToken = tokenRepository.findByTokenValue(token)
					.orElse(null);

			boolean validToken = savedToken != null
					&& !savedToken.getRevoked()
					&& !savedToken.getExpired();

			if (validToken && jwtService.isTokenValid(token)
					&& !jwtService.isTokenExpired(token)) {

				UserDetails user = userDetailsService
						.loadUserByUsername(username);

				UsernamePasswordAuthenticationToken auth =
						new UsernamePasswordAuthenticationToken(
								user,
								null,
								user.getAuthorities()
						);

				SecurityContextHolder.getContext()
						.setAuthentication(auth);
			}
		}

		filterChain.doFilter(request, response);
	}
}
