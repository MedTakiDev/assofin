package com.association.assofin.user.service;

import com.association.assofin.user.entity.User;
import com.association.assofin.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    /** The login identifier is the email, compared normalized: {@code " John@X.org"} finds john@x.org. */
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository
                .findByEmail(User.normalizeEmail(username))
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
    }
}
