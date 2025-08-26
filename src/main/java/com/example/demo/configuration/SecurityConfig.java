package com.example.demo.configuration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
// Đánh dấu class là một cấu hình class của spring , spring sẽ quét và đăng ký các bean được định nghĩa trong đó
@EnableWebSecurity
// Bật tính năng spring security cho ứng dụng . trong spring boot thường k bắt buộc
public class SecurityConfig {

    @Autowired
    private CustomJwtDecoder customJwtDecoder;

//    private final JwtAuthenticationEntryPoint customAuthenticationEntryPoint;
//    private final CustomAccessDeniedHandler customAccessDeniedHandler;
//
//    public SecurityConfig(JwtAuthenticationEntryPoint customAuthenticationEntryPoint,
//                          CustomAccessDeniedHandler customAccessDeniedHandler) {
//        this.customAuthenticationEntryPoint = customAuthenticationEntryPoint;
//        this.customAccessDeniedHandler = customAccessDeniedHandler;
//    }

    @Value("${jwt.signerKey}")
    private String singerKey;
    private final String[] PUBLIC_ENDPOINTS ={"/users","/auth/login", "/auth/introspect" ,"/auth/logout", "/auth/refresh"};
    // Đăng ký một bean kiểu SecurityFilterChain ,đánh dấu bean thì phương thức filterChain sẽ đươc đưa
    // vào applicationContext để chúng ta có thể sử dụng ở nơi khác

    // SecurityFilterChain là cấu trúc chứa chuỗi các filter của spring security
    // HttpSecurity : đối tượng để cấu hình bảo mật
    // authorizeHttpRequests() : bắt đầu khai báo các rule phân quyền/uỷ quyền(authorization) . Dùng lambda
    // để định nghĩa các matcher và quyền tương ứng
    // csrf : nos sẽ bảo về các enpoint khỏi Attack cross high(Tấn công chéo cao)

    // 🔑 Bỏ qua filter security cho /logout → token có thể gửi qua body JSON
//    @Bean
//    public WebSecurityCustomizer webSecurityCustomizer() {
//        return (web) -> web.ignoring().requestMatchers("/logout");
//    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception{
        httpSecurity
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> {})
                .authorizeHttpRequests(request ->
                      request.requestMatchers(HttpMethod.POST,PUBLIC_ENDPOINTS)
                              .permitAll() // cho phép không cần token
                              //.requestMatchers(HttpMethod.GET, "/users").hasRole(Role.ADMIN.name())
                              .anyRequest().authenticated()) // còn lại thì phải có token


        // Bật chế độ OAuth2 Resource Server cho Spring Security, nghĩa là ứng dụng này sẽ nhận và xác thực access token từ client gửi lên.
        // Khi config(cấu hình) oauth2ResourceServer là ta muốn đăng ký 1 provider manager , 1 cái authentication provider
        // để support cho cái JWT token
        // Chỉ định cách ứng dụng sẽ xử lý JWT. :  oauth2.jwt()
        // jwtConfigurer.decoder(jwtDecoder()) → Nói với Spring Security: “Khi nhận được JWT, hãy dùng phương thức jwtDecoder() để giải mã và xác thực”.

        // Luồng hoạt động :
        // Gửi token vào JwtDecoder.
        //Dùng singerKey và thuật toán HS512 để xác thực chữ ký của token.
        //Nếu token hợp lệ → Cho request đi tiếp.
        //Nếu token sai hoặc hết hạn → Trả lỗi 401 Unauthorized.

        // Chức năng chính :
        //Bảo mật API bằng JWT.
        //Xác minh tính hợp lệ của token.
        //Đảm bảo token chưa bị giả mạo (vì chữ ký được tạo từ singerKey).

        .oauth2ResourceServer(oauth2 ->
                oauth2.jwt(jwtConfigurer -> jwtConfigurer.decoder(customJwtDecoder)
                        .jwtAuthenticationConverter(jwtAuthenticationConverter()))
                        .authenticationEntryPoint(new JwtAuthenticationEntryPoint())
        );

        return httpSecurity.build();
    }

    @Bean
    public CorsFilter corsFilter (){
        CorsConfiguration corsConfiguration = new CorsConfiguration();

        corsConfiguration.addAllowedOrigin("http://localhost:5173");
        corsConfiguration.addAllowedMethod("*");
        corsConfiguration.addAllowedHeader("*");

        UrlBasedCorsConfigurationSource urlBasedCorsConfigurationSource = new UrlBasedCorsConfigurationSource();
        urlBasedCorsConfigurationSource.registerCorsConfiguration("/**", corsConfiguration);

        return new CorsFilter(urlBasedCorsConfigurationSource);
    }

    @Bean
    // Khi Spring khởi động, nó sẽ gọi phương thức này, lấy đối tượng trả về (JwtAuthenticationConverter) và đăng ký vào ApplicationContext (container IoC của Spring).
        // Nhờ vậy, chỗ khác có thể inject hoặc Spring Security có thể sử dụng bean này.
    JwtAuthenticationConverter jwtAuthenticationConverter(){
        JwtGrantedAuthoritiesConverter jwtGrantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        jwtGrantedAuthoritiesConverter.setAuthorityPrefix(""); // Dòng này đổi prefix(tiền tố) thành "ROLE_".
        // JwtGrantedAuthoritiesConverter : là class mặc định của Spring Security, có chức năng chuyển đổi claim trong JWT thành danh sách GrantedAuthority.

        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(jwtGrantedAuthoritiesConverter);
        // JwtAuthenticationConverter : là class dùng để chuyển một đối tượng Jwt thành một Authentication (chính xác hơn là JwtAuthenticationToken).
        return jwtAuthenticationConverter;
    }

   // @Bean
    // JwtDecoder : chịu trách nhiệm giải mã JWT . Kiểm tra chữ ký , phân tích(parse) layload/claims
   // JwtDecoder jwtDecoder(){
          //  SecretKeySpec secretKeySpec = new SecretKeySpec(singerKey.getBytes(), "HS512");
        // Tạo một SecretKey từ singerKey (chuỗi bí mật dùng để ký JWT) và chỉ định thuật toán HS512.
      //  return NimbusJwtDecoder
                // NimbusJwtDecoder là class phổ biến trong Spring Security để decode/verify JWT.
         //       .withSecretKey(secretKeySpec)
                //Dùng NimbusJwtDecoder (thư viện mặc định của Spring Security) để tạo một JWT decoder từ secret key.
          //      .macAlgorithm(MacAlgorithm.HS512)
                // Chỉ định thuật toán giải mã & kiểm tra chữ ký JWT là HMAC-SHA512.
           //     .build();
   // }

    @Bean
    PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder(10);
    }

}
