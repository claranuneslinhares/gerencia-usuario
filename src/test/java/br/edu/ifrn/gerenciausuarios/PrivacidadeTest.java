package br.edu.ifrn.gerenciausuarios;

import br.edu.ifrn.gerenciausuarios.Controller.UsuarioController;
import br.edu.ifrn.gerenciausuarios.Service.UsuarioService;
import br.edu.ifrn.gerenciausuarios.security.SecurityConfig;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Base64;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = UsuarioController.class,
        properties =
                "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY="
)
@Import(SecurityConfig.class)
class PrivacidadeTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    UsuarioService usuarios;

    @Test
    void exigeTokenParaConsultarUsuario() throws Exception {
        mvc.perform(get("/usuario/2"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(usuarios);
    }

    @Test
    void clienteNaoConsultaOutroCliente() throws Exception {
        byte[] chave = Base64.getDecoder().decode(
                "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY="
        );

        NimbusJwtEncoder encoder =
                new NimbusJwtEncoder(new ImmutableSecret<>(chave));

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("gerencia-usuarios")
                .subject("1")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .claim("papel", "CLIENTE")
                .build();

        String token = encoder.encode(
                JwtEncoderParameters.from(
                        JwsHeader.with(MacAlgorithm.HS256).build(),
                        claims
                )
        ).getTokenValue();

        mvc.perform(get("/usuario/2")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());

        verifyNoInteractions(usuarios);
    }
}