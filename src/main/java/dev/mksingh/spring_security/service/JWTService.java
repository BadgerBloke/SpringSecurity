package dev.mksingh.spring_security.service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.jose4j.jwa.AlgorithmConstraints.ConstraintType;
import org.jose4j.jwk.RsaJsonWebKey;
import org.jose4j.jwk.RsaJwkGenerator;
import org.jose4j.jws.AlgorithmIdentifiers;
import org.jose4j.jws.JsonWebSignature;
import org.jose4j.jwt.JwtClaims;
import org.jose4j.jwt.MalformedClaimException;
import org.jose4j.jwt.consumer.InvalidJwtException;
import org.jose4j.jwt.consumer.JwtConsumer;
import org.jose4j.jwt.consumer.JwtConsumerBuilder;
import org.jose4j.lang.JoseException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import dev.mksingh.spring_security.entity.Users;
import jakarta.annotation.PostConstruct;

@Service
public class JWTService {
    @Value("${app.security.jwt.issuer}")
    private String issuer;

    @Value("${app.security.jwt.audience}")
    private String audience;

    private RsaJsonWebKey rsaJsonWebKey;
    private JwtConsumer jwtConsumer;

    @PostConstruct
    public void init() throws JoseException {
        rsaJsonWebKey = RsaJwkGenerator.generateJwk(2048);
        rsaJsonWebKey.setKeyId("k1");

        jwtConsumer = new JwtConsumerBuilder()
                .setRequireExpirationTime()
                .setAllowedClockSkewInSeconds(30)
                .setRequireSubject()
                .setExpectedIssuer(issuer)
                .setExpectedAudience(audience)
                .setVerificationKey(rsaJsonWebKey.getKey())
                .setJwsAlgorithmConstraints(
                        ConstraintType.PERMIT, AlgorithmIdentifiers.RSA_USING_SHA256)
                .build();
    }

    public String generateToken(Users user) throws JoseException {
        JwtClaims claims = getClaims(user);
        JsonWebSignature jws = new JsonWebSignature();
        jws.setPayload(claims.toJson());
        jws.setKey(rsaJsonWebKey.getPrivateKey());
        jws.setKeyIdHeaderValue(rsaJsonWebKey.getKeyId());
        jws.setAlgorithmHeaderValue(AlgorithmIdentifiers.RSA_USING_SHA256);
        return jws.getCompactSerialization();
    }

    public Optional<JwtClaims> validateToken(String token) {
        try {
            JwtClaims claims = jwtConsumer.processToClaims(token);
            return Optional.of(claims);
        } catch (InvalidJwtException e) {
            System.out.println("Invalid JWT! " + e);

            if (e.hasExpired()) {
                try {
                    System.out.println("JWT expired at " + e.getJwtContext().getJwtClaims().getExpirationTime());
                } catch (MalformedClaimException mce) {
                    System.out.println("Could not read expiration time: " + mce.getMessage());
                }
            }

            return Optional.empty();
        }
    }

    private JwtClaims getClaims(Users user) {
        JwtClaims claims = new JwtClaims();
        claims.setIssuer(issuer);
        claims.setAudience(audience);
        claims.setExpirationTimeMinutesInTheFuture(15);
        claims.setIssuedAtToNow();
        claims.setGeneratedJwtId();
        claims.setNotBeforeMinutesInThePast(5);
        claims.setSubject(user.getId().toString());
        claims.setClaim("name", user.getUsername());
        claims.setClaim("email", user.getUsername());
        List<String> roles = Arrays.asList("USER", "ADMIN");
        claims.setStringListClaim("roles", roles);
        return claims;
    }
}
