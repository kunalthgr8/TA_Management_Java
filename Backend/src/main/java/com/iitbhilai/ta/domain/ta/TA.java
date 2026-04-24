package com.iitbhilai.ta.domain.ta;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Document(collection = "tas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TA implements UserDetails {

    @Id
    private String id;

    @Indexed(unique = true)
    private String idNumber;

    @Indexed
    private String name;

    @Indexed(unique = true)
    private String email;

    private String password;

    @Indexed(unique = true)
    private String phoneNumber;

    @Indexed
    private String gender;

    @Indexed
    private String bio;

    @Builder.Default
    private List<String> approved = new ArrayList<>();  // course codes assigned

    private String refreshToken;

    private Instant createdAt;
    private Instant updatedAt;

    // UserDetails interface - roles
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_TA"));
    }

    @Override
    public String getUsername() {
        return idNumber;
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}
