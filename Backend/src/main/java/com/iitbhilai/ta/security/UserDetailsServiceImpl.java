package com.iitbhilai.ta.security;

import com.iitbhilai.ta.domain.faculty.Faculty;
import com.iitbhilai.ta.domain.ta.TA;
import com.iitbhilai.ta.repository.FacultyRepository;
import com.iitbhilai.ta.repository.TARepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final TARepository taRepository;
    private final FacultyRepository facultyRepository;

    // Used by Spring Security - loads TA by default; for Faculty use loadFacultyByIdNumber
    @Override
    public UserDetails loadUserByUsername(String idNumber) throws UsernameNotFoundException {
        return taRepository.findByIdNumber(idNumber)
                .map(ta -> (UserDetails) ta)
                .orElseGet(() -> facultyRepository.findByIdNumber(idNumber)
                        .map(f -> (UserDetails) f)
                        .orElseThrow(() -> new UsernameNotFoundException("User not found: " + idNumber)));
    }

    public TA loadTAByIdNumber(String idNumber) {
        return taRepository.findByIdNumber(idNumber)
                .orElseThrow(() -> new UsernameNotFoundException("TA not found: " + idNumber));
    }

    public Faculty loadFacultyByIdNumber(String idNumber) {
        return facultyRepository.findByIdNumber(idNumber)
                .orElseThrow(() -> new UsernameNotFoundException("Faculty not found: " + idNumber));
    }
}
