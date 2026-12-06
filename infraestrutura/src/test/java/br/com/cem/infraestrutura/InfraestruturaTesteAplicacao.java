package br.com.cem.infraestrutura;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import(DisciplinaTesteFixture.class)
public class InfraestruturaTesteAplicacao {
}
