package com.example.demo.service;

import com.example.demo.dto.request.AuthenticationRequest;
import com.example.demo.dto.request.IntrospectRequest;
import com.example.demo.dto.response.AuthenticationResponse;
import com.example.demo.dto.response.IntrospectResponse;
import com.example.demo.entity.UserEntity;
import com.example.demo.exception.AppException;
import com.example.demo.exception.ErrorCode;
import com.example.demo.repository.UserRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

@Slf4j
@Service
@RequiredArgsConstructor  // tự động tạo constructỏ cho các field final
// Xử lý nghiệp vụ, logic , tính toán
public class AuthenticationService {
    private final UserRepository userRepository;

    @Value("${jwt.signerKey}")
    protected String SIGNER_KEY;

    public IntrospectResponse introspect(IntrospectRequest introspectRequest){
        String token = introspectRequest.getToken();
        IntrospectResponse introspectResponse = new IntrospectResponse();
        try{
            JWSVerifier verifier = new MACVerifier(SIGNER_KEY.getBytes());
            // Chức năng : đảm bảo token này là của bạn , không bị giả mạo
            SignedJWT signedJWT = SignedJWT.parse(token);
            // Parse(phân tích) chuỗi JWT(header.payload.signature) thành đối tượng SignedJWT.
            Date expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime();
            // Lấy claim exp từ payload thời gian hết hạn của token
            boolean verified = signedJWT.verify(verifier);
            // Dùng verifier để kiểm tra chữ ký của token
            introspectResponse.setValid(verified && expiryTime.after(new Date()));
            // Nếu expiryTime > thời gian hiện tại → token chưa hết hạn → true.
        }catch(JOSEException jo){
            // Lỗi khi verify chữ ký
            introspectResponse.setValid(false);
            log.error("Error verifying token", jo);
        }catch(ParseException pa){
            // Lỗi khi parse token
            introspectResponse.setValid(false);
            log.error("Error parsing token", pa);
        }

        return introspectResponse;
    }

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

    private String generateToken(UserEntity userEntity){
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);
        // header : nội dung thuật toán sẽ sử dụng
        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(userEntity.getUsername()) // danh tính chính (ở đây là username)
                .issuer("demo.com") // ai phát hành token
                .issueTime(new Date()) // thời điểm phát hành
                .expirationTime(new Date(Instant.now().plus(1, ChronoUnit.HOURS).toEpochMilli())) // // "exp": hết hạn sau 1 giờ
                .claim("scope", buildScore(userEntity)) // // claim tự định nghĩa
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
    private String buildScore(UserEntity userEntity){
        StringJoiner stringJoiner = new StringJoiner(" ");
        if(!CollectionUtils.isEmpty(userEntity.getRoles())){
            //kiem tra userEntity.getRoles() có rỗng hoặc null không.
            // CollectionUtils.isEmpty tra ve true neu collection la null -> dau ! -> if dsach role khong rong
            //userEntity.getRoles().forEach(s-> stringJoiner.add(s));
            // s -> stringJoiner.add(s): với mỗi phần tử s (một String role), nó sẽ gọi stringJoiner.add(s) để thêm vào StringJoiner.
        }
        return stringJoiner.toString();
    }
}
