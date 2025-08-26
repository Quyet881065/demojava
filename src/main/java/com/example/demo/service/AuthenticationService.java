package com.example.demo.service;

import com.example.demo.dto.request.AuthenticationRequest;
import com.example.demo.dto.request.IntrospectRequest;
import com.example.demo.dto.request.LogoutRequest;
import com.example.demo.dto.request.RefreshRequest;
import com.example.demo.dto.response.AuthenticationResponse;
import com.example.demo.dto.response.IntrospectResponse;
import com.example.demo.entity.InvalidatedToken;
import com.example.demo.entity.UserEntity;
import com.example.demo.exception.AppException;
import com.example.demo.exception.ErrorCode;
import com.example.demo.repository.InvalidatedTokenRepository;
import com.example.demo.repository.UserRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.Date;
import java.util.StringJoiner;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor  // tự động tạo constructỏ cho các field final
// Xử lý nghiệp vụ, logic , tính toán
public class AuthenticationService {
    private final UserRepository userRepository;
    @Autowired
    private final InvalidatedTokenRepository invalidatedTokenRepository;

    @Value("${jwt.signerKey}")
    protected String SIGNER_KEY;
    @Value("${jwt.valid-duration}")
    protected long VALID_DURATION;
    @Value("${jwt.refreshable-duration}")
    protected long REFRESHABLE_DURATION;

    // introspect : Chức năng kiểm tra token còn hợp lệ không.
    public IntrospectResponse introspect(IntrospectRequest request)
            throws JOSEException, ParseException {
        var token = request.getToken();
        boolean isValid = true;

        try {
            verifyToken(token, false);
        } catch (AppException e) {
            isValid = false;
        }

        return IntrospectResponse.builder()
                .valid(isValid)
                .build();
    }

    // authenticate : Chức năng xác thực username + password, trả về JWT token.
    public AuthenticationResponse authenticate(AuthenticationRequest request){
        var user = userRepository.findByUsername(request.getUsername())
                                    .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);
        boolean authenticated = passwordEncoder.matches(request.getPassword(), user.getPassword());
        //  rBCrypt sẽ tự hash request.getPassword() rồi so sánh với hash trong DB user.getPassword() .
        if(!authenticated)
            throw new AppException(ErrorCode.UNAUTHENTICATION);
        var token = generateToken(user);
        return AuthenticationResponse.builder()
                .token(token)
                .authentication(true)
                .build();
    }

    // logout : đăng xuất (logout) bằng cách vô hiệu hóa token.
    public void logout(LogoutRequest request) throws ParseException, JOSEException {
        var signToken = verifyToken(request.getToken(), true);

        String jit = signToken.getJWTClaimsSet().getJWTID();
        Date expiryTime = signToken.getJWTClaimsSet().getExpirationTime();

        InvalidatedToken invalidatedToken = InvalidatedToken.builder()
                .id(jit)
                .expiryTime(expiryTime)
                .build();
        invalidatedTokenRepository.save(invalidatedToken);
    }

    // verifiToken : xác minh chữ ký, hạn sử dụng, và trạng thái vô hiệu hóa của JWT.
    private SignedJWT verifyToken(String token , boolean isRefresh) throws JOSEException, ParseException {
        JWSVerifier verifier = new MACVerifier(SIGNER_KEY.getBytes());
        // Chức năng : đảm bảo token này là của bạn , không bị giả mạo
        SignedJWT signedJWT = SignedJWT.parse(token);
        // Parse(phân tích) chuỗi JWT(header.payload.signature) thành đối tượng SignedJWT.

        Date expiryTime = (isRefresh) ?
                    new Date(signedJWT.getJWTClaimsSet().getIssueTime().toInstant().plus(REFRESHABLE_DURATION, ChronoUnit.SECONDS).toEpochMilli()) :
                      signedJWT.getJWTClaimsSet().getExpirationTime();

        // Lấy claim exp từ payload thời gian hết hạn của token
        boolean verified = signedJWT.verify(verifier);
        // Dùng verifier để kiểm tra chữ ký của token
        if(!(verified && expiryTime.after(new Date()))){
            throw new AppException(ErrorCode.UNAUTHENTICATION);
        }
        if(invalidatedTokenRepository.existsById(signedJWT.getJWTClaimsSet().getJWTID()))
            throw new AppException(ErrorCode.UNAUTHENTICATION);
        return signedJWT;
    }

    public AuthenticationResponse refreshToken (RefreshRequest request ) throws ParseException, JOSEException {
        // Kiểm tra hiệu lực của token
        var signToken = verifyToken(request.getToken(), true);

        String jit = signToken.getJWTClaimsSet().getJWTID();
        Date expiryTime = signToken.getJWTClaimsSet().getExpirationTime();

        InvalidatedToken invalidatedToken = InvalidatedToken.builder()
                .id(jit)
                .expiryTime(expiryTime)
                .build();

        invalidatedTokenRepository.save(invalidatedToken);

        var username = signToken.getJWTClaimsSet().getSubject();
        var user = userRepository.findByUsername(username).orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATION));

        var token = generateToken(user);
        return AuthenticationResponse.builder()
                .authentication(true)
                .token(token)
                .build();
    }

    // generateToken : tạo ra JWT token mới cho user.
    private String generateToken(UserEntity userEntity){
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);
        // header : nội dung thuật toán sẽ sử dụng
        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(userEntity.getUsername()) // danh tính chính (ở đây là username)
                .issuer("demo.com") // ai phát hành token
                .issueTime(new Date()) // thời điểm phát hành
                .expirationTime(new Date(Instant.now().plus(VALID_DURATION, ChronoUnit.SECONDS).toEpochMilli())) // // "exp": hết hạn sau 1 giờ
                .jwtID(UUID.randomUUID().toString())
                .claim("scope", buildScore(userEntity))  // claim tự định nghĩa
                .build();
        Payload payload = new Payload(jwtClaimsSet.toJSONObject());
        // Wrap các claims thành Payload (định dạng JSON).
        JWSObject jwsObject = new JWSObject(header, payload);
        //Ghép header + payload thành đối tượng JWS (chưa có chữ ký).
        try{
            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
            return jwsObject.serialize();
            // Chuyển JWS đã ký sang chuỗi compact : headerBase64Url.payloadBase64Url.signatureBase64Url
        }catch(JOSEException e){
            log.error("Cannot create token");
            throw new RuntimeException(e);
        }
    }

    // buildScore : tạo chuỗi scope chứa role và permission của user.
    private String buildScore(UserEntity userEntity){
        StringJoiner stringJoiner = new StringJoiner(" ");
        if(!CollectionUtils.isEmpty(userEntity.getRoles())){
            //kiem tra userEntity.getRoles() có rỗng hoặc null không.
            // CollectionUtils.isEmpty tra ve true neu collection la null -> dau ! -> if dsach role khong rong
            userEntity.getRoles().forEach(role -> {
                stringJoiner.add("ROLE_" + role.getName());
                if(!CollectionUtils.isEmpty(role.getPermissions())){
                    role.getPermissions().forEach(permission -> stringJoiner.add(permission.getName()));
                }
            });

        }
        return stringJoiner.toString();
    }
}
