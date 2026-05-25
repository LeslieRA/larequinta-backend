package com.larequinta.controller;

import com.larequinta.repository.UsuarioRepository;
import com.larequinta.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder   passwordEncoder;
    private final JwtService        jwtService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");

        return usuarioRepository.findByUsernameAndActivoTrue(username)
            .filter(u -> passwordEncoder.matches(password, u.getPassword()))
            .map(u -> ResponseEntity.ok(Map.of(
                "token",    jwtService.generateToken(u.getUsername(), u.getRol()),
                "username", u.getUsername(),
                "rol",      u.getRol()
            )))
            .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Usuario o contraseña incorrectos")));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(jakarta.servlet.http.HttpServletRequest req) {
        String header = req.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer "))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        String token    = header.substring(7);
        String username = jwtService.extractUsername(token);

        return usuarioRepository.findByUsernameAndActivoTrue(username)
            .map(u -> ResponseEntity.ok(Map.of(
                "username", u.getUsername(),
                "rol",      u.getRol()
            )))
            .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }
}