package com.inkwell.blog.controller;
import com.inkwell.blog.model.*;import com.inkwell.blog.repository.UserRepository;import com.inkwell.blog.security.JwtService;
import jakarta.validation.Valid;import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;import org.springframework.security.authentication.*;import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;import org.springframework.web.server.ResponseStatusException;
import java.util.Map;
@RestController @RequestMapping("/api/auth")
public class AuthController{
 private final UserRepository users;private final PasswordEncoder encoder;private final AuthenticationManager auth;private final JwtService jwt;
 public AuthController(UserRepository u,PasswordEncoder e,AuthenticationManager a,JwtService j){users=u;encoder=e;auth=a;jwt=j;}
 public record RegisterRequest(@NotBlank String name,@Email @NotBlank String email,@Size(min=8) String password){}
 public record LoginRequest(@Email String email,@NotBlank String password){}
 @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
 public Map<String,Object> register(@Valid @RequestBody RegisterRequest r){
  if(users.existsByEmail(r.email().toLowerCase()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already registered");
  AppUser u=new AppUser();u.setName(r.name().trim());u.setEmail(r.email().toLowerCase());u.setPassword(encoder.encode(r.password()));u.setRole(Role.USER);users.save(u);return response(u);
 }
 @PostMapping("/login") public Map<String,Object> login(@RequestBody LoginRequest r){
  auth.authenticate(new UsernamePasswordAuthenticationToken(r.email().toLowerCase(),r.password()));
  return response(users.findByEmail(r.email().toLowerCase()).orElseThrow());
 }
 private Map<String,Object> response(AppUser u){return Map.of("token",jwt.generate(u.getEmail()),"user",Map.of("id",u.getId(),"name",u.getName(),"email",u.getEmail(),"role",u.getRole().name()));}
}
