package com.inkwell.blog.service;
import com.inkwell.blog.model.AppUser;import com.inkwell.blog.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;import org.springframework.stereotype.Component;
@Component
public class CurrentUser{
 private final UserRepository users;public CurrentUser(UserRepository u){users=u;}
 public AppUser get(){String email=SecurityContextHolder.getContext().getAuthentication().getName();return users.findByEmail(email).orElseThrow();}
}
