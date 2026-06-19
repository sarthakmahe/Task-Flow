package in.sarthak.security;

import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private final SecretKey signingKey;
	private final long expirationMilliseconds;

	public JwtService(@Value("${app.jwt.secret}") String base64Secret,
			@Value("${app.jwt.expiration-ms:86400000}") long expirationMilliseconds) {
		byte[] keyBytes = Decoders.BASE64.decode(base64Secret);
		if (keyBytes.length < 32) {
			throw new IllegalArgumentException("app.jwt.secret must contain at least 256 bits of key material");
		}
		this.signingKey = Keys.hmacShaKeyFor(keyBytes);
		this.expirationMilliseconds = expirationMilliseconds;
	}

	public String createToken(String username) {
		Instant now = Instant.now();
		return Jwts.builder()
				.subject(username)
				.issuedAt(Date.from(now))
				.expiration(Date.from(now.plusMillis(expirationMilliseconds)))
				.signWith(signingKey)
				.compact();
	}

	public String extractUsername(String token) {
		return parseClaims(token).getSubject();
	}

	public boolean isValid(String token, String username) {
		return username.equals(extractUsername(token)) && parseClaims(token).getExpiration().after(new Date());
	}

	public long getExpirationSeconds() {
		return expirationMilliseconds / 1000;
	}

	private Claims parseClaims(String token) {
		return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
	}
}
