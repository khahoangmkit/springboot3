package org.example.springboot3.service;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.experimental.NonFinal;
import org.apache.tomcat.util.buf.CharsetUtil;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.example.springboot3.dto.request.AuthenticationRequest;
import org.example.springboot3.dto.request.IntrospectRequest;
import org.example.springboot3.dto.response.AuthenticationResponse;
import org.example.springboot3.dto.response.IntrospectResponse;
import org.example.springboot3.entity.User;
import org.example.springboot3.exception.AppException;
import org.example.springboot3.exception.ErrorCode;
import org.example.springboot3.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private static final Logger log = LoggerFactory.getLogger(AuthenticationService.class);
    private final UserRepository userRepository;

    @NonFinal
    @Value("${jwt.signer.key}")
    protected String SIGNER_KEY;

    public AuthenticationResponse authentication(AuthenticationRequest request) {
        User user = userRepository.findByUsername(request.getUsername()).orElseThrow(() -> new AppException(ErrorCode.USER_EXISTED));

        String password = user.getPassword();

        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);
        boolean authentication =   passwordEncoder.matches(request.getPassword(), password);
        if (!authentication) { throw new AppException(ErrorCode.UNAUTHORIZED);}

        String token = generateToken(user);

        return AuthenticationResponse.builder().isAuthenticated(true).token(token).build();

    }

    private String generateToken(User user) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);
        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(user.getUsername())
                .issuer("demo.hoangdk.com")
                .issueTime(new Date())
                .expirationTime(new Date(
                        Instant.now().plus(1, ChronoUnit.HOURS).toEpochMilli()
                ))
                .claim("scope", buildScope(user.getRoles()))
                .build();

        Payload payload = new Payload(jwtClaimsSet.toJSONObject());

        JWSObject jweObject = new JWSObject(header, payload);

        try {
            jweObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
            return jweObject.serialize();
        } catch (JOSEException e) {
            log.error("Can not create token");
            throw new RuntimeException(e);
        }

    }

    private String buildScope(Set<String> roles) {
        return String.join(" ", roles);
    }

    public IntrospectResponse introspect(IntrospectRequest introspectRequest) throws JOSEException, ParseException {
        String token = introspectRequest.getToken();

        JWSVerifier verifier = new MACVerifier(SIGNER_KEY.getBytes());
        SignedJWT signedJWT = SignedJWT.parse(token);

        Date expirationDate = signedJWT.getJWTClaimsSet().getExpirationTime();

        boolean verified = signedJWT.verify(verifier);

        return IntrospectResponse.builder()
                .valid(verified && expirationDate.after(new Date())).build();
    }
}
